#!/usr/bin/env python3
"""Иконки из настоящих моделей игры в общем ракурсе render_icons.py.
Меш-дроны берутся из meshes/*.mesh, кубические - из выгрузки Java-моделей (каталог в argv[1])."""
import os, sys, math, struct
import numpy as np
from PIL import Image
from render_icons import render, ROOT, VERS, SRC

def mesh(name):
    d = open(f'{SRC}/meshes/{name}.mesh', 'rb').read()
    magic, nv, nt = struct.unpack('<4sII', d[:12])
    o = 16 + (48 if magic == b'AMS2' else 8)
    P = np.frombuffer(d, '<f4', nv*3, o).reshape(-1, 3); o += nv*12
    N = np.frombuffer(d, 'i1', nv*3, o).reshape(-1, 3) / 127.0; o += nv*3
    U = np.frombuffer(d, '<f4', nv*2, o).reshape(-1, 2); o += nv*8
    return P, N, U, np.frombuffer(d, '<u2', nt*3, o).reshape(-1, 3)

def cubes(path):
    P, N, U, I = [], [], [], []; stack = []
    for line in open(path):
        k, *a = line.split(); a = [float(x) for x in a]
        if k == 'T': tw, th = a
        elif k == 'P':
            depth, x, y, z, xr, yr, zr = a; del stack[int(depth):]
            c, s = math.cos, math.sin
            Rx = np.array([[1,0,0],[0,c(xr),-s(xr)],[0,s(xr),c(xr)]])
            Ry = np.array([[c(yr),0,s(yr)],[0,1,0],[-s(yr),0,c(yr)]])
            Rz = np.array([[c(zr),-s(zr),0],[s(zr),c(zr),0],[0,0,1]])
            R, t = stack[-1] if stack else (np.eye(3), np.zeros(3))
            stack.append((R @ Rz @ Ry @ Rx, t + R @ np.array([x, y, z])))
        else:
            x, y, z, w, h, d, u, v, g = a; R, t = stack[-1]
            lo = np.array([x-g, y-g, z-g]); hi = np.array([x+w+g, y+h+g, z+d+g])
            # грань: ось, сторона, прямоугольник развёртки (u, v, ширина, высота)
            for axis, side, rect in ((0,0,(u,v+d,d,h)), (0,1,(u+d+w,v+d,d,h)), (2,0,(u+d,v+d,w,h)),
                                     (2,1,(u+2*d+w,v+d,w,h)), (1,0,(u+d,v,w,d)), (1,1,(u+d+w,v,w,d))):
                i, j = [n for n in (0,1,2) if n != axis]; n = np.zeros(3); n[axis] = 1 if side else -1
                base = len(P)
                for p, q in ((0,0), (1,0), (1,1), (0,1)):
                    pt = np.empty(3); pt[axis] = (hi if side else lo)[axis]
                    pt[i] = (hi if p else lo)[i]; pt[j] = (hi if q else lo)[j]
                    P.append(R @ pt + t); N.append(R @ n)
                    U.append(((rect[0] + .05 + p*max(rect[2]-.1, 0))/tw, (rect[1] + .05 + q*max(rect[3]-.1, 0))/th))
                I += [(base, base+1, base+2), (base, base+2, base+3)]
    return np.array(P), np.array(N), np.array(U), np.array(I)

# имя иконки: (меш или None, минимальная яркость, размер в кадре)
MESH = {'fpv_scout': ('fpv_scout', 105, .72), 'fpv_7': ('fpv_7', 95, 1), 'fpv_10': ('fpv_10', 75, 1),
        'vampire': ('vampire', 80, 1), 'shahed_101': ('shahed_107', 0, .9), 'shahed_107': ('shahed_107', 0, 1),
        'shahed_136': ('shahed_136', 180, 1), 'shahed_131': ('shahed_136', 180, .7)}
CUBE = ['baba_yaga', 'cargo_drone', 'strizh', 'garpiya_a1', 'queen_hornet', 'palianytsia', 'leleka_100',
        'lancet_1', 'lancet_3', 'furia', 'uj_22', 'ram_ii', 'geran_2']

if __name__ == '__main__':
    jobs = [(n, mesh(m), 'shahed_136' if m == 'shahed_136' else n, lo, f) for n, (m, lo, f) in MESH.items()]
    jobs += [(n, cubes(f'{sys.argv[1]}/{n}.txt'), n, 95, 1) for n in CUBE]
    jobs = [(n, d, t, lo, .68 if n == 'strizh' else f) for n, d, t, lo, f in jobs]
    for n, data, tex, lo, f in jobs:
        T = np.array(Image.open(f'{SRC}/textures/entity/drone/{tex}.png').convert('RGBA'))
        if n in ('shahed_101', 'shahed_107'):  # чёрный окрас
            gray = T[..., :3].mean(axis=2, keepdims=True)
            T[..., :3] = np.clip(18 + gray * .28, 0, 255).astype(np.uint8)
        im = render(n, data=data, T=T, lo=lo, fill=f)[0]
        for v in VERS: im.save(os.path.join(ROOT, v, 'src/main/resources/assets/airwar/textures/item', n + '.png'), optimize=True)
    print(len(jobs))
