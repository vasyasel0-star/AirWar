#!/usr/bin/env python3
"""Иконки предметов-дронов из .mesh (формат AMS3): вид под углом три четверти, нос влево-вверх.
Запуск из корня репозитория:  python3 tools/render_icons.py [имя ...]   (без имён - все AMS3-дроны из списка NAMES)
Пишет textures/item/<имя>.png 64x64 в обе версии (forge-1.20.1 и neoforge-1.21.1). Нужны Pillow и numpy.
Параметры вида: YAW (поворот), PITCH (наклон), SIZE."""
import os, sys, math, struct
import numpy as np
from multiprocessing import Pool
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
VERS = ('forge-1.20.1', 'neoforge-1.21.1')
SRC = os.path.join(ROOT, VERS[0], 'src/main/resources/assets/airwar')
NAMES = ['bayraktar_tb2', 'bober', 'eleron_3', 'geran_3', 'geran_5', 'gerbera', 'granat_4', 'kub_bla', 'liutyi',
         'orion', 'orlan_10', 'orlan_30', 'shahed_129', 'shahed_136', 'shahed_238', 'shark', 'supercam_s350',
         'zala_421_08', 'zala_421_16e']
YAW, PITCH, SIZE, SS = 35, 40, 64, 8


def load(name):
    d = open(f'{SRC}/meshes/{name}.mesh', 'rb').read()
    m, nv, nt, ps, cx, cy = struct.unpack('<4sIIIff', d[:24]); assert m == b'AMS3', name
    o = 24
    P = np.frombuffer(d, '<f4', nv * 3, o).reshape(-1, 3); o += nv * 12
    N = np.frombuffer(d, 'i1', nv * 3, o).reshape(-1, 3) / 127.0; o += nv * 3
    U = np.frombuffer(d, '<f4', nv * 2, o).reshape(-1, 2); o += nv * 8
    I = np.frombuffer(d, '<u2', nt * 3, o).reshape(-1, 3)
    return P, N, U, I


def render(name, S=SIZE, yaw=YAW, pitch=PITCH, ss=SS, data=None, T=None, lo=95, fill=1.0):
    P, N, U, I = data if data is not None else load(name)
    if T is None: T = np.array(Image.open(f'{SRC}/textures/entity/drone/{name}.png').convert('RGBA'))
    th, tw = T.shape[:2]
    ya, pi = math.radians(yaw), math.radians(pitch)
    cy, sy_, cp, sp = math.cos(ya), math.sin(ya), math.cos(pi), math.sin(pi)

    def tr(v):
        x = v[:, 0] * cy + v[:, 2] * sy_; z = -v[:, 0] * sy_ + v[:, 2] * cy; y = v[:, 1]
        return np.stack([x, z * sp + y * cp, z * cp - y * sp], 1)
    Q = tr(P); Nq = tr(N); x, y, depth = Q[:, 0], Q[:, 1], Q[:, 2]
    span = max(x.max() - x.min(), y.max() - y.min())
    R = S * ss; pad = 3 * ss; sc = (R - 2 * pad) / span * fill
    px = (x - (x.min() + x.max()) / 2) * sc + R / 2; py = (y - (y.min() + y.max()) / 2) * sc + R / 2
    L = np.array([-0.5, -0.6, 0.6]); L /= np.linalg.norm(L)
    img = np.zeros((R, R, 4), np.uint8); zb = np.full((R, R), -1e9)
    for t in I:
        a, b, c = t; xs = px[t]; ys = py[t]
        x0, x1 = int(max(xs.min(), 0)), int(min(xs.max(), R - 1)); y0, y1 = int(max(ys.min(), 0)), int(min(ys.max(), R - 1))
        if x1 < x0 or y1 < y0: continue
        gx, gy = np.meshgrid(np.arange(x0, x1 + 1) + .5, np.arange(y0, y1 + 1) + .5)
        d = (ys[1] - ys[2]) * (xs[0] - xs[2]) + (xs[2] - xs[1]) * (ys[0] - ys[2])
        if abs(d) < 1e-9: continue
        l1 = ((ys[1] - ys[2]) * (gx - xs[2]) + (xs[2] - xs[1]) * (gy - ys[2])) / d
        l2 = ((ys[2] - ys[0]) * (gx - xs[2]) + (xs[0] - xs[2]) * (gy - ys[2])) / d
        l3 = 1 - l1 - l2; m = (l1 >= 0) & (l2 >= 0) & (l3 >= 0)
        if not m.any(): continue
        z = l1 * depth[a] + l2 * depth[b] + l3 * depth[c]
        uu = l1 * U[a, 0] + l2 * U[b, 0] + l3 * U[c, 0]; vv = l1 * U[a, 1] + l2 * U[b, 1] + l3 * U[c, 1]
        n = l1[..., None] * Nq[a] + l2[..., None] * Nq[b] + l3[..., None] * Nq[c]
        n /= np.maximum(np.linalg.norm(n, axis=-1, keepdims=True), 1e-6)
        sh = np.clip(n @ L, 0, 1) * 0.45 + 0.62
        col = T[np.floor(vv * th).astype(int) % th, np.floor(uu * tw).astype(int) % tw] 
        if col.shape[-1] == 4: m &= col[..., 3] > 20
        col = col[..., :3] * sh[..., None]
        sl = (slice(y0, y1 + 1), slice(x0, x1 + 1)); upd = m & (z > zb[sl])
        zb[sl][upd] = z[upd]; img[sl][upd, :3] = np.clip(col[upd], 0, 255); img[sl][upd, 3] = 255
    a = np.array(Image.fromarray(img, 'RGBA').resize((S, S), Image.LANCZOS))
    al = a[..., 3] > 100
    # авто-яркость: слишком тёмные дроны подтягиваем, слишком светлые приглушаем
    lum = a[..., :3][al].astype(float).mean()
    k = 1.0
    if lum < lo: k = min(lo / max(lum, 1), 4.0)
    elif lum > max(185, lo): k = max(185, lo) / lum
    a[..., :3] = np.clip(a[..., :3].astype(float) * k, 0, 255).astype(np.uint8)
    out = np.zeros_like(al)
    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)): out |= np.roll(np.roll(al, dx, 1), dy, 0)
    ol = out & ~al
    base = a[..., :3].astype(float)
    for yy, xx in zip(*np.nonzero(ol)):
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            if 0 <= yy + dy < S and 0 <= xx + dx < S and al[yy + dy, xx + dx]:
                a[yy, xx, :3] = (base[yy + dy, xx + dx] * 0.35).astype(np.uint8); break
    a[..., 3] = np.where(al | ol, 255, 0); a[~(al | ol)] = 0
    return Image.fromarray(a, 'RGBA'), lum, k


def job(name):
    im, lum, k = render(name)
    # без потерь по виду: палитра, если цветов <=256 (иначе обычный RGBA)
    q = im.convert('RGBA'); pal = q.quantize(colors=128, method=Image.Quantize.FASTOCTREE, dither=Image.Dither.NONE)
    for v in VERS:
        p = os.path.join(ROOT, v, 'src/main/resources/assets/airwar/textures/item', name + '.png')
        if os.path.isdir(os.path.dirname(p)): q.save(p, optimize=True)
    return name, round(lum), round(k, 2), os.path.getsize(os.path.join(ROOT, VERS[0], 'src/main/resources/assets/airwar/textures/item', name + '.png'))


if __name__ == '__main__':
    names = sys.argv[1:] or NAMES
    with Pool() as p:
        for r in p.imap_unordered(job, names): print(r)
