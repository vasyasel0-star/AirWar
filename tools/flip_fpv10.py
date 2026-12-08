"""Turn fpv_10.mesh 180 degrees around the vertical axis so its nose looks to -z (flight direction)."""
import struct, sys, numpy as np, meshio
for path in sys.argv[1:]:
    m, P, N, U, I, ps, ex = meshio.load(path)
    assert m == b'AMS2'
    P = P.copy(); N = N.copy(); P[:, 0] *= -1; P[:, 2] *= -1; N[:, 0] *= -1; N[:, 2] *= -1
    cx = [-v for v in ex['cx']]; cz = [-v for v in ex['cz']]
    out = struct.pack('<4sIII', b'AMS2', len(P), len(I), ps) + struct.pack('<4i', *ex['re']) + struct.pack('<4f', *cx) + struct.pack('<4f', *cz)
    out += P.astype('<f4').tobytes() + np.clip(np.round(N * 127), -127, 127).astype('i1').tobytes() + U.astype('<f4').tobytes() + I.astype('<u2').tobytes()
    open(path, 'wb').write(out); print(path, len(out))
