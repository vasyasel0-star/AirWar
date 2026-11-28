#!/usr/bin/env python3
"""
Текстура vampire.png (DJI Mavic 3 со сбросом) - 2048x256 px, объявлено в модели как 128x16 ед. (16 px/ед.).

* верхняя половина (0..127 px по Y) - атлас fpv_scout.png (тот же планер, то же качество);
* нижняя половина - плоские блоки материалов для гранат/стоек/рамки (MAT_* ДОЛЖНЫ совпадать с VampireModel.java);
* оранжевые концы пропеллеров - перекрашиваются регионы двух внешних кубов каждой лопасти.

Запуск из корня репозитория:  python3 tools/gen_vampire_texture.py
"""
import math, os
import numpy as np
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TEX_DIRS = [os.path.join(ROOT, v, 'src/main/resources/assets/airwar/textures/entity/drone')
            for v in ('forge-1.20.1', 'neoforge-1.21.1')]
PX = 16  # px на единицу

ORANGE = (255, 112, 12)
ORANGE_DARK = (214, 86, 6)

# (u, v, ширина_ед, высота_ед, цвет, цвет_полосы)
MAT = {
    'olive':  (0, 8, 12, 4, (84, 96, 50)),
    'steel':  (14, 8, 10, 4, (150, 155, 162)),
    'yellow': (26, 8, 8, 4, (222, 170, 38)),
    'dark':   (36, 8, 14, 4, (46, 48, 53)),
}
DARKEN = 0.46   # чернение корпуса (серый -> почти чёрный графит)

# внешние кубы лопастей (3-й и 4-й из 4): (u, v, w, d) -> регион = 2(d+w) x (d+h), h=0.1
TIP_CUBES = []
for third, fourth in [((119, 5), (122, 5)), ((3, 7), (6, 7)), ((22, 7), (25, 7)), ((34, 7), (37, 7)),
                      ((53, 7), (56, 7)), ((65, 7), (68, 7)), ((84, 7), (87, 7)), ((96, 7), (99, 7))]:
    TIP_CUBES.append((third[0], third[1], 0.75, 0.56))
    TIP_CUBES.append((fourth[0], fourth[1], 0.45, 0.40))


def fill(a, u, v, w_u, h_u, col):
    a[int(v * PX): int(math.ceil((v + h_u) * PX)), int(u * PX): int(math.ceil((u + w_u) * PX))] = col


if __name__ == '__main__':
    scout = np.array(Image.open(os.path.join(TEX_DIRS[0], 'fpv_scout.png')).convert('RGB'))
    a = np.zeros((256, 2048, 3), np.uint8)
    a[:] = scout[127, 2047]
    a[:128] = scout
    top = a[:128].astype(np.float32)
    lit = top.sum(axis=2) > 0                                  # не трогаем чистый чёрный (пустые места/лопасти)
    top[lit] = top[lit] * DARKEN
    a[:128] = np.clip(top, 0, 255).astype(np.uint8)
    # блоки материалов с лёгкой вертикальной тенью, чтобы цилиндр читался объёмным
    for name, (u, v, w, h, col) in MAT.items():
        for yy in range(int(v * PX), int((v + h) * PX)):
            t = (yy - v * PX) / (h * PX)
            k = 1.06 - 0.16 * t
            a[yy, int(u * PX): int((u + w) * PX)] = np.clip(np.array(col) * k, 0, 255)
    # оранжевые концы пропеллеров
    for (u, v, w, d) in TIP_CUBES:
        reg_w = 2 * (d + w); reg_h = d + 0.1
        fill(a, u, v, reg_w, reg_h, ORANGE)
    out = Image.fromarray(a, 'RGB')
    for dd in TEX_DIRS:
        out.save(os.path.join(dd, 'vampire.png'), optimize=True)
    print('written vampire.png', out.size)
