#!/usr/bin/env python3
"""Молния-1: низкополигональный меш (AMS3), текстура 128x128 и иконка для обеих версий.
Запуск из корня репозитория:  python3 tools/gen_molniya.py   (нужны Pillow и numpy)
Координаты: 16 ед. = 1 блок, +y вниз, нос в -z. Треугольники винта идут в конце (propStart)."""
import os, sys, math, struct, random
import numpy as np
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
VERS = ('forge-1.20.1', 'neoforge-1.21.1')
W = 128
# область атласа: x, y, ширина, высота
REG = {'wing': (0, 0, 128, 40), 'ply': (0, 40, 64, 24), 'alu': (64, 40, 64, 8), 'blue': (64, 48, 24, 16),
       'black': (88, 48, 16, 16), 'red': (104, 48, 8, 16), 'green': (112, 48, 16, 16), 'tail': (0, 64, 64, 32), 'yellow': (64, 64, 16, 16), 'white': (80, 64, 8, 8)}


def texture():
    rnd = random.Random(1)
    im = Image.new('RGBA', (W, W), (128, 128, 128, 255)); d = ImageDraw.Draw(im)

    def fill(name, col, noise=4):
        x, y, w, h = REG[name]
        for j in range(y, y + h):
            for i in range(x, x + w):
                k = rnd.choice((-noise, 0, 0, noise))
                im.putpixel((i, j), tuple(max(0, min(255, c + k)) for c in col) + (255,))
        return x, y, w, h
    for name in ('wing', 'tail'):
        x, y, w, h = fill(name, (172, 175, 176))
        d.line((x, y + 2, x + w - 1, y + 2), fill=(192, 195, 196))          # передняя кромка
        d.line((x, y + h - 9, x + w - 1, y + h - 9), fill=(146, 149, 151))  # стык панели
        for i in range(x + 3, x + w, 14):
            d.point((i, y + h - 6), fill=(90, 90, 92))
    for i in (22, 104):                                                     # чёрные лючки на крыле
        d.rectangle((i, 14, i + 4, 19), fill=(42, 42, 45))
    for i in (44, 82):                                                      # полосы скотча
        d.rectangle((i, 0, i + 2, 39), fill=(194, 196, 194))
    x, y, w, h = fill('ply', (188, 146, 92), 5)
    for j in range(y + 2, y + h, 5):
        d.line((x, j, x + w - 1, j + 1), fill=(166, 125, 76))
    for i, j in ((6, 4), (30, 18), (52, 8), (14, 20)):
        d.rectangle((x + i, y + j, x + i + 1, y + j + 1), fill=(70, 56, 40))
    x, y, w, h = fill('alu', (168, 172, 178), 3)
    d.line((x, y + 2, x + w - 1, y + 2), fill=(214, 218, 222)); d.line((x, y + 6, x + w - 1, y + 6), fill=(122, 126, 132))
    x, y, w, h = fill('blue', (36, 112, 204), 4)                            # термоусадка аккумулятора
    d.line((x, y + 2, x + w - 1, y + 2), fill=(86, 160, 232))               # блик
    d.line((x, y + h - 3, x + w - 1, y + h - 3), fill=(24, 80, 152))        # шов
    fill('yellow', (222, 172, 40), 4)
    fill('white', (222, 224, 226), 3)
    fill('black', (34, 34, 37), 3); fill('red', (168, 40, 34), 3); fill('green', (84, 92, 62), 4)
    return im


V, N, U, I = [], [], [], []


def face(pts, reg, center):
    """Выпуклая грань; нормаль наружу от center, UV - плоская проекция в область атласа."""
    p = np.array(pts, float)
    n = np.cross(p[1] - p[0], p[2] - p[0]); n /= np.linalg.norm(n)
    if np.dot(n, p.mean(0) - center) < 0:
        p = p[::-1]; n = -n
    drop = int(np.argmax(np.abs(n)))
    a, b = {0: (2, 1), 1: (0, 2), 2: (0, 1)}[drop]
    return p, n, a, b


def solid(faces, reg):
    allp = np.array([q for f in faces for q in f], float)
    lo, hi = allp.min(0), allp.max(0); c = (lo + hi) / 2
    x, y, w, h = REG[reg]
    for f in faces:
        p, n, a, b = face(f, reg, c)
        base = len(V)
        for q in p:
            s = (q[a] - lo[a]) / max(hi[a] - lo[a], 1e-6); t = (q[b] - lo[b]) / max(hi[b] - lo[b], 1e-6)
            V.append(q); N.append(n); U.append(((x + 0.5 + s * (w - 1)) / W, (y + 0.5 + t * (h - 1)) / W))
        for k in range(1, len(p) - 1):
            I.append((base, base + k, base + k + 1))


def prism(profile, axis, a0, a1, reg):
    """Выдавливание выпуклого контура (2D) вдоль оси axis от a0 до a1."""
    def pt(uv, a):
        q = list(uv); q.insert(axis, a); return q
    n = len(profile)
    faces = [[pt(u, a0) for u in profile], [pt(u, a1) for u in profile]]
    faces += [[pt(profile[i], a0), pt(profile[(i + 1) % n], a0), pt(profile[(i + 1) % n], a1), pt(profile[i], a1)]
              for i in range(n)]
    solid(faces, reg)


def box(x0, x1, y0, y1, z0, z1, reg):
    prism([(y0, z0), (y1, z0), (y1, z1), (y0, z1)], 0, x0, x1, reg)


def ring(cu, cv, r, n=6):
    return [(cu + r * math.cos(2 * math.pi * i / n), cv + r * math.sin(2 * math.pi * i / n)) for i in range(n)]


def wire(path, r, reg, sides=4):
    """Тонкий провод вдоль ломаной."""
    p = np.array(path, float)
    x, y, w, h = REG[reg]
    rings = []
    ref = np.array((0.0, 1.0, 0.0))
    for i in range(len(p)):
        t = p[min(i + 1, len(p) - 1)] - p[max(i - 1, 0)]; t /= np.linalg.norm(t)
        a = np.cross(t, ref if abs(t @ ref) < 0.9 else (1.0, 0.0, 0.0)); a /= np.linalg.norm(a)
        b = np.cross(t, a); ref = np.cross(a, t)
        rings.append([p[i] + r * (a * math.cos(2 * math.pi * k / sides) + b * math.sin(2 * math.pi * k / sides))
                      for k in range(sides)])
    for i in range(len(p) - 1):
        c = (p[i] + p[i + 1]) / 2
        for k in range(sides):
            q, n, _, _ = face([rings[i][k], rings[i][(k + 1) % sides], rings[i + 1][(k + 1) % sides], rings[i + 1][k]], reg, c)
            base = len(V)
            for v in q:
                V.append(v); N.append(n); U.append(((x + w / 2) / W, (y + h / 2) / W))
            I.extend([(base, base + 1, base + 2), (base, base + 2, base + 3)])


def battery():
    """Небольшой синий аккумулятор: ребристые бока - видно банки под термоусадкой."""
    x0, x1, ribs = -1.4, 1.4, 5
    xs = [x0 + (x1 - x0) * i / (ribs * 2) for i in range(ribs * 2 + 1)]

    def section(x, k):
        cy, cz, hy, hz = -1.2, -2.4, 0.55 * k, 0.85 * k
        r = 0.22
        return [(x, cy + a, cz + b) for a, b in ((-hy + r, -hz), (hy - r, -hz), (hy, -hz + r), (hy, hz - r),
                                                 (hy - r, hz), (-hy + r, hz), (-hy, hz - r), (-hy, -hz + r))]
    rings = [section(x, 1.0 if i % 2 else 0.9) for i, x in enumerate(xs)]
    x, y, w, h = REG['blue']

    def add(pts, c):
        p, n, a, b = face(pts, 'blue', c)
        base = len(V)
        for q in p:
            V.append(q); N.append(n)
            U.append(((x + 0.5 + (q[0] - x0) / (x1 - x0) * (w - 1)) / W, (y + 0.5 + ((q[2] + 3.3) / 1.8) * (h - 1)) / W))
        for k in range(1, len(p) - 1):
            I.append((base, base + k, base + k + 1))
    for i in range(len(xs) - 1):
        c = np.array(((xs[i] + xs[i + 1]) / 2, -1.2, -2.4))
        for k in range(8):
            add([rings[i][k], rings[i][(k + 1) % 8], rings[i + 1][(k + 1) % 8], rings[i + 1][k]], c)
    add(rings[0], np.array((0.0, -1.2, -2.4))); add(rings[-1], np.array((0.0, -1.2, -2.4)))


def wires():
    """Два провода: от аккумулятора к правой трубе, дальше витками вокруг неё к мотору."""
    cx, cy, rr = -2.6, 1.35, 0.6                                            # ось правой трубы (правый борт = -x)
    z0, z1, turns, steps = -6.6, -11.4, 3.0, 36
    for k, reg in enumerate(('red', 'black')):
        ph = k * math.pi
        helix = [(cx + rr * math.cos(ph + 2 * math.pi * turns * i / steps),
                  cy + rr * math.sin(ph + 2 * math.pi * turns * i / steps),
                  z0 + (z1 - z0) * i / steps) for i in range(steps + 1)]
        o = -0.2 + 0.4 * k
        path = [(-1.85, -1.0, -4.4), (-2.1 + o, -0.75, -5.4), (-2.45 + o, -0.45, -6.2)] + helix + \
               [(-1.7 + o, 0.55 + o * 0.5, -12.0), (-0.5 + o, 0.55 + o * 0.5, -12.4)]
        wire(path, 0.13, reg)


def build():
    # крыло: профиль (y, z) с закруглённой передней кромкой
    prism([(0.45, -6.0), (-0.15, -5.4), (-0.35, -3.6), (0.1, 1.2), (0.55, 1.2), (0.9, -4.8)], 0, -17.0, 17.0, 'wing')
    for s in (-1, 1):
        box(*sorted((s * 8.0, s * 16.6)), 0.15, 0.5, 1.2, 3.0, 'ply')          # элероны из фанеры
        prism(ring(s * 2.6, 1.35, 0.45), 2, -12.6, 17.2, 'alu')                # две трубы-балки
    box(-3.2, 3.2, 0.6, 1.0, -13.0, -11.8, 'ply')                               # моторная перемычка
    prism(ring(0.0, 0.8, 0.95, 8), 2, -14.0, -13.0, 'black')                    # мотор
    prism(ring(0.0, 0.8, 0.6, 8), 2, -13.0, -12.2, 'red')
    box(-3.1, 3.1, -0.65, -0.2, -5.6, 1.0, 'ply')                               # центральная площадка
    battery()
    box(-2.15, -1.55, -1.3, -0.75, -4.45, -3.75, 'yellow')                      # силовой разъём
    box(-0.9, -0.35, -1.0, -0.65, -4.5, -4.0, 'white')                          # балансировочный разъём
    for o, reg in ((0.0, 'red'), (0.28, 'black')):                              # провода с торца аккумулятора
        wire([(-1.35, -1.45 + o, -2.7 + o), (-1.95, -1.75 + o, -2.9 + o), (-2.25, -1.6 + o, -3.5), (-1.85, -1.05, -4.0)], 0.11, reg)
    wire([(-1.35, -1.2, -2.1), (-1.6, -1.35, -3.0), (-1.2, -0.95, -3.8), (-0.65, -0.85, -4.2)], 0.08, 'black')
    wires()
    # хвост
    prism([(0.45, 12.0), (0.3, 16.8), (0.9, 16.8), (0.95, 12.3)], 0, -6.5, 6.5, 'tail')
    box(-6.2, 6.2, 0.45, 0.8, 16.8, 18.6, 'ply')                                # руль высоты
    prism([(0.35, 12.8), (-5.6, 15.6), (-5.6, 17.0), (0.35, 17.0)], 0, -0.25, 0.25, 'ply')   # киль
    prism([(0.1, 17.0), (-5.0, 17.0), (-5.0, 18.4), (0.1, 18.4)], 0, -0.18, 0.18, 'tail')    # руль направления
    # винт (в покое горизонтален, чтобы не уходил в землю)
    start = len(I)
    for s in (-1, 1):
        pts = [(s * 0.5, 0.45), (s * 2.2, 0.1), (s * 5.0, 0.52), (s * 5.0, 0.98), (s * 2.2, 1.4), (s * 0.5, 1.15)]
        prism(pts, 2, -14.45, -14.2, 'black')
    prism(ring(0.0, 0.8, 0.5, 6), 2, -14.9, -14.0, 'alu')
    return start


def main():
    start = build()
    P = np.array(V, '<f4'); Nn = np.clip(np.round(np.array(N) * 127), -127, 127).astype('i1')
    Uu = np.array(U, '<f4'); Ii = np.array(I, '<u2')
    mesh = struct.pack('<4sIIIff', b'AMS3', len(P), len(Ii), start, 0.0, 0.8) + P.tobytes() + Nn.tobytes() + Uu.tobytes() + Ii.tobytes()
    tex = texture()
    for v in VERS:
        A = os.path.join(ROOT, v, 'src/main/resources/assets/airwar')
        open(A + '/meshes/molniya.mesh', 'wb').write(mesh)
        tex.save(A + '/textures/entity/drone/molniya.png', optimize=True)
    sys.path.insert(0, os.path.join(ROOT, 'tools'))
    from render_icons import render
    icon = render('molniya')[0]
    for v in VERS:
        icon.save(os.path.join(ROOT, v, 'src/main/resources/assets/airwar/textures/item/molniya.png'), optimize=True)
    big = render('molniya', S=900, ss=2, yaw=35, pitch=40)[0]
    big2 = render('molniya', S=900, ss=2, yaw=90, pitch=89)[0]
    out = os.environ.get('PREVIEW')
    if out:
        c = Image.new('RGB', (1800, 900), (92, 94, 98)); c.paste(big, (0, 0), big); c.paste(big2, (900, 0), big2); c.save(out)
    print('vertices', len(P), 'triangles', len(Ii), 'mesh bytes', len(mesh), 'tex bytes', os.path.getsize(A + '/textures/entity/drone/molniya.png'),
          'y', P[:, 1].min(), P[:, 1].max())


if __name__ == '__main__':
    main()
