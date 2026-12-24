#!/usr/bin/env python3
"""Иконка Лютого в стиле остальных: тот же ракурс, что render_icons.py, но пропорции "для 64 px" -
хорда крыла и хвоста шире, фюзеляж и балки толще, иначе модель распадается на тонкие нитки.
Модель в игре не меняется. Запуск: python3 tools/gen_liutyi_icon.py"""
import os
import numpy as np
from PIL import Image
from render_icons import render, load, ROOT, VERS, SRC

P, N, U, I = load('liutyi')
Q = P.copy().astype(float)
x, z = Q[:, 0], Q[:, 2]
ax = np.abs(x)

# связные детали меша: крыло и хвост растягиваем по хорде вокруг своего центра
parent = np.arange(len(P))
def find(a):
    while parent[a] != a:
        parent[a] = parent[parent[a]]; a = parent[a]
    return a
_, key = np.unique(np.round(P, 3), axis=0, return_inverse=True)
first = {}
for i, k in enumerate(key.reshape(-1)):
    if k in first: parent[find(i)] = find(first[k])
    else: first[k] = i
for t in I:
    parent[find(t[0])] = find(t[1]); parent[find(t[1])] = find(t[2])
comp = np.array([find(i) for i in range(len(P))])
for c in np.unique(comp):
    m = comp == c
    lo, hi = P[m].min(0), P[m].max(0)
    size = hi - lo; mid = (lo + hi) / 2
    if size[0] > 25:                                   # крыло / стабилизатор
        Q[m, 2] = mid[2] + (P[m, 2] - mid[2]) * 1.7
        Q[m, 1] = mid[1] + (P[m, 1] - mid[1]) * 1.6
    elif size[2] > 25 and abs(mid[0]) > 6:             # хвостовые балки
        for ax_ in (0, 1): Q[m, ax_] = mid[ax_] + (P[m, ax_] - mid[ax_]) * 2.3
    elif size[2] > 25:                                 # фюзеляж
        for ax_ in (0, 1): Q[m, ax_] = mid[ax_] + (P[m, ax_] - mid[ax_]) * 1.45

im = render('liutyi', data=(Q, N, U, I), T=np.array(Image.open(f'{SRC}/textures/entity/drone/liutyi.png').convert('RGBA')), lo=150)[0]
for v in VERS:
    im.save(os.path.join(ROOT, v, 'src/main/resources/assets/airwar/textures/item/liutyi.png'), optimize=True)
