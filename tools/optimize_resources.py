#!/usr/bin/env python3
"""
Безопасное уменьшение веса ресурсов (Forge 1.20.1 и NeoForge 1.21.1). ВСЁ без потерь, код мода не меняется:

* PNG   - IDAT пережимается Zopfli, удаляются только текстовые/служебные чанки (tEXt, zTXt, iTXt, tIME).
          После записи проверяется, что режим и ВСЕ пиксели совпадают с оригиналом.
* .mesh - удаляются полностью одинаковые вершины (позиция + нормаль + UV). Порядок треугольников
          (группы винтов, propStart) и первая вершина (используется как avgU/avgV) не меняются.
          Проверяется, что каждый треугольник после замены ссылается на те же значения вершин.
* .json - минификация (те же данные, без пробелов); файлы с повторяющимися ключами пропускаются.

Запуск из корня репозитория:  python3 tools/optimize_resources.py   (нужны Pillow, numpy, zopfli)
"""
import os, io, sys, json, struct, zlib, glob, time, hashlib
import numpy as np
from PIL import Image
import zopfli.zlib as zz

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
VERS = ('forge-1.20.1', 'neoforge-1.21.1')
ITER = int(os.environ.get('ZOPFLI_ITER', '8'))
BUDGET = float(os.environ.get('OPT_BUDGET', '1e9'))   # секунд на запуск (для долгих машин/песочниц); повторный запуск продолжит
CACHE = os.environ.get('OPT_CACHE')
DROP = {b'tEXt', b'zTXt', b'iTXt', b'tIME'}


def png_opt(path):
    raw = open(path, 'rb').read()
    if raw[:8] != b'\x89PNG\r\n\x1a\n':
        return 0
    pos, chunks = 8, []
    while pos < len(raw):
        n = struct.unpack('>I', raw[pos:pos + 4])[0]
        t = raw[pos + 4:pos + 8]; data = raw[pos + 8:pos + 8 + n]
        chunks.append((t, data)); pos += 12 + n
    idat = zlib.decompress(b''.join(d for t, d in chunks if t == b'IDAT'))
    best = None
    cand = [idat]
    # второй вариант: PIL заново подбирает фильтры строк (optimize)
    try:
        im = Image.open(path); im.load()
        b = io.BytesIO(); im.save(b, 'PNG', optimize=True)
        c2 = []; p2 = 8; r2 = b.getvalue()
        while p2 < len(r2):
            n = struct.unpack('>I', r2[p2:p2 + 4])[0]; c2.append((r2[p2 + 4:p2 + 8], r2[p2 + 8:p2 + 8 + n])); p2 += 12 + n
        if [d for t, d in c2 if t == b'IHDR'] == [d for t, d in chunks if t == b'IHDR']:
            cand.append(zlib.decompress(b''.join(d for t, d in c2 if t == b'IDAT')))
    except Exception:
        pass
    for c in cand:
        z = zz.compress(c, numiterations=ITER)
        if best is None or len(z) < len(best): best = z
    out = bytearray(b'\x89PNG\r\n\x1a\n'); wrote = False
    for t, d in chunks:
        if t in DROP: continue
        if t == b'IDAT':
            if wrote: continue
            d = best; wrote = True
        out += struct.pack('>I', len(d)) + t + d + struct.pack('>I', zlib.crc32(t + d) & 0xffffffff)
    if len(out) >= len(raw):
        return 0
    a = Image.open(path); b = Image.open(io.BytesIO(bytes(out)))
    if a.mode != b.mode or a.size != b.size or a.tobytes() != b.tobytes() or a.info.get('transparency') != b.info.get('transparency'):
        raise RuntimeError('PNG mismatch ' + path)
    open(path, 'wb').write(bytes(out))
    return len(raw) - len(out)


def mesh_opt(path):
    d = open(path, 'rb').read()
    m = d[:4]; nv, t, ps = struct.unpack('<III', d[4:16])
    off = 64 if m == b'AMS2' else 24
    head = d[:off]
    P = np.frombuffer(d[off:off + nv * 12], '<u4').reshape(-1, 3); o = off + nv * 12
    N = np.frombuffer(d[o:o + nv * 3], 'u1').reshape(-1, 3); o += nv * 3
    U = np.frombuffer(d[o:o + nv * 8], '<u4').reshape(-1, 2); o += nv * 8
    I = np.frombuffer(d[o:o + t * 6], '<u2').reshape(-1, 3)
    assert o + t * 6 == len(d), 'unexpected tail in ' + path
    rec = np.hstack([P, N.astype('<u4'), U])
    _, first, inv = np.unique(rec, axis=0, return_index=True, return_inverse=True)
    order = np.argsort(first)                 # сохраняем порядок первого появления (вершина 0 остаётся вершиной 0)
    rank = np.empty_like(order); rank[order] = np.arange(len(order))
    newidx = rank[inv.ravel()]
    keep = first[order]
    if len(keep) == nv: return 0
    P2, N2, U2 = P[keep], N[keep], U[keep]; I2 = newidx[I.astype(np.int64)].astype('<u2')
    # проверка: каждый треугольник указывает на те же значения вершин
    for k in range(3):
        assert (rec[I[:, k]] == np.hstack([P2, N2.astype('<u4'), U2])[I2[:, k]]).all()
    assert newidx[0] == 0
    out = head[:4] + struct.pack('<III', len(keep), t, ps) + head[16:]
    out += P2.astype('<u4').tobytes() + N2.tobytes() + U2.astype('<u4').tobytes() + I2.tobytes()
    open(path, 'wb').write(out)
    return len(d) - len(out)


def json_opt(path):
    raw = open(path, 'rb').read()
    try:
        txt = raw.decode('utf-8')
    except UnicodeDecodeError:
        return 0
    dup = []
    def hook(pairs):
        ks = [k for k, _ in pairs]
        if len(ks) != len(set(ks)): dup.append(1)
        return dict(pairs)
    try:
        data = json.loads(txt.lstrip('\ufeff'), object_pairs_hook=hook)
    except Exception:
        return 0
    if dup: return 0
    new = json.dumps(data, ensure_ascii=False, separators=(',', ':')).encode('utf-8')
    assert json.loads(new.decode('utf-8')) == json.loads(txt.lstrip('\ufeff'))
    if len(new) >= len(raw): return 0
    open(path, 'wb').write(new)
    return len(raw) - len(new)


def cached(path, fn):
    """Одинаковые файлы в двух версиях оптимизируются один раз; результат кэшируется по хэшу (необязательно)."""
    if not CACHE:
        return fn(path)
    os.makedirs(CACHE, exist_ok=True)
    raw = open(path, 'rb').read(); h = os.path.join(CACHE, hashlib.sha1(raw).hexdigest())
    if os.path.exists(h):
        new = open(h, 'rb').read(); open(path, 'wb').write(new); return len(raw) - len(new)
    r = fn(path)
    open(h, 'wb').write(open(path, 'rb').read())
    return r


def main():
    t0 = time.time()
    tot = {'png': 0, 'mesh': 0, 'json': 0}
    for v in VERS:
        base = os.path.join(ROOT, v, 'src/main/resources')
        for f in sorted(glob.glob(base + '/**/*', recursive=True)):
            if time.time() - t0 > BUDGET: print('время вышло, запустите ещё раз'); return
            if f.endswith('.png'): tot['png'] += cached(f, png_opt)
            elif f.endswith('.mesh'): tot['mesh'] += mesh_opt(f)
            elif f.endswith('.json') and not f.endswith('pack.mcmeta'): tot['json'] += json_opt(f)
    for k, s in tot.items(): print('%-5s saved %7.1f KB (оба варианта)' % (k, s / 1024))


if __name__ == '__main__':
    main()
