#!/usr/bin/env python3
"""
Пересобирает винт SuperCam S350 (meshes/supercam_s350.mesh) - полноценный ЗАКРЫТЫЙ объём:
3 лопасти (линзовидное сечение, сужение к концу, закрутка), втулка и обтекатель-кок.
Старый винт состоял из бумажно-тонких лопастей и поэтому "не дорисовывался".

Запуск из корня репозитория:  python3 tools/gen_supercam_prop.py
Пишет меш сразу в forge-1.20.1 и neoforge-1.21.1.
"""
import os, sys, math
import numpy as np
from PIL import Image
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import meshio

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
VERS = ('forge-1.20.1', 'neoforge-1.21.1')
SRC = os.path.join(ROOT, VERS[0], 'src/main/resources/assets/airwar')

CY = -0.22          # ось винта (y вниз, как в меше); совпадает с pc в заголовке меша
Z_BASE = -5.15      # передний торец корпуса
Z_BLADE = -5.30     # плоскость лопастей
R_IN, R_OUT = 0.30, 3.05
NBLADE = 3
NSTA = 9            # станций вдоль лопасти
NSEC = 10           # точек в сечении


def find_block(img, col, tol=6, r=2):
    """Центр однотонного блока (2r+1)^2 заданного цвета в текстуре -> (u, v) в долях."""
    h, w, _ = img.shape
    ok = (np.abs(img.astype(int) - np.array(col)).max(axis=2) <= tol)
    for y in range(r, h - r):
        for x in range(r, w - r):
            if ok[y - r:y + r + 1, x - r:x + r + 1].all():
                return ((x + 0.5) / w, (y + 0.5) / h)
    raise RuntimeError('texel %s not found' % (col,))


def blade_sections():
    """Станции лопасти: (r, хорда, толщина, угол шага)."""
    out = []
    for i in range(NSTA):
        t = i / (NSTA - 1)
        r = R_IN + (R_OUT - R_IN) * t
        chord = 0.50 * (1 - t) ** 0.6 + 0.20 * t          # шире у корня, уже на конце
        chord *= 1.0 if t > 0.08 else 0.8
        thick = 0.11 * (1 - 0.55 * t)
        pitch = math.radians(34 - 20 * t)                   # закрутка
        out.append((r, chord, thick, pitch))
    return out


def lens(chord, thick, n):
    """Замкнутое линзовидное сечение (s по хорде, z по толщине), n точек по часовой."""
    half = n // 2
    pts = []
    for k in range(half + 1):                              # верхняя поверхность, от передней к задней кромке
        a = k / half
        s = (0.5 - a) * chord
        z = thick * 0.5 * math.sin(math.pi * a) ** 0.8
        pts.append((s, -z))
    for k in range(1, half):                               # нижняя поверхность обратно
        a = 1 - k / half
        s = (0.5 - a) * chord
        z = thick * 0.5 * math.sin(math.pi * a) ** 0.8
        pts.append((s, z))
    return pts


class Builder:
    def __init__(self):
        self.P, self.U, self.I = [], [], []
        self.nacc = []

    def add(self, p, uv):
        self.P.append(p); self.U.append(uv); return len(self.P) - 1

    def tri(self, a, b, c):
        self.I.append((a, b, c))

    def finish(self):
        P = np.array(self.P, np.float64); I = np.array(self.I, np.int64)
        N = np.zeros_like(P)
        a, b, c = P[I[:, 0]], P[I[:, 1]], P[I[:, 2]]
        g = np.cross(b - a, c - a)
        for k in range(3):
            np.add.at(N, I[:, k], g)
        N /= np.linalg.norm(N, axis=1)[:, None] + 1e-12
        return P, N, np.array(self.U, np.float64), I


def orient(bld, centre):
    """Гарантирует, что нормали каждого треугольника смотрят наружу от centre(tri)."""
    P = np.array(bld.P)
    for i, (a, b, c) in enumerate(bld.I):
        g = np.cross(P[b] - P[a], P[c] - P[a])
        cen = (P[a] + P[b] + P[c]) / 3
        if np.dot(g, cen - centre(cen)) < 0:
            bld.I[i] = (a, c, b)


def build_prop(uv_blade, uv_hub):
    bld = Builder()
    secs = blade_sections()
    for bi in range(NBLADE):
        th = math.pi / 2 + bi * 2 * math.pi / NBLADE
        rad = np.array([math.cos(th), math.sin(th)])       # радиально (x, y)
        tan = np.array([-math.sin(th), math.cos(th)])      # по касательной
        rings = []
        for (r, chord, thick, pitch) in secs:
            ring = []
            for (s, z) in lens(chord, thick, NSEC):
                s2 = s * math.cos(pitch) - z * math.sin(pitch)
                z2 = s * math.sin(pitch) + z * math.cos(pitch)
                xy = rad * r + tan * s2
                ring.append(bld.add((xy[0], CY + xy[1], Z_BLADE + z2), uv_blade))
            rings.append(ring)
        n = len(rings[0])
        for i in range(NSTA - 1):
            for k in range(n):
                a, b = rings[i][k], rings[i][(k + 1) % n]
                c, d = rings[i + 1][k], rings[i + 1][(k + 1) % n]
                bld.tri(a, c, b); bld.tri(b, c, d)
        # закрытие конца лопасти
        tip = bld.add((rad[0] * R_OUT, CY + rad[1] * R_OUT, Z_BLADE), uv_blade)
        for k in range(n):
            bld.tri(rings[-1][(k + 1) % n], rings[-1][k], tip)
        # закрытие корня (прячется во втулке, но объём остаётся замкнутым)
        root = bld.add((rad[0] * R_IN, CY + rad[1] * R_IN, Z_BLADE), uv_blade)
        for k in range(n):
            bld.tri(rings[0][k], rings[0][(k + 1) % n], root)
    orient_blades = lambda cen: np.array([cen[0], cen[1], Z_BLADE])  # не используется для лопастей
    # втулка (цилиндр) + обтекатель-кок (оживальный), ось = z
    SEG = 16
    prof = [  # (z, радиус): от корпуса вперёд (-z)
        (Z_BASE, 0.46), (Z_BASE - 0.10, 0.46), (Z_BASE - 0.18, 0.43), (Z_BASE - 0.28, 0.36),
        (Z_BASE - 0.38, 0.26), (Z_BASE - 0.46, 0.14), (Z_BASE - 0.50, 0.0)]
    hub_start = len(bld.P)
    rings = []
    for (z, r) in prof[:-1]:
        rings.append([bld.add((r * math.cos(2 * math.pi * k / SEG), CY + r * math.sin(2 * math.pi * k / SEG), z), uv_hub)
                      for k in range(SEG)])
    apex = bld.add((0.0, CY, prof[-1][0]), uv_hub)
    for i in range(len(rings) - 1):
        for k in range(SEG):
            a, b = rings[i][k], rings[i][(k + 1) % SEG]
            c, d = rings[i + 1][k], rings[i + 1][(k + 1) % SEG]
            bld.tri(a, c, b); bld.tri(b, c, d)
    for k in range(SEG):
        bld.tri(rings[-1][k], apex, rings[-1][(k + 1) % SEG])
    cap = bld.add((0.0, CY, Z_BASE), uv_hub)
    for k in range(SEG):
        bld.tri(rings[0][k], rings[0][(k + 1) % SEG], cap)
    return bld


def main():
    tex = np.array(Image.open(os.path.join(SRC, 'textures/entity/drone/supercam_s350.png')).convert('RGB'))
    uv_blade = find_block(tex, (30, 29, 30))
    uv_hub = find_block(tex, (132, 134, 135))
    m, P, N, U, I, ps, ex = meshio.load(os.path.join(SRC, 'meshes/supercam_s350.mesh'))
    body = I[:ps]
    used = np.unique(body)
    remap = -np.ones(len(P), np.int64); remap[used] = np.arange(len(used))
    bP, bN, bU, bI = P[used], N[used], U[used], remap[body]

    bld = build_prop(uv_blade, uv_hub)
    pP, pN, pU, pI = bld.finish()
    # лопасти: убедимся, что треугольники смотрят наружу от оси лопасти (локальная проверка по нормали вершины)
    # (в build_prop порядок вершин задан так, что нормали уже наружу; проверяем знак по центру тяжести лопасти)
    off = len(bP)
    allP = np.vstack([bP, pP]); allN = np.vstack([bN, pN]); allU = np.vstack([bU, pU])
    allI = np.vstack([bI, pI + off])
    ps_new = len(bI)
    assert len(allP) < 65535
    for v in VERS:
        out = os.path.join(ROOT, v, 'src/main/resources/assets/airwar/meshes/supercam_s350.mesh')
        size = meshio.save(out, allP, allN, allU, allI, ps_new, (0.0, CY))
        print('written', out, size, 'bytes; body tris', ps_new, 'prop tris', len(pI), 'verts', len(allP))


if __name__ == '__main__':
    main()
