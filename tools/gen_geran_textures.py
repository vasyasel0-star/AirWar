#!/usr/bin/env python3
"""
Генератор текстур Шахед/Герань для AirWar (shahed_101/107/131/136, geran_2, geran_3).

Запуск из корня репозитория:
    python3 tools/gen_geran_textures.py            # перегенерировать PNG в обеих версиях мода
    python3 tools/gen_geran_textures.py --preview  # + картинки-превью сверху в tools/preview/

Как это работает
----------------
Модель крыла (GeranModels.wing) состоит из 192 тонких срезов по 0.25 ед. Каждому срезу
выдана СВОЯ группа из 8 пиксельных колонок атласа (см. WING_* константы - они должны
совпадать с GeranModels.java). Поэтому текстура крыла рисуется в НАСТОЯЩИХ координатах
крыла (x - размах, z - вдоль фюзеляжа), а скрипт сам раскладывает пиксели по колонкам.
Больше никаких рваных/разорванных линий: хочешь другую раскладку панелей - правь PANELS /
LINES ниже и запускай скрипт.

Координаты: x - вправо (зеркально, рисуем для x>=0), z: -26 = нос, +14 = задняя кромка.
"""
import math, os, sys
import numpy as np
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TEX_DIRS = [os.path.join(ROOT, v, 'src/main/resources/assets/airwar/textures/entity/drone')
            for v in ('forge-1.20.1', 'neoforge-1.21.1')]
NAMES = ['geran_3']   # only Geran-3 is being reworked now

SCALE = 4                      # 2048 px / 512 ед. UV
# --- должны совпадать с GeranModels.java ---
WING_V = 353                   # texOffs v крыла
WING_U0 = 40                   # базовый u
SLICE_COLS = 8                 # колонок атласа на один срез (2 ед. UV * 4 px)
SLICES = 192
TRAIL_Z = 14.0
def le_z(ax):  return -26.0 + 1.57 * ax          # передняя кромка
# --- тело ---
BODY_V = 307                   # texOffs v основной трубы (0, 300+(-26+33))
BODY_COL0 = 160                # колонка верхней грани трубы (u+d = 40 ед.)
BODY_COLS = 10                 # верх + низ грани
BODY_TOP_Z = 14.0

# ---------------- раскладка панелей (для x >= 0) ----------------
# прямоугольники: (x0, x1, z0, z1)  - рамка, линия 2 px
PANELS = [
    (4.4,  11.2,  3.6, 10.6),
    (7.4,  11.4, -6.8,  1.0),
    (7.4,  11.4, -15.3, -8.9),
    (14.8, 19.8,  4.0, 10.6),
    (13.4, 17.0, -3.2,  0.8),
]
# отрезки: (x0,z0,x1,z1)
LINES = [
    (3.35, -20.5, 3.35, 14.0),
    (3.35, 12.4, 22.5, 12.4),
]
LE_SEAM = 0                         # шов вдоль передней кромки убран (как на рисунке)


def classify(base):
    return 'light' if sum(base[:3]) / 3 > 110 else 'dark'


def palette(base):
    b = np.array(base[:3], int)
    if classify(base) == 'light':
        line = tuple(int(v * 0.58) for v in b)
        band = (14, 14, 15)
        panel = tuple(int(v * 0.985) for v in b)
    else:
        line = tuple(min(255, int(v + 36)) for v in b)
        band = (128, 132, 138)           # цвет "стали" из этого же атласа
        panel = tuple(min(255, int(v + 3)) for v in b)
    c4 = lambda c: tuple(int(v) for v in c) + (255,)
    return dict(base=c4(b), line=c4(line), band=c4(band), panel=c4(panel),
                rivet=c4(tuple(min(255, int(v) + 55) for v in b)), yellow=(225, 185, 40, 255))


def d_seg(px, pz, x0, z0, x1, z1):
    vx, vz = x1 - x0, z1 - z0
    L2 = vx * vx + vz * vz
    t = 0 if L2 == 0 else max(0, min(1, ((px - x0) * vx + (pz - z0) * vz) / L2))
    return math.hypot(px - (x0 + t * vx), pz - (z0 + t * vz))


def wing_color(x, z, pal):
    ax = abs(x)
    half = 0.20           # половина толщины линии (ед.) -> тонкая линия ~0.4 ед.
    for (x0, x1, z0, z1) in PANELS:
        edges = [(x0, z0, x1, z0), (x1, z0, x1, z1), (x1, z1, x0, z1), (x0, z1, x0, z0)]
        if any(d_seg(ax, z, *e) <= half for e in edges):
            return pal['line']
    for (x0, z0, x1, z1) in LINES:
        if d_seg(ax, z, x0, z0, x1, z1) <= half:
            return pal['line']
    # rivets just inside every panel corner / along edges
    for (x0, x1, z0, z1) in PANELS:
        for rx in np.arange(x0 + 0.6, x1, 1.3):
            for rz in (z0 + 0.6, z1 - 0.6):
                if math.hypot(ax - rx, z - rz) <= 0.17:
                    return pal['rivet']
        for rz in np.arange(z0 + 0.6, z1, 1.3):
            for rx in (x0 + 0.6, x1 - 0.6):
                if math.hypot(ax - rx, z - rz) <= 0.17:
                    return pal['rivet']
    # yellow stencil marks near trailing edge
    if 12.8 <= z <= 13.5:
        for (a0, a1) in ((5.2, 9.4), (14.4, 19.0)):
            k = int((ax - a0) * 4)
            if a0 <= ax <= a1 and k % 3 != 2 and (k * 7 + int(z * 9)) % 5 != 0:
                return pal['yellow']
    if LE_SEAM and 3.35 < ax < 23.0:
        # шов, параллельный передней кромке (расстояние по z)
        if abs(z - (le_z(ax) + LE_SEAM)) <= half * 1.3 and z < TRAIL_Z - 1:
            return pal['line']
    return pal['panel']


def paint_wing(a, pal):
    H, W = a.shape[:2]
    r0 = WING_V * SCALE
    # чистим всю область крыла
    a[r0: r0 + 44 * SCALE, 0: (WING_U0 + 2 * SLICES + 12) * SCALE] = pal['base']
    for k in range(SLICES):
        i = k - 96
        ax = abs(i * 0.25 + 0.125)
        f3 = le_z(ax)
        d = TRAIL_Z - f3
        x = i * 0.25 + 0.125
        c0 = WING_U0 * SCALE + SLICE_COLS * k          # колонка начала группы
        rows = int(math.ceil(d * SCALE))
        for r in range(rows + 4 * 3):
            if r < rows:
                z = TRAIL_Z - (r + 0.5) / SCALE
                col = wing_color(ax, z, pal)
            else:
                col = pal['base']                      # торец передней кромки
            a[r0 + r, c0: c0 + SLICE_COLS] = col


def paint_body(a, pal):
    # сброс старой чёрной полосы на носовом кольце (z=-29)
    a[1212:1226, 0:24] = pal['base']
    # новая полоса на трубе у перехода носового конуса: z in [-25.3,-24.0]
    z_a, z_b = -25.3, -24.0
    r_a = BODY_V * SCALE + int((BODY_TOP_Z - z_b) * SCALE)
    r_b = BODY_V * SCALE + int((BODY_TOP_Z - z_a) * SCALE)
    a[r_a:r_b, BODY_COL0: BODY_COL0 + BODY_COLS] = pal['band']
    # серые кольцевые швы на трубе убраны: затираем старые (2 px) копией соседней строки
    for z in (-17.75, 2.25, 9.0):
        r = BODY_V * SCALE + int((BODY_TOP_Z - z) * SCALE)
        a[r: r + 2, BODY_COL0: BODY_COL0 + BODY_COLS] = a[r - 1: r, BODY_COL0: BODY_COL0 + BODY_COLS]


def sim_top(a, W=1300, H=900, sc=17):
    """Симуляция вида сверху: как игра проецирует колонки на срезы крыла."""
    img = np.full((H, W, 3), (60, 110, 40), np.uint8)
    r0 = WING_V * SCALE
    for k in range(SLICES):
        i = k - 96
        ax = abs(i * 0.25 + 0.125)
        f3 = le_z(ax); d = TRAIL_Z - f3
        u = WING_U0 + 2 * k - math.floor(d)
        col = int(math.floor((u + d) * SCALE))
        x = i * 0.25
        for r in range(int(d * SCALE)):
            z = TRAIL_Z - (r + 0.5) / SCALE
            c = a[r0 + r, col]
            px = int(W / 2 + x * sc); py = int(60 + (z + 33) * sc)
            img[py: py + int(sc / SCALE) + 1, px: px + int(0.25 * sc) + 1] = c[:3]
    # фюзеляж (просто для ориентира)
    fx0 = int(W / 2 - 3 * sc); fx1 = int(W / 2 + 3 * sc)
    fy0 = int(60 + (-33 + 33) * sc); fy1 = int(60 + (18 + 33) * sc)
    body = np.array(pal_global['base'][:3]) * 1.05
    img[fy0:fy1, fx0:fx1] = np.clip(body, 0, 255)
    # полоса на фюзеляже
    ra = int(60 + (-25.3 + 33) * sc); rb = int(60 + (-24.0 + 33) * sc)
    img[ra:rb, fx0:fx1] = pal_global['band'][:3]
    return img


pal_global = None
if __name__ == '__main__':
    preview = '--preview' in sys.argv
    for name in NAMES:
        src = os.path.join(TEX_DIRS[0], name + '.png')
        im = Image.open(src).convert('RGBA')
        a = np.array(im)
        base = tuple(int(v) for v in a[5, 5])
        if name == 'geran_3':   # black airframe
            for old, new in (((51,52,52),(46,48,50)), ((54,55,55),(49,51,53)), ((87,88,88),(70,72,76))):
                m = np.all(a[:, :, :3] == old, axis=2)
                a[m, :3] = new
            base = (46, 48, 50, 255)
            a[440*SCALE:470*SCALE, 0:40*SCALE] = (168, 173, 182, 255)   # silver engine housing
        pal = palette(base)
        pal_global = pal
        paint_wing(a, pal)
        paint_body(a, pal)
        out = Image.fromarray(a, 'RGBA')
        for d in TEX_DIRS:
            out.save(os.path.join(d, name + '.png'), optimize=True)
        print('written', name, classify(base))
        if preview:
            os.makedirs(os.path.join(ROOT, 'tools/preview'), exist_ok=True)
            Image.fromarray(sim_top(a)).save(os.path.join(ROOT, 'tools/preview', name + '_top.png'))
