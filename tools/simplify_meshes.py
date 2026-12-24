#!/usr/bin/env python3
"""Облегчение тяжёлых мешей (Иноходец, С-70, Шахед-129) без заметной разницы на вид.
Упрощает только там, где ошибка формы, нормалей и UV мала; текстуры не меняются.
Нужны numpy и meshoptimizer.  Запуск из корня репозитория: python3 tools/simplify_meshes.py [имя ...]
ВНИМАНИЕ: меняет .mesh на месте; после перегенерации модели запустить заново."""
import ctypes, os, sys
import numpy as np
from meshoptimizer._loader import lib
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from meshio import load, save

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
VERS = ('forge-1.20.1', 'neoforge-1.21.1')
ERROR = float(os.environ.get('ERR', '0.0002'))    # доля от размера модели (~0,03 px из 144): колёса и мелочь не портятся


def weld(P, N, U, I):
    key = np.hstack([P, np.round(N * 127), U]).astype('<f4')
    _, first, inv = np.unique(key, axis=0, return_index=True, return_inverse=True)
    return P[first], N[first], U[first], inv.reshape(-1)[I]


def simplify(P, N, U, I):
    if len(I) == 0:
        return I
    idx = I.reshape(-1).astype(np.uint32)
    out = np.zeros_like(idx)
    attr = np.ascontiguousarray(np.hstack([N, U]), np.float32)
    w = np.array([.01, .01, .01, 1.0, 1.0], np.float32)
    pos = np.ascontiguousarray(P, np.float32)
    U32, F32, SZ = ctypes.POINTER(ctypes.c_uint), ctypes.POINTER(ctypes.c_float), ctypes.c_size_t
    f = lib.meshopt_simplifyWithAttributes
    f.restype = SZ
    f.argtypes = [U32, U32, SZ, F32, SZ, SZ, F32, SZ, F32, SZ, ctypes.c_void_p, SZ, ctypes.c_float, ctypes.c_uint, F32]
    n = f(out.ctypes.data_as(U32), idx.ctypes.data_as(U32), len(idx), pos.ctypes.data_as(F32), len(pos), 12,
          attr.ctypes.data_as(F32), 20, w.ctypes.data_as(F32), 5, None, 3, ERROR, 1, None)   # 1 = края открытых поверхностей не трогать (без дыр)
    return out[:n].reshape(-1, 3).astype(int)


if __name__ == '__main__':
    for name in sys.argv[1:] or ['orion', 's_70', 'shahed_129']:
        for ver in VERS:
            path = os.path.join(ROOT, ver, 'src/main/resources/assets/airwar/meshes', name + '.mesh')
            magic, P, N, U, I, ps, extra = load(path)
            assert magic == b'AMS3', name
            nt = len(I)
            P, N, U, I = weld(P, N, U, I.astype(int))
            ps = min(ps, nt)
            body, prop = simplify(P, N, U, I[:ps]), simplify(P, N, U, I[ps:])
            J = np.vstack([body, prop.reshape(-1, 3)])
            used = np.unique(J)
            remap = np.zeros(len(P), int); remap[used] = np.arange(len(used))
            size = save(path, P[used], N[used], U[used], remap[J], len(body), extra['pc'])
            print(ver, name, 'треугольники', nt, '->', len(J), '| вершины ->', len(used), '| байт', size)
