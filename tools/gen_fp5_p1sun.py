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
BLACK, ARM, MOTOR = (0, 0, 256, 128), (8, 136, 72, 248), (6, 6, 40, 40)
# отдельные участки атласа P1-Sun (координаты в 256-х долях, картинка 512x512)
HOUSING, METAL, BARREL = (84, 140, 124, 244), (130, 200, 138, 208), (140, 140, 180, 180)
LENS = (202, 138, 246, 182)
BLADE, BAND, TIP = (142, 200, 150, 208), (156, 200, 164, 208), (170, 200, 178, 208)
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
        a = i * 3 + j; I += [(a, a + 4, a + 1), (a, a + 3, a + 4)]
body.add(Q, I, [(40, 40)] * len(Q))
body.loft([(z, rad(z) * .3) for z in np.linspace(-8.2, -4.6, 8)], n=32, reg=DARK)  # дно ниши
for i in range(48):  # стенки ниши, чтобы не было просвета внутрь корпуса
    W = []
    for q, f_ in ((t[i], 1), (t[i + 1], 1), (t[i + 1], .3), (t[i], .3)):
        z = ZC + HZ * .94 * np.cos(q); a = -np.pi / 2 + HA * .94 * np.sin(q); r = (rad(z) - .06) * f_
        W.append((r * np.cos(a), r * np.sin(a), z))
    for k3 in ((0, 1, 2), (0, 2, 3)):
        V = np.array([W[j] for j in k3])
        if np.cross(V[1] - V[0], V[2] - V[0]) @ (np.array((0, -1.0, ZC)) - V.mean(0)) < 0: V = V[::-1]
        body.add(V, [(0, 1, 2)], [(40, 40)] * 3)
tilt = np.radians(32)
fw = np.array((0, -np.sin(tilt), -np.cos(tilt))); rt = np.array((1., 0, 0)); up = np.cross(fw, rt)
O = np.array((0, -.62, -6.35))
def mid(reg): return [((reg[0] + reg[2]) / 2, (reg[1] + reg[3]) / 2)] * 3
def tri(a, b, c_, reg): body.add([a, b, c_], [(0, 1, 2)], mid(reg))
def pt(d, r, a): return O + fw * d + r * (np.cos(a) * rt + np.sin(a) * up)
def ring(d0, r0, d1, r1, reg, n=28):    # пояс объектива (между двумя окружностями)
    a = np.linspace(0, 2 * np.pi, n + 1)
    for i in range(n):
        A, B, C, D = pt(d0, r0, a[i]), pt(d0, r0, a[i + 1]), pt(d1, r1, a[i + 1]), pt(d1, r1, a[i])
        tri(A, B, C, reg); tri(A, C, D, reg)
# подвес: тёмно-серый корпус и боковые оси
box = [O + rt * x * .66 + up * y * .6 + fw * z * .42 - fw * .08 for x in (-1, 1) for y in (-1, 1) for z in (-1, 1)]
for q in ((0, 1, 3, 2), (4, 6, 7, 5), (0, 4, 5, 1), (2, 3, 7, 6), (0, 2, 6, 4), (1, 5, 7, 3)):
    tri(box[q[0]], box[q[1]], box[q[2]], HOUSING); tri(box[q[0]], box[q[2]], box[q[3]], HOUSING)
for x in (-1, 1):
    body.loft([(-6.62, .03), (-6.6, .24), (-6.1, .24), (-6.08, .03)], x * .74, -.62, 12, METAL)
# тубус: чёрная бленда, рифлёное кольцо фокусировки, серебристая кромка
ring(.3, .62, .56, .62, HOUSING); ring(.56, .62, .6, .58, METAL); ring(.6, .58, .86, .58, BARREL)
ring(.86, .58, .92, .54, METAL); ring(.92, .54, .92, .46, METAL); ring(.92, .46, .8, .42, BARREL)
# выпуклая линза с рисунком объектива (плоская проекция на квадрат LENS)
lx, ly = (LENS[0] + LENS[2]) / 2, (LENS[1] + LENS[3]) / 2
lr = (LENS[2] - LENS[0]) / 2
rads, deps = (0, .16, .3, .42), (.9, .885, .85, .8)
def luv(r, a): return (lx + lr * r / .42 * np.cos(a), ly - lr * r / .42 * np.sin(a))
a = np.linspace(0, 2 * np.pi, 29)
for k in range(3):
    for i in range(28):
        q = [(rads[k], a[i], deps[k]), (rads[k + 1], a[i], deps[k + 1]), (rads[k + 1], a[i + 1], deps[k + 1]), (rads[k], a[i + 1], deps[k])]
        for t3 in ((0, 1, 2), (0, 2, 3)):
            if k == 0 and t3 == (0, 2, 3): continue
            body.add([pt(q[j][2], q[j][0], q[j][1]) for j in t3], [(0, 1, 2)], [luv(q[j][0], q[j][1]) for j in t3])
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
        # сечения лопасти: (вылет, передняя кромка, задняя кромка); чёрная, серая полоска, светлый кончик
        cut = [(.25, -.15, .15), (.7, -.33, .24), (1.15, -.34, .26), (1.5, -.3, .23), (1.68, -.27, .21),
               (1.95, -.2, .17), (2.1, -.11, .1), (2.16, -.01, .02)]
        for i in range(len(cut) - 1):
            (q0, a0, b0), (q1, a1, b1) = cut[i], cut[i + 1]
            V = [o + d * q + t * w + (0, 0, w * .35) for q, w in ((q0, a0), (q1, a1), (q1, b1), (q0, b0))]
            reg = BLADE if i < 3 else BAND if i == 3 else TIP
            r.flat(V, [(0, 1, 2), (0, 2, 3)], [((reg[0] + reg[2]) / 2, (reg[1] + reg[3]) / 2)] * 4)
    p, n, u, i = r.data(); off = len(P); P += list(p); N += list(n); U += list(u); I += list(i + off); counts.append(len(i))
P, N, U, I = map(np.array, (P, N, U, I))
def lens_texture(n):
    """линза: чёрное кольцо, глубокое стекло с просветлением (синий/фиолетовый), зрачок и два блика"""
    k = 4; c = n * k / 2
    im = Image.new('RGB', (n * k, n * k), (8, 8, 10)); d = ImageDraw.Draw(im)
    def disc(r, col, dx=0., dy=0.): d.ellipse([c + (dx - r) * c, c + (dy - r) * c, c + (dx + r) * c, c + (dy + r) * c], fill=col)
    disc(.94, (46, 48, 54)); disc(.86, (6, 6, 8)); disc(.74, (38, 30, 70)); disc(.64, (20, 44, 82))
    disc(.5, (26, 82, 118), .04, .05); disc(.4, (12, 30, 56)); disc(.24, (2, 4, 9))
    disc(.2, (232, 244, 255), -.3, -.32); disc(.09, (170, 214, 255), .27, .3)
    return im.resize((n, n), Image.LANCZOS)

def sun_atlas():
    rng = np.random.default_rng(5)
    a = np.array((15, 16, 18), float) + (rng.random((512, 512, 1)) - .5) * 3
    im = Image.fromarray(a.clip(0, 255).astype('uint8')); d = ImageDraw.Draw(im)
    for x in (.18, .74): d.line([int(x * 512), 0, int(x * 512), 255], fill=(34, 36, 40), width=2)
    def box(reg, col): d.rectangle([reg[0] * 2 - 4, reg[1] * 2 - 4, reg[2] * 2 + 3, reg[3] * 2 + 3], fill=col)
    box(HOUSING, (58, 62, 68)); box(METAL, (132, 138, 146)); box(BARREL, (14, 14, 16))
    box(BLADE, (10, 10, 11)); box(BAND, (78, 82, 88)); box(TIP, (196, 200, 204))
    im.paste(lens_texture((LENS[2] - LENS[0]) * 2), (LENS[0] * 2, LENS[1] * 2))
    font = ImageFont.load_default(size=40)
    t = Image.new('L', (170, 50), 0); ImageDraw.Draw(t).text((85, 25), 'P1-SUN', font=font, fill=255, anchor='mm', stroke_width=1, stroke_fill=255)
    t = t.rotate(180).resize((200, 46))
    for ang in (.5,):  # только один борт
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
        render(name, data=d, T=np.array(tex.convert('RGBA')), fill=.74 if name == 'strizh' else 1)[0].save(A + f'/textures/item/{name}.png', optimize=True)
np.savez('/tmp/models.npz', sP=P, sU=U, sI=I, fP=FP[0], fU=FP[2], fI=FP[3])
fp_tex.save('/tmp/fp.png'); sun_tex.save('/tmp/sun.png')
print('FP-5', len(FP[0]), len(FP[3]), '| P1-Sun', len(P), len(I))
