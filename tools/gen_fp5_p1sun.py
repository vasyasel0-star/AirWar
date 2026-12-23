#!/usr/bin/env python3
"""Гладкие меши FP-5 (AMS3) и P1-Sun (AMS2, 4 винта), атласы и иконки. Запуск: python3 tools/gen_fp5_p1sun.py
Единицы меша: px (16 = блок), нос в -z, +y вниз."""
import os, struct
import numpy as np
from PIL import Image, ImageDraw, ImageFont
from render_icons import render
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
BODY, PAINT, DARK, GLASS = (0, 0, 256, 128), (8, 136, 120, 248), (136, 136, 184, 248), (200, 136, 248, 248)

def atlas(body, lines, nose):
    rng = np.random.default_rng(5)
    a = np.array(body, float) + (rng.random((256, 256, 1)) - .5) * 7
    im = Image.fromarray(a.clip(0, 255).astype('uint8')); d = ImageDraw.Draw(im)
    d.rectangle([0, 0, int(nose * 256), 127], fill=tuple(int(c * .55) for c in body))
    for x in lines: d.line([int(x * 256), 0, int(x * 256), 127], fill=tuple(int(c * .65) for c in body))
    d.rectangle(DARK, fill=(9, 9, 11)); d.rectangle(GLASS, fill=(26, 48, 66))
    return im

class Mesh:
    def __init__(s): s.P, s.N, s.U, s.I = [], [], [], []
    def add(s, P, I, uv):
        P = np.array(P, float); I = np.array(I)
        a, b, c = P[I[:, 0]], P[I[:, 1]], P[I[:, 2]]
        fn = np.cross(b - a, c - a); keep = np.linalg.norm(fn, axis=1) > 1e-7; I, fn = I[keep], fn[keep]
        # сглаживание по совпадающим точкам внутри одной детали
        _, g = np.unique(np.round(P, 4), axis=0, return_inverse=True); g = g.reshape(-1)
        vn = np.zeros((g.max() + 1, 3))
        for k in range(3): np.add.at(vn, g[I[:, k]], fn)
        N = vn[g]; N /= np.linalg.norm(N, axis=1, keepdims=True) + 1e-12
        off = len(s.P); s.P += list(P); s.N += list(N); s.U += list(np.array(uv) / 256); s.I += list(I + off)
    def flat(s, P, I, uv):  # плоские грани
        P = np.array(P, float)
        for t in I: s.add(P[list(t)], [(0, 1, 2)], [uv[i] for i in t])
    def loft(s, secs, cx=0., cy=0., n=32, reg=BODY, span=None, inward=False):
        """тело вращения вокруг оси z; secs = [(z, радиус)]"""
        z0, z1 = span or (secs[0][0], secs[-1][0]); x0, y0, x1, y1 = reg; P, U, I = [], [], []
        for z, r in secs:
            for j in range(n + 1):
                a = 2 * np.pi * j / n
                P.append((cx + r * np.cos(a), cy + r * np.sin(a), z))
                U.append((x0 + (x1 - x0) * np.clip((z - z0) / (z1 - z0 + 1e-9), 0, 1), y0 + (y1 - y0) * j / n))
        for i in range(len(secs) - 1):
            for j in range(n):
                a = i * (n + 1) + j; b = a + n + 1
                I += [(a, a + 1, b + 1), (a, b + 1, b)]
        if inward: I = [(a, c, b) for a, b, c in I]
        s.add(P, I, U)
    def fin(s, root, tip, th, reg=PAINT):
        """крыло с обтекаемым профилем; root/tip = (передняя точка xyz, хорда)"""
        (p0, c0), (p1, c1) = (np.array(root[0], float), root[1]), (np.array(tip[0], float), tip[1])
        side = np.cross(p1 - p0, (0, 0, 1)); side /= np.linalg.norm(side)
        prof = [(0, 0), (.1, .7), (.3, 1), (.65, .7), (1, .06), (.65, -.7), (.3, -1), (.1, -.7)]
        k = len(prof); P, U = [], []; x0, y0, x1, y1 = reg
        for e, (p, c, t) in enumerate(((p0, c0, th), (p1, c1, th * .6))):
            for u, w in prof:
                P.append(p + np.array((0, 0, u * c)) + side * w * t / 2); U.append((x0 + (x1 - x0) * u, y0 + (y1 - y0) * e))
        I = []
        for i in range(k):
            j = (i + 1) % k; I += [(i, j, j + k), (i, j + k, i + k)]
        for i in range(1, k - 1): I += [(0, i + 1, i), (k, k + i, k + i + 1)]
        P = np.array(P)
        a, b, c = P[np.array(I)].transpose(1, 0, 2)
        if np.einsum('ij,ij->', a, np.cross(b, c)) < 0: I = [(a, c, b) for a, b, c in I]
        s.add(P, I, U)
    def data(s):
        P, N, U, I = map(np.array, (s.P, s.N, s.U, s.I)); assert len(P) < 65536
        return P, N, U, I

def weld(P, N, U, I, counts=None):
    key = np.hstack([P.astype('<f4'), np.round(N * 127), U.astype('<f4')])
    used = np.unique(I)
    _, first, inv = np.unique(key[used], axis=0, return_index=True, return_inverse=True)
    remap = np.zeros(len(P), int); remap[used] = inv.reshape(-1)
    keep = used[first]
    return P[keep], N[keep], U[keep], remap[I]

def pack(P, N, U, I):
    return P.astype('<f4').tobytes() + np.round(N * 127).astype('i1').tobytes() + U.astype('<f4').tobytes() + I.astype('<u2').tobytes()

def ogive(z0, z1, r, n=12):
    return [(z0 + (z1 - z0) * t, max(.03, r * (1 - (1 - t) ** 2) ** .55)) for t in np.linspace(0, 1, n)]

# ---------------- FP-5: длина 128 px (8 блоков) ----------------
f = Mesh(); R, Y = 6.0, -5.0
f.loft(ogive(-64, -46, R, 16) + [(z, R) for z in (-30, -10, 10, 30, 44)] + [(50, 5.5), (56, 4.4), (61, 2.8), (64, .05)], 0, Y)
for s in (1, -1):
    f.fin(((s * 5, Y + 1.5, -5), 14), ((s * 33, Y + 1.5, -1), 8), 2.0)
    for ang in (35, -35):
        c, sn = np.cos(np.radians(ang)), np.sin(np.radians(ang))
        f.fin(((s * 3.5 * c, Y + 3.5 * sn, 46), 12), ((s * 17 * c, Y + 17 * sn, 52), 7), 1.0)
EY = Y - R - 5.6
f.loft([(16, 4.3), (17.5, 4.9), (24, 5.2), (40, 4.9), (50, 3.9), (55, 3.2)], 0, EY, 28)
f.loft([(16, 4.3), (15.6, 4.0), (16.4, 3.6)], 0, EY, 28, PAINT)
f.loft([(16.4, 3.6), (21, 3.4), (21.01, .05)], 0, EY, 28, DARK, inward=True)
f.loft([(18, .05), (19, .8), (21, 1.2)], 0, EY, 16, PAINT)
f.loft([(55, 3.2), (55.01, 2.6), (52, 2.2), (51.99, .05)], 0, EY, 24, DARK)
for i in range(12):
    a = 2 * np.pi * i / 12
    pt = lambda r, b, z: (r * np.cos(b), EY + r * np.sin(b), z)
    f.flat([pt(1, a, 20.2), pt(3.45, a, 19.8), pt(3.45, a + .3, 20.8), pt(1, a + .3, 20.8)], [(0, 2, 1), (0, 3, 2)], [(20, 150), (100, 150), (100, 230), (20, 230)])
f.fin(((0, Y - R + 1, 24), 24), ((0, EY + 3.5, 28), 18), 3.6)
f.loft([(-42, .05), (-41, 1.1), (-39.5, .05)], 0, Y + R, 12, GLASS)
FP = f.data()
fp_tex = atlas((17, 18, 21), [.13, .27, .46, .66, .88], .085)

# ---------------- P1-Sun: чёрный, камера в носу ----------------
BLACK, ARM, SILVER, MOTOR = (0, 0, 256, 128), (8, 136, 72, 248), (80, 136, 128, 248), (6, 6, 40, 40)
body = Mesh()
zs = [-8.6, -8.55, -8.45, -8.3, -8.15, -7.9, -7.6, -7.2, -6.7, -6.1, -5.4, -4.6, -3.6, -1, 2, 4.5, 6.4, 7.8, 8.5, 8.6]
rs = [.03, .25, .45, .62, .75, .96, 1.15, 1.36, 1.55, 1.72, 1.85, 1.94, 2.0, 2.05, 2.0, 1.8, 1.45, 1.0, .55, .03]
rad = lambda z: np.interp(z, zs, rs)
fine = np.unique(np.concatenate([np.linspace(-8.3, -4.4, 24), zs]))
shell = Mesh(); shell.loft([(z, rad(z)) for z in fine], n=48, reg=BLACK, span=(-8.6, 8.6))
P0, N0, U0, I0 = shell.data()
ZC, HZ, HA = -6.55, 1.55, .62          # овальное окно сверху на носу
c = P0[I0].mean(1)
da = np.angle(np.exp(1j * (np.arctan2(c[:, 1], c[:, 0]) + np.pi / 2)))
keep = ((c[:, 2] - ZC) / HZ) ** 2 + (da / HA) ** 2 > 1
body.P, body.N, body.U, body.I = list(P0), list(N0), list(U0), list(I0[keep])
t = np.linspace(0, 2 * np.pi, 49)       # гладкий бортик вокруг окна
Q, I = [], []
for q in t:
    for grow, lift in ((.93, -.06), (1.0, .07), (1.1, .0)):
        z = ZC + HZ * grow * np.cos(q); a = -np.pi / 2 + HA * grow * np.sin(q); r = rad(z) + lift
        Q.append((r * np.cos(a), r * np.sin(a), z))
for i in range(48):
    for j in range(2):
        a = i * 3 + j; I += [(a, a + 1, a + 4), (a, a + 4, a + 3)]
body.add(Q, I, [(40, 40)] * len(Q))
body.loft([(z, rad(z) * .3) for z in np.linspace(-8.2, -4.6, 8)], n=32, reg=DARK, inward=True)  # дно ниши
tilt = np.radians(32)
fw = np.array((0, -np.sin(tilt), -np.cos(tilt))); rt = np.array((1., 0, 0)); up = np.cross(fw, rt)
O = np.array((0, -.62, -6.35))
def mid(reg): return [((reg[0] + reg[2]) / 2, (reg[1] + reg[3]) / 2)] * 3
def tri(a, b, c_, reg): body.add([a, b, c_], [(0, 1, 2)], mid(reg))
box = [O + rt * x * .58 + up * y * .52 + fw * z * .5 for x in (-1, 1) for y in (-1, 1) for z in (-1, 1)]
for q in ((0, 1, 3, 2), (4, 6, 7, 5), (0, 4, 5, 1), (2, 3, 7, 6), (0, 2, 6, 4), (1, 5, 7, 3)):
    tri(box[q[0]], box[q[1]], box[q[2]], SILVER); tri(box[q[0]], box[q[2]], box[q[3]], SILVER)
def disc(d0, r0, d1, r1, reg, n=28):    # кольцо объектива
    ring = lambda d, r: [O + fw * d + r * (np.cos(a) * rt + np.sin(a) * up) for a in np.linspace(0, 2 * np.pi, n + 1)]
    A, B = ring(d0, r0), ring(d1, r1)
    for i in range(n):
        tri(A[i], A[i + 1], B[i + 1], reg); tri(A[i], B[i + 1], B[i], reg)
disc(.5, .44, .74, .42, DARK); disc(.74, .42, .74, .3, SILVER); disc(.74, .3, .66, .26, DARK)
disc(.66, .26, .77, .14, GLASS); disc(.77, .14, .8, .005, GLASS)
for k in range(4):  # крылышки и гондолы моторов
    a = np.pi / 4 + k * np.pi / 2; c, s = np.cos(a), np.sin(a)
    body.fin(((1.6 * c, 1.6 * s, 2.3), 4.2), ((6.7 * c, 6.7 * s, 2.8), 3.6), .5, ARM)
    mx, my = 6.9 * c, 6.9 * s
    body.loft([(.6, .03), (1.3, .38), (2.3, .68), (3.4, .82), (4.9, .84)], mx, my, 24, MOTOR)
    body.loft([(4.9, .84), (5.0, .72), (6.6, .72), (6.7, .6)], mx, my, 24, MOTOR)
    body.loft([(6.7, .6), (7.05, .42), (7.06, .03)], mx, my, 24, DARK)
for k in range(4):  # хвостовые стабилизаторы
    a = np.pi / 4 + k * np.pi / 2; c, s = np.cos(a), np.sin(a)
    body.fin(((1.1 * c, 1.1 * s, 6.0), 2.7), ((3.4 * c, 3.4 * s, 7.6), 1.5), .25, MOTOR)
P, N, U, I = map(list, body.data()); counts = []; nbody = len(I); cx, cy = [], []
for k in range(4):
    a = np.pi / 4 + k * np.pi / 2; mx, my = 6.9 * np.cos(a), 6.9 * np.sin(a); cx.append(mx); cy.append(my)
    r = Mesh()
    r.loft([(7.05, .36), (7.55, .3), (7.95, .03)], mx, my, 14, MOTOR)
    for b in (.3, .3 + np.pi):
        d = np.array((np.cos(b), np.sin(b), 0)); t = np.array((-d[1], d[0], 0)); o = np.array((mx, my, 7.35))
        pts = [o + d * q + t * w + (0, 0, w * .35) for q, w in ((.25, -.14), (.9, -.34), (1.75, -.2), (2.05, 0), (1.75, .14), (.9, .24), (.25, .14))]
        r.flat(pts, [(0, i, i + 1) for i in range(1, 6)], [(150, 150)] * 7)
    p, n, u, i = r.data(); off = len(P); P += list(p); N += list(n); U += list(u); I += list(i + off); counts.append(len(i))
P, N, U, I = map(np.array, (P, N, U, I))
def sun_atlas():
    rng = np.random.default_rng(5)
    a = np.array((15, 16, 18), float) + (rng.random((512, 512, 1)) - .5) * 3
    im = Image.fromarray(a.clip(0, 255).astype('uint8')); d = ImageDraw.Draw(im)
    for x in (.18, .74): d.line([int(x * 512), 0, int(x * 512), 255], fill=(34, 36, 40), width=2)
    d.rectangle([160, 272, 255, 495], fill=(44, 47, 52))                     # корпус камеры
    d.rectangle([272, 272, 367, 495], fill=(7, 7, 8)); d.rectangle([400, 272, 495, 495], fill=(30, 58, 82))
    font = ImageFont.load_default(size=40)
    t = Image.new('L', (170, 50), 0); ImageDraw.Draw(t).text((85, 25), 'P1-SUN', font=font, fill=255, anchor='mm', stroke_width=1, stroke_fill=255)
    t = t.rotate(180).resize((200, 46))
    for ang in (.75, .5):  # верх и бок
        im.paste((232, 234, 236), (130, int(ang * 256) - 23), t)
    return im

sun_tex = sun_atlas()

FP = weld(*FP); P, N, U, I = weld(P, N, U, I)
for ver in ('forge-1.20.1', 'neoforge-1.21.1'):
    A = os.path.join(ROOT, ver, 'src/main/resources/assets/airwar')
    open(A + '/meshes/fp_5.mesh', 'wb').write(struct.pack('<4sIIIff', b'AMS3', len(FP[0]), len(FP[3]), len(FP[3]), 0, 0) + pack(*FP))
    open(A + '/meshes/strizh.mesh', 'wb').write(struct.pack('<4sIII4i4f4f', b'AMS2', len(P), len(I), nbody, *counts, *cx, *cy) + pack(P, N, U, I))
    for name, d, tex in (('fp_5', FP, fp_tex), ('strizh', (P, N, U, I), sun_tex)):
        tex.save(A + f'/textures/entity/drone/{name}.png', optimize=True)
        render(name, data=d, T=np.array(tex.convert('RGBA')))[0].save(A + f'/textures/item/{name}.png', optimize=True)
np.savez('/tmp/models.npz', sP=P, sU=U, sI=I, fP=FP[0], fU=FP[2], fI=FP[3])
fp_tex.save('/tmp/fp.png'); sun_tex.save('/tmp/sun.png')
print('FP-5', len(FP[0]), len(FP[3]), '| P1-Sun', len(P), len(I))
