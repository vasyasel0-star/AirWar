"""OBJ (nose +X, y up, 1 unit = 1 block) -> AirWar .mesh (AMS3: 16 px = 1 block, +y down, nose -z).
usage: obj2mesh.py in.obj out.mesh SCALE [zneg|zpos] [prop=bayraktar|liutyi|shark|beaver]   (SCALE multiplies the size in blocks; zneg = OBJ nose looks to -Z instead of +X; zpos = OBJ nose looks to +Z)"""
import sys, struct, numpy as np
src, dst, sc = sys.argv[1], sys.argv[2], float(sys.argv[3])
ZNEG = 'zneg' in sys.argv[4:]
ZPOS = 'zpos' in sys.argv[4:]
PROP = next((a.split('=')[1] for a in sys.argv[4:] if a.startswith('prop=')), None)
# propeller = connected components of the OBJ picked by a rule (OBJ coords); axis centre (OBJ coords) the prop spins around
PROPS = {
 'bayraktar': (lambda lo, hi, n: n == 12 and -1.9 < lo[0] and hi[0] < -1.7, (0.0, 0.87, 0.0)),            # 3 blades, pusher
 'liutyi':    (lambda lo, hi, n: n == 12 and -1.63 < lo[0] and hi[0] < -1.5 and abs(lo[2]) < 0.03, (0.0, 0.327, 0.0)),  # 2 blades
 'beaver':    (lambda lo, hi, n: -2.53 < lo[2] and hi[2] < -2.43 and max(abs(lo[0]), abs(hi[0])) < 0.09 and 0.5 < lo[1] and hi[1] < 1.6, (0.0, 1.05, 0.0)),  # UJ-26 Beaver: 2 blades + hub + bolts + shaft, pusher at the tail (nose +Z), spins around the fuselage axis y=1.05
 'shark':     (lambda lo, hi, n: n in (252, 114) and lo[2] > 1.64 and hi[2] < 1.9 and max(abs(lo[0]), abs(hi[0])) < 0.46, (0.0, 0.009, 0.0)),  # hub + 2 blades
}
V, VT, VN, F = [], [], [], []
for ln in open(src):
    t = ln.split()
    if not t: continue
    if t[0] == 'v': V.append([float(x) for x in t[1:4]])
    elif t[0] == 'vt': VT.append([float(t[1]), float(t[2])])
    elif t[0] == 'vn': VN.append([float(x) for x in t[1:4]])
    elif t[0] == 'f':
        idx = []
        for p in t[1:]:
            a = p.split('/'); idx.append((int(a[0]) - 1, int(a[1]) - 1 if len(a) > 1 and a[1] else -1, int(a[2]) - 1 if len(a) > 2 and a[2] else -1))
        for i in range(1, len(idx) - 1): F.append((idx[0], idx[i], idx[i + 1]))
V = np.array(V); VT = np.array(VT) if VT else np.zeros((1, 2)); VN = np.array(VN) if VN else None
def rot(a):  # proper rotation: x' = -z, y' = -y, z' = -x
    a = np.asarray(a, float)
    if ZPOS: return np.stack([a[..., 0], -a[..., 1], -a[..., 2]], -1)   # nose +Z -> -z, wing X -> x (rotation 180 deg about X)
    if ZNEG: return np.stack([-a[..., 0], -a[..., 1], a[..., 2]], -1)   # nose -Z -> -z, wing X -> x
    return np.stack([-a[..., 2], -a[..., 1], -a[..., 0]], -1)
propset = set()
if PROP:
    rule, pc_obj = PROPS[PROP]
    key = {}; ids = [key.setdefault(tuple(np.round(v, 4)), len(key)) for v in V]; par = list(range(len(key)))
    def fnd(a):
        while par[a] != a: par[a] = par[par[a]]; a = par[a]
        return a
    for tri in F:
        a, b, c = [ids[t[0]] for t in tri]; par[fnd(a)] = fnd(b); par[fnd(b)] = fnd(c)
    comp = {}
    for i, tri in enumerate(F): comp.setdefault(fnd(ids[tri[0][0]]), []).append(i)
    for c, tl in comp.items():
        vs = np.unique([t[0] for i in tl for t in F[i]]); lo, hi = V[vs].min(0), V[vs].max(0)
        if rule(lo, hi, len(tl)): propset.update(tl)
    print('prop triangles', len(propset))
    assert propset, 'propeller not found'
    F = [F[i] for i in range(len(F)) if i not in propset] + [F[i] for i in sorted(propset)]
    nprop_start = len(F) - len(propset)
Pm = rot(V) * 16 * sc
mn, mx = Pm.min(0), Pm.max(0)
shift = np.array([-(mn[0] + mx[0]) / 2, 0, -(mn[2] + mx[2]) / 2])
shift[1] = 2.0 - mx[1]          # belly (largest y, y is down) sits at y = +2 like the other meshes
Pm += shift
key, P, N, U, I = {}, [], [], [], []
for tri in F:
    # geometric normal fallback
    a, b, c = [Pm[t[0]] for t in tri]
    gn = np.cross(b - a, c - a); gn /= max(np.linalg.norm(gn), 1e-9)
    for (vi, ti, ni) in tri:
        k = (vi, ti, ni)
        if k not in key:
            key[k] = len(P); P.append(Pm[vi])
            n = rot(VN[ni]) if (VN is not None and ni >= 0) else gn
            N.append(n / max(np.linalg.norm(n), 1e-9))
            u, v = VT[ti] if ti >= 0 else (0, 0)
            U.append([u, 1.0 - v])      # forge:obj with flip_v=false -> v_mc = 1 - v_obj
        I.append(key[k])
assert len(P) < 65536, len(P)
P, N, U = np.array(P, '<f4'), np.array(N), np.array(U, '<f4'); I = np.array(I, '<u2').reshape(-1, 3)
# winding must satisfy cross(b-a,c-a).n > 0 (convention of the other meshes, MeshModel flips at draw time)
cr = np.cross(P[I[:, 1]] - P[I[:, 0]], P[I[:, 2]] - P[I[:, 0]]); d = (cr * (N[I[:, 0]] + N[I[:, 1]] + N[I[:, 2]])).sum(1)
print('winding ok frac', (d > 0).mean())
if (d > 0).mean() < 0.5: I = I[:, [0, 2, 1]]
if PROP:
    pc = (rot(np.array(pc_obj)) * 16 * sc + shift)[:2]; ps_ = nprop_start; print('prop centre (model px)', pc.round(2), 'propStart', ps_)
else:
    pc = (0.0, 0.0); ps_ = len(I)          # no spinning prop group
out = struct.pack('<4sIIIff', b'AMS3', len(P), len(I), ps_, float(pc[0]), float(pc[1]))
out += P.tobytes() + np.clip(np.round(N * 127), -127, 127).astype('i1').tobytes() + U.tobytes() + I.tobytes()
open(dst, 'wb').write(out)
print(dst, 'verts', len(P), 'tris', len(I), 'bbox', P.min(0).round(1), P.max(0).round(1), 'bytes', len(out))
