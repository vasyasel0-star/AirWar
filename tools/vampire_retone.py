#!/usr/bin/env python3
"""
Vampire (DJI Mavic 3 со сбросом): светлее корпус + карбоновые лучи под винтами.

* Текстура: оригинал (tools/vampire_original/vampire.png) осветляется гаммой (GAMMA), камуфляж гранат,
  оранжевые концы винтов не трогаются. В свободном месте атласа (CARBON_X, CARBON_Y) рисуется
  карбоновое плетение twill 2x2.
* Меш (AMS2, группы роторов сохраняются): у 4 лучей (цилиндры, ищутся по связным компонентам вблизи
  позиции) пересчитываются UV - цилиндрическая развёртка по плетению, торцы - на сплошной тёмный пиксель.
  Меш лежит в tools/vampire_original/vampire.mesh, скрипт можно запускать сколько угодно раз.

Запуск из корня репозитория:  python3 tools/vampire_retone.py
"""
import os, sys, struct, math
import numpy as np
from PIL import Image
from scipy.sparse import coo_matrix
from scipy.sparse.csgraph import connected_components

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
ORIG = os.path.join(HERE, 'vampire_original')
VERS = ('forge-1.20.1', 'neoforge-1.21.1')
GAMMA = float(os.environ.get('VAMPIRE_GAMMA', '0.50'))   # меньше = светлее
CARBON_X, CARBON_Y, CARBON_W, CARBON_H = 440, 59, 64, 144
TEX = 512


def load_ams2(path):
    d = open(path, 'rb').read()
    assert d[:4] == b'AMS2'
    nv, t, ps = struct.unpack('<III', d[4:16])
    head = d[16:64]                      # 4 int (кол-во тр. роторов) + 4 cx + 4 cz
    off = 64
    P = np.frombuffer(d[off:off + nv * 12], '<f4').reshape(-1, 3).copy(); o = off + nv * 12
    N = np.frombuffer(d[o:o + nv * 3], 'i1').reshape(-1, 3).copy(); o += nv * 3
    U = np.frombuffer(d[o:o + nv * 8], '<f4').reshape(-1, 2).copy(); o += nv * 8
    I = np.frombuffer(d[o:o + t * 6], '<u2').reshape(-1, 3).copy()
    return P, N, U, I, ps, head


def save_ams2(path, P, N, U, I, ps, head):
    out = b'AMS2' + struct.pack('<III', len(P), len(I), ps) + head
    out += P.astype('<f4').tobytes() + N.astype('i1').tobytes() + U.astype('<f4').tobytes() + I.astype('<u2').tobytes()
    open(path, 'wb').write(out)
    return len(out)


def carbon_patch(w, h):
    """Twill 2x2: tow 4 px, у каждой нити поперечный профиль (блик в центре) и свой угол блика."""
    img = np.zeros((h, w, 3), np.float32)
    base = np.array([26, 28, 32], np.float32)
    hi = np.array([104, 110, 122], np.float32)
    T = 4
    for y in range(h):
        for x in range(w):
            cx, cy = x // T, y // T
            warp_over = ((cx + cy) // 2) % 2 == 0
            fx, fy = (x % T + 0.5) / T, (y % T + 0.5) / T
            # поперёк нити - косинусный профиль, вдоль - лёгкое затемнение у концов (нить ныряет под другую)
            if warp_over:
                cross, along = fx, fy
            else:
                cross, along = fy, fx
            prof = math.sin(math.pi * cross) ** 1.5
            dive = 1.0 - 0.45 * abs(along - 0.5) * 2 * 0.6
            k = prof * dive * (0.92 if warp_over else 0.62)
            img[y, x] = base + (hi - base) * k
    # лёгкая «лаковая» вертикальная полоса, чтобы палка читалась объёмно (UV: u вокруг окружности)
    xs = (np.arange(w) + 0.5) / w
    sheen = 1.0 + 0.28 * np.exp(-((xs - 0.30) ** 2) / 0.006)[None, :, None] - 0.18 * np.exp(-((xs - 0.80) ** 2) / 0.02)[None, :, None]
    img *= sheen
    return np.clip(img, 0, 255).astype(np.uint8)


def lighten(rgb, gamma, skip_mask):
    f = rgb.astype(np.float32) / 255.0
    g = np.power(f, gamma) * 255.0
    mx, mn = f.max(2), f.min(2)
    sat = (mx - mn) / np.maximum(mx, 1e-4)
    keep = skip_mask | ((sat > 0.5) & (mx > 0.35))        # оранжевые концы винтов и пр. насыщенные яркие цвета
    out = np.where(keep[..., None], rgb.astype(np.float32), g)
    return np.clip(out, 0, 255).astype(np.uint8)


def find_arms(P, I, ps):
    body = I[:ps]
    _, inv = np.unique(np.round(P, 3), axis=0, return_inverse=True); inv = inv.ravel()
    n = inv.max() + 1
    r = np.concatenate([inv[body[:, 0]], inv[body[:, 1]]]); c = np.concatenate([inv[body[:, 1]], inv[body[:, 2]]])
    _, lab = connected_components(coo_matrix((np.ones(len(r)), (r, c)), shape=(n, n)), directed=False)
    tl = lab[inv[body[:, 0]]]
    arms = []
    for ci in np.unique(tl):
        t = np.where(tl == ci)[0]
        vs = np.unique(body[t]); p = P[vs]
        # луч: 120 треугольников, вытянутый цилиндр на высоте -3.4..-2.0, длиной 4..6
        ext = p.max(0) - p.min(0)
        if len(t) == 120 and -3.6 < p[:, 1].min() and p[:, 1].max() < -1.9 and 3.5 < np.sort(ext)[-1] < 6.5 and np.sort(ext)[0] < 1.6:
            arms.append(t)
    assert len(arms) == 4, 'expected 4 arms, got %d' % len(arms)
    return arms


def remap_arm(P, N, U, I, tri_ids, cap_uv, u0, v0, W, H):
    """Возвращает (новые вершины P,N,U) и правит I на месте для треугольников tri_ids."""
    vs = np.unique(I[tri_ids]); p = P[vs].astype(np.float64)
    c = p.mean(0)
    _, _, vt = np.linalg.svd(p - c); axis = vt[0]
    e1 = vt[1]; e2 = np.cross(axis, e1)
    t_all = (p - c) @ axis; tmin, tmax = t_all.min(), t_all.max()
    L = tmax - tmin
    # окружность по среднему радиусу
    rr = np.hypot((p - c) @ e1, (p - c) @ e2); circ = 2 * math.pi * rr.mean()
    ppu = min(W / circ, (H - 2) / L)                       # px на единицу, изотропно
    newP, newN, newU = [], [], []
    cache = {}
    base = len(P)

    def vert(v, kind, ang_shift):
        key = (v, kind, ang_shift)
        if key in cache: return cache[key]
        pv = P[v].astype(np.float64)
        if kind == 'cap':
            uv = cap_uv
        else:
            q = pv - c
            th = math.atan2(q @ e2, q @ e1)
            th = (th - theta_ref) % (2 * math.pi) + ang_shift * 2 * math.pi
            tt = (q @ axis - tmin)
            uv = ((u0 + th / (2 * math.pi) * circ * ppu + (W - circ * ppu) * 0.5) / TEX, (v0 + 1 + tt * ppu) / TEX)
        newP.append(P[v]); newN.append(N[v]); newU.append(uv)
        cache[key] = base + len(newP) - 1
        return cache[key]

    # опорный угол шва: чуть меньше минимального угла вершин
    ths = np.arctan2((p - c) @ e2, (p - c) @ e1)
    theta_ref = ths.min() - 1e-3
    for ti in tri_ids:
        tri = I[ti]
        nrm = N[tri].astype(np.float64) / 127.0
        cap = (np.abs(nrm @ axis) > 0.8).all()
        if cap:
            I[ti] = [vert(v, 'cap', 0) for v in tri]
            continue
        angs = []
        for v in tri:
            q = P[v].astype(np.float64) - c
            angs.append((math.atan2(q @ e2, q @ e1) - theta_ref) % (2 * math.pi))
        wrap = (max(angs) - min(angs)) > math.pi
        I[ti] = [vert(v, 'side', 1 if (wrap and a < math.pi) else 0) for v, a in zip(tri, angs)]
    return newP, newN, newU


def main():
    # ---- текстура ----
    src = np.array(Image.open(os.path.join(ORIG, 'vampire.png')).convert('RGBA'))
    rgb = src[..., :3]
    skip = np.zeros(rgb.shape[:2], bool)
    skip[415:512, 372:512] = True                          # камуфляж гранат и палитра материалов
    out = lighten(rgb, GAMMA, skip)
    patch = carbon_patch(CARBON_W, CARBON_H)
    out[CARBON_Y:CARBON_Y + CARBON_H, CARBON_X:CARBON_X + CARBON_W] = patch
    tex = np.dstack([out, src[..., 3]])
    # ---- иконка предмета ----
    icon = np.array(Image.open(os.path.join(ORIG, 'vampire_item.png')).convert('RGBA'))
    iskip = np.zeros(icon.shape[:2], bool)
    icon_rgb = lighten(icon[..., :3], GAMMA, iskip)
    icon = np.dstack([icon_rgb, icon[..., 3]])
    # ---- меш ----
    P, N, U, I, ps, head = load_ams2(os.path.join(ORIG, 'vampire.mesh'))
    arms = find_arms(P, I, ps)
    body_t = np.arange(ps)
    cap_uv = ((CARBON_X + 8.5) / TEX, (CARBON_Y + 0.5) / TEX)
    addP, addN, addU = [], [], []
    for t in arms:
        a, b, c = remap_arm(np.vstack([P] + ([np.array(addP)] if addP else [])),
                            np.vstack([N] + ([np.array(addN)] if addN else [])),
                            np.vstack([U] + ([np.array(addU)] if addU else [])),
                            I, t, cap_uv, CARBON_X, CARBON_Y, CARBON_W, CARBON_H)
        addP += a; addN += b; addU += c
    P2 = np.vstack([P, np.array(addP, np.float32)]); N2 = np.vstack([N, np.array(addN, np.int8)])
    U2 = np.vstack([U, np.array(addU, np.float32)])
    assert len(P2) < 65535
    for v in VERS:
        d = os.path.join(ROOT, v, 'src/main/resources/assets/airwar')
        Image.fromarray(tex, 'RGBA').save(os.path.join(d, 'textures/entity/drone/vampire.png'), optimize=True)
        Image.fromarray(icon, 'RGBA').save(os.path.join(d, 'textures/item/vampire.png'), optimize=True)
        sz = save_ams2(os.path.join(d, 'meshes/vampire.mesh'), P2, N2, U2, I, ps, head)
        print('written', v, 'mesh', sz, 'bytes, verts', len(P), '->', len(P2))


if __name__ == '__main__':
    main()
