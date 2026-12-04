#!/usr/bin/env python3
"""Shahed-107 mesh baker: FBX (binary, v7400) -> airwar/models/shahed_107.mesh
Usage: python3 build_mesh.py base.fbx out.mesh [length_px]
Needs only numpy. Minecraft model space: +x = left, +y = down, nose = -z, 16 px = 1 block."""
import struct, sys
import numpy as np
from fbxparse import parse  # tools/fbxparse.py (binary FBX reader)

def load(path):
    top, ver = parse(path)
    obj = [c for c in top.children if c.name == 'Objects'][0]
    geo = obj.find('Geometry')[0]
    V = geo.find('Vertices')[0].props[0].reshape(-1, 3).astype(np.float64)
    PI = geo.find('PolygonVertexIndex')[0].props[0].astype(int)
    nl = geo.find('LayerElementNormal')[0]
    N = [c for c in nl.children if c.name == 'Normals'][0].props[0].reshape(-1, 3)
    NI = [c for c in nl.children if c.name == 'NormalsIndex'][0].props[0].astype(int)
    ul = geo.find('LayerElementUV')[0]
    UV = [c for c in ul.children if c.name == 'UV'][0].props[0].reshape(-1, 2)
    UVI = [c for c in ul.children if c.name == 'UVIndex'][0].props[0].astype(int)
    idx = PI.copy(); neg = idx < 0; idx[neg] = -idx[neg] - 1
    return V, idx.reshape(-1, 3), N[NI].reshape(-1, 3, 3), UV[UVI].reshape(-1, 3, 2)

def main(src, dst, length_px=32.0):
    V, tri, Nn, UV = load(src)
    # FBX node: rotX -90, scale 100  ->  (x, z, -y) * 100   [x=left, y=up, z=forward(nose)]
    W = np.stack([V[:, 0], V[:, 2], -V[:, 1]], 1) * 100.0
    Wn = np.stack([Nn[..., 0], Nn[..., 2], -Nn[..., 1]], -1)
    Y_AXIS, PROP_Z = 20.0, -88.0
    s = length_px / (W[:, 2].max() - W[:, 2].min())
    # to Minecraft model space: (x, -(y - axis), -z); nose (+z) -> -z
    def to_m(P): return np.stack([P[..., 0], -(P[..., 1] - Y_AXIS), -P[..., 2]], -1) * s + np.array([0.0, 0.0, 0.0])
    M = to_m(W[tri])                                  # (T,3,3)
    Mn = np.stack([Wn[..., 0], -Wn[..., 1], -Wn[..., 2]], -1)
    L = np.linalg.norm(Mn, axis=-1, keepdims=True); Mn = Mn / np.maximum(L, 1e-9)
    cz = W[tri][:, :, 2].mean(1)
    is_prop = cz < PROP_Z
    order = np.concatenate([np.where(~is_prop)[0], np.where(is_prop)[0]])
    prop_start = int((~is_prop).sum())
    M, Mn, UV2 = M[order], Mn[order], UV[order]
    pf = np.concatenate([np.zeros(prop_start, bool), np.ones(len(order) - prop_start, bool)])
    # dedupe corners (prop and body never share a vertex so they can be transformed independently)
    P = M.reshape(-1, 3); Nr = Mn.reshape(-1, 3); U = UV2.reshape(-1, 2)
    flag = np.repeat(pf, 3)
    key = np.concatenate([np.round(P, 4), np.round(Nr * 100).astype(float), np.round(U, 5), flag[:, None].astype(float)], 1)
    _, first, inv = np.unique(key, axis=0, return_index=True, return_inverse=True)
    inv = inv.ravel()
    # keep triangle order: re-index so body vertices come first
    vp, vn, vu = P[first], Nr[first], U[first].copy()
    vu[:, 1] = 1.0 - vu[:, 1]            # FBX v points up, Minecraft v points down
    vidx = inv.reshape(-1, 3)
    nV, nT = len(vp), len(vidx)
    assert nV < 65536
    pivot_y = 0.0                       # fuselage axis; the model body part is offset to y=-4 px in Java
    pivot_z = -PROP_Z * s               # prop plane z in model px (tail, +z)  (informational)
    out = bytearray()
    out += struct.pack('<iiiiff', 0x48534D41, nV, nT, prop_start, pivot_y, pivot_z)
    out += vp.astype('<f4').tobytes()
    out += np.clip(np.round(vn * 127), -127, 127).astype(np.int8).tobytes()
    out += vu.astype('<f4').tobytes()
    out += vidx.astype('<u2').tobytes()
    open(dst, 'wb').write(out)
    print('verts', nV, 'tris', nT, 'prop tris', nT - prop_start, 'scale', round(s, 5), 'bytes', len(out))
    print('model-space bounds px', M.reshape(-1, 3).min(0).round(2), M.reshape(-1, 3).max(0).round(2))

if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2], float(sys.argv[3]) if len(sys.argv) > 3 else 32.0)
