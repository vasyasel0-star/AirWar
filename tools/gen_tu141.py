#!/usr/bin/env python3
"""ТУ-141: меш (AMS3), атлас и иконка из GLB. Запуск из корня репозитория:
   python3 tools/gen_tu141.py path/to/tupolev_tu-141.glb
Геометрия не упрощается. Длина 128 px (8 блоков), размах пропорционально."""
import io, json, os, struct, sys
import numpy as np
from PIL import Image
from render_icons import render

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
d = open(sys.argv[1], 'rb').read()
jl = struct.unpack('<I', d[12:16])[0]
j = json.loads(d[20:20 + jl]); B = d[28 + jl:]

def acc(i):
    a = j['accessors'][i]; v = j['bufferViews'][a['bufferView']]
    t = {5126: '<f4', 5125: '<u4', 5123: '<u2', 5121: 'u1'}[a['componentType']]
    n = {'SCALAR': 1, 'VEC2': 2, 'VEC3': 3, 'VEC4': 4}[a['type']]
    off = v.get('byteOffset', 0) + a.get('byteOffset', 0); st = v.get('byteStride', np.dtype(t).itemsize * n)
    return np.stack([np.frombuffer(B, t, n, off + k * st) for k in range(a['count'])])

def img(tex):
    v = j['bufferViews'][j['images'][j['textures'][tex]['source']]['bufferView']]; o = v.get('byteOffset', 0)
    return Image.open(io.BytesIO(B[o:o + v['byteLength']])).convert('RGB')

def local(n):
    if 'matrix' in n: return np.array(n['matrix']).reshape(4, 4).T
    x, y, z, w = n.get('rotation', [0, 0, 0, 1]); T = np.eye(4)
    R = np.array([[1-2*(y*y+z*z), 2*(x*y-z*w), 2*(x*z+y*w)], [2*(x*y+z*w), 1-2*(x*x+z*z), 2*(y*z-x*w)],
                  [2*(x*z-y*w), 2*(y*z+x*w), 1-2*(x*x+y*y)]])
    T[:3, :3] = R @ np.diag(n.get('scale', [1, 1, 1])); T[:3, 3] = n.get('translation', [0, 0, 0]); return T

# атлас: 512x512 основная текстура (с запечённым AO) + полоса 64 px под стекло
W, H = 512, 576
mat = j['materials']
base = np.array(img(mat[0]['pbrMetallicRoughness']['baseColorTexture']['index']).resize((512, 512), Image.LANCZOS), float)
ao = np.array(img(mat[0]['occlusionTexture']['index']).resize((512, 512), Image.LANCZOS), float)[..., :1] / 255
atlas = Image.new('RGB', (W, H), (150, 155, 160))
atlas.paste(Image.fromarray((base * (0.45 + 0.55 * ao)).clip(0, 255).astype('uint8')), (0, 0))
atlas.paste(img(mat[1]['pbrMetallicRoughness']['baseColorTexture']['index']).resize((64, 64), Image.LANCZOS), (0, 512))
atlas = atlas.quantize(128, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE)

P, N, U, I = [], [], [], []
def walk(i, M):
    n = j['nodes'][i]; M = M @ local(n)
    for p in (j['meshes'][n['mesh']]['primitives'] if 'mesh' in n else []):
        a = p['attributes']; off = sum(map(len, P))
        P.append(acc(a['POSITION']) @ M[:3, :3].T + M[:3, 3])
        nr = acc(a['NORMAL']) @ np.linalg.inv(M[:3, :3]); N.append(nr / np.linalg.norm(nr, axis=1, keepdims=True))
        u = acc(a['TEXCOORD_0']).astype(float).clip(0.002, 0.998)
        if p['material'] == 0: u = u * [1, 512 / H]
        else: u = u * [64 / W, 64 / H] + [0, 512 / H]
        U.append(u); I.append(acc(p['indices']).reshape(-1, 3).astype(int) + off)
    for c in n.get('children', []): walk(c, M)
for r in j['scenes'][0]['nodes']: walk(r, np.eye(4))
P, N, U, I = map(np.vstack, (P, N, U, I))

# нос модели смотрит в +z: поворот на 180 градусов вокруг x даёт нос в -z и +y вниз
P = P * [1, -1, -1]; N = N * [1, -1, -1]
s = 128 / np.ptp(P[:, 2])
P = P * s
P[:, 0] -= (P[:, 0].max() + P[:, 0].min()) / 2
P[:, 2] -= (P[:, 2].max() + P[:, 2].min()) / 2
P[:, 1] += 1.0 - P[:, 1].max()

# склейка одинаковых вершин
key = np.hstack([P.astype('<f4'), np.round(N * 127), U.astype('<f4')])
_, first, inv = np.unique(key, axis=0, return_index=True, return_inverse=True)
P, N, U = P[first], N[first], U[first]; I = inv.reshape(-1)[I]
assert len(P) < 65536
mesh = struct.pack('<4sIIIff', b'AMS3', len(P), len(I), len(I), 0.0, 0.0)
mesh += P.astype('<f4').tobytes() + np.round(N * 127).astype('i1').tobytes() + U.astype('<f4').tobytes() + I.astype('<u2').tobytes()

icon = render('tu_141', data=(P, N, U, I), T=np.array(atlas.convert('RGBA')))[0]
for v in ('forge-1.20.1', 'neoforge-1.21.1'):
    A = os.path.join(ROOT, v, 'src/main/resources/assets/airwar')
    open(A + '/meshes/tu_141.mesh', 'wb').write(mesh)
    atlas.save(A + '/textures/entity/drone/tu_141.png', optimize=True)
    icon.save(A + '/textures/item/tu_141.png', optimize=True)
t = os.path.getsize(A + '/textures/entity/drone/tu_141.png')
print('verts', len(P), 'tris', len(I), 'mesh', len(mesh), 'tex', t, 'total', len(mesh) + t)
print('size px', np.ptp(P, axis=0), P.min(0), P.max(0))
