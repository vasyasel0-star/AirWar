#!/usr/bin/env python3
"""Тяжёлая пусковая: длинная ферма из чёрного металла (OBJ). Запуск из корня репозитория."""
import json, os
import numpy as np
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ANG = np.radians(14.0)          # тот же угол, что у дрона на этой установке
Y0 = 1.25                       # верх направляющих над центром блока
F = []                          # (вершины грани, нормаль, материал)

def rail(x, s, d=0.0):
    """точка на ферме: x поперёк, s вдоль (+ к носу), d ниже верха направляющих"""
    return np.array([0.5 + x, Y0 + s * np.sin(ANG) - d * np.cos(ANG), 0.5 - s * np.cos(ANG) - d * np.sin(ANG)])

def pt(x, y, z): return np.array([0.5 + x, y, 0.5 + z])

def tube(a, b, r, mat=0, n=8):
    a, b = np.array(a, float), np.array(b, float); d = (b - a) / np.linalg.norm(b - a)
    u = np.cross(d, [0, 1, 0] if abs(d[1]) < 0.9 else [1, 0, 0]); u /= np.linalg.norm(u); v = np.cross(d, u)
    ring = [u * np.cos(t) + v * np.sin(t) for t in (np.arange(n) + 0.5) * 2 * np.pi / n]
    for i in range(n):
        p, q = ring[i], ring[(i + 1) % n]; m = (p + q) / np.linalg.norm(p + q)
        F.append(([a + p * r, a + q * r, b + q * r, b + p * r], m, mat))
    for c, nrm, order in ((a, -d, ring[::-1]), (b, d, ring)):
        for i in range(1, n - 1, 2):
            F.append(([c + order[0] * r, c + order[i] * r, c + order[i + 1] * r, c + order[(i + 2) % n] * r], nrm, mat))

# ферма: две боковые балки с раскосами
S0, S1, W, D = -3.8, 4.2, 0.30, 0.30
for x in (-W, W):
    tube(rail(x, S0, 0.04), rail(x, S1, 0.04), 0.045, 1)          # рельс
    tube(rail(x, S0, D), rail(x, S1, D), 0.04)                    # нижний пояс
    s = np.linspace(S0, S1, 17)
    for i in range(16):
        tube(rail(x, s[i], 0.04), rail(x, s[i], D), 0.022)
        a, b = (0.04, D) if i % 2 == 0 else (D, 0.04)
        tube(rail(x, s[i], a), rail(x, s[i + 1], b), 0.022)
    tube(rail(x, S1, 0.04), rail(x, S1, D), 0.03)
for i, s in enumerate(np.linspace(S0, S1, 9)):
    tube(rail(-W, s, D), rail(W, s, D), 0.028)
    if i < 8: tube(rail(-W, s, D), rail(W, s + 1.0, D), 0.016)
# каретка под дроном и концевые упоры
for s in (-0.5, 0.5):
    tube(rail(-0.38, s, 0.0), rail(0.38, s, 0.0), 0.04, 2)
for x in (-0.36, 0.36):
    tube(rail(x, -0.6, 0.05), rail(x, 0.6, 0.05), 0.05, 2)
    tube(rail(x * 0.8, S1 - 0.1, 0.0), rail(x * 0.8, S1 + 0.12, 0.0), 0.07, 2)
# передние опоры с тарелками и растяжка
for x in (-1, 1):
    foot = pt(x * 0.72, 0.06, -2.9)
    tube(rail(x * W, 2.6, D), foot, 0.05)
    tube(rail(x * W, 1.6, D), foot + [0, 0.25, 0], 0.028)
    tube(foot * [1, 0, 1], foot * [1, 0, 1] + [0, 0.07, 0], 0.17, 2, 12)
tube(pt(-0.55, 0.45, -2.6), pt(0.55, 0.45, -2.6), 0.028)
# опорная рама сзади, выносные опоры, гидроцилиндр
for x in (-0.48, 0.48):
    tube(pt(x, 0.14, -0.9), pt(x, 0.14, 3.0), 0.07)
    for z in (-0.7, 1.0, 2.7):
        s = -z / np.cos(ANG)
        top = rail(np.sign(x) * W, s, D)
        tube(pt(x, 0.14, z), top, 0.04)
        out = pt(np.sign(x) * 0.95, 0.05, z)
        tube(pt(x, 0.14, z), out + [0, 0.09, 0], 0.035)
        tube(out * [1, 0, 1], out * [1, 0, 1] + [0, 0.14, 0], 0.11, 2, 12)
for z in (-0.9, 0.2, 1.6, 3.0):
    tube(pt(-0.48, 0.14, z), pt(0.48, 0.14, z), 0.05)
hb, ht = pt(0, 0.18, 0.5), rail(0, 0.9, D); mid = hb + (ht - hb) * 0.6
tube(hb, mid, 0.09, 2, 10); tube(mid, ht, 0.05, 1, 10)
# блок управления сбоку
tube(pt(0.62, 0.34, 1.5), pt(0.62, 0.34, 2.1), 0.2, 2, 4)

# текстура: три полосы чёрного металла (рама, блестящий рельс, узлы)
rng = np.random.default_rng(141); tex = np.zeros((64, 64, 3))
for k, base in enumerate(((30, 32, 36), (66, 70, 78), (18, 19, 22))):
    x0 = k * 21; wdt = 22 if k == 2 else 21
    shine = 1 + 0.35 * np.exp(-((np.arange(wdt) - wdt * 0.35) / 3.5) ** 2)
    tex[:, x0:x0 + wdt] = np.array(base) * shine[None, :, None] + rng.normal(0, 2.0, (64, wdt, 1)) + rng.normal(0, 2.5, (64, 1, 1))
img = Image.fromarray(tex.clip(0, 255).astype('uint8'))

obj = ['mtllib heavy_launcher.mtl', 'usemtl metal']; nv = 0
for verts, nrm, mat in F:
    u0 = mat * 21 / 64 + 0.02; u1 = u0 + 0.28
    for p, uv in zip(verts, ((u0, 0.02), (u1, 0.02), (u1, 0.98), (u0, 0.98))):
        obj.append('v %.4f %.4f %.4f' % tuple(p)); obj.append('vt %.4f %.4f' % uv)
    obj.append('vn %.3f %.3f %.3f' % tuple(nrm)); nv += 1
    order = verts
    out = np.dot(np.cross(order[1] - order[0], order[2] - order[0]), nrm) > 0
    ids = [nv * 4 - 3 + i for i in range(4)]
    if not out: ids = ids[::-1]
    obj.append('f ' + ' '.join(f'{i}/{i}/{nv}' for i in ids))

tx = 'airwar:block/launcher_black'
for v, loader in (('forge-1.20.1', 'forge:obj'), ('neoforge-1.21.1', 'neoforge:obj')):
    A = os.path.join(ROOT, v, 'src/main/resources/assets/airwar')
    open(A + '/models/block/heavy_launcher.obj', 'w').write('\n'.join(obj) + '\n')
    open(A + '/models/block/heavy_launcher.mtl', 'w').write(f'newmtl metal\nmap_Kd {tx}\n')
    img.save(A + '/textures/block/launcher_black.png', optimize=True)
    json.dump({'loader': loader, 'model': 'airwar:models/block/heavy_launcher.obj', 'flip_v': True,
               'automatic_culling': False, 'ambientocclusion': False, 'textures': {'particle': tx}},
              open(A + '/models/block/heavy_launcher.json', 'w'))
    it = json.load(open(A + '/models/item/heavy_launcher.json'))
    it['display']['gui'] = {'rotation': [30, 225, 0], 'translation': [0, -2, 0], 'scale': [0.11, 0.11, 0.11]}
    for k in ('ground', 'fixed', 'thirdperson_righthand', 'firstperson_righthand'):
        it['display'][k]['scale'] = [0.09, 0.09, 0.09]
    json.dump(it, open(A + '/models/item/heavy_launcher.json', 'w'))
print('faces', len(F), 'obj bytes', os.path.getsize(A + '/models/block/heavy_launcher.obj'))
