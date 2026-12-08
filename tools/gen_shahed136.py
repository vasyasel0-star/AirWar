"""Shahed-131 / Shahed-136 triangle mesh + texture atlas.

Builds the model in "design" units (y up, nose toward +z, wing half-span 1.25), then converts it to
MeshModel space (16 px = 1 block, +y down, nose toward -z, fuselage axis at y = -4 like the old Geran box model).
Writes assets/airwar/meshes/shahed_136.mesh (AMS3) and textures/entity/drone/shahed_131.png / shahed_136.png
for both the forge-1.20.1 and neoforge-1.21.1 trees. Sizes per kind come from ShahedScale (131 smaller).
"""
import math, os, numpy as np
from PIL import Image, ImageDraw
import meshio

K = 17.6          # design unit -> model px: fits the old Geran box model (span ~48 px, length ~54 px)
ZC, ZG, YAX = 0.2, -6.7, -4.0
TEX = 1024

# ---------------------------------------------------------------- atlas regions
WING = (0, 0, 640, 640)            # planform x in [-1.45,1.45], z in [-1.3,1.6]
BODY = (640, 0, 1024, 640)         # u around tube, v along z 1.6 -> -1.0
SW = {n: (64 + 128 * i, 832) for i, n in enumerate(["grey", "dark", "alu", "black", "white", "wire"])}

def wing_uv(x, z):
    return ((x + 1.45) / 2.9 * 640 / TEX, (1.6 - z) / 2.9 * 640 / TEX)

def sw_uv(n):
    u, v = SW[n]; return (u / TEX, v / TEX)

# ---------------------------------------------------------------- builder
class B:
    def __init__(s): s.P, s.U, s.N, s.T = [], [], [], []
    def prim(s, pts, uvs, tris, normals=None):
        base = len(s.P); pts = np.asarray(pts, float)
        if normals is None:
            n = np.zeros_like(pts)
            for a, b, c in tris:
                f = np.cross(pts[b] - pts[a], pts[c] - pts[a]); n[a] += f; n[b] += f; n[c] += f
            c = pts.mean(0)
            if np.sum(np.sign(np.einsum('ij,ij->i', n, pts - c))) < 0: n = -n   # keep normals pointing outward
            normals = n
        normals = np.asarray(normals, float)
        l = np.linalg.norm(normals, axis=1, keepdims=True); l[l == 0] = 1; normals = normals / l
        s.P += list(pts); s.U += list(uvs); s.N += list(normals)
        s.T += [(a + base, b + base, c + base) for a, b, c in tris]

def rot(ax, a):
    c, s_ = math.cos(a), math.sin(a)
    if ax == 'x': return np.array([[1, 0, 0], [0, c, -s_], [0, s_, c]])
    if ax == 'y': return np.array([[c, 0, s_], [0, 1, 0], [-s_, 0, c]])
    return np.array([[c, -s_, 0], [s_, c, 0], [0, 0, 1]])

def xf(pts, M=np.eye(3), t=(0, 0, 0), sc=1.0):
    return (np.asarray(pts) @ np.asarray(M).T) * sc + np.asarray(t)

def box(b, c, size, col, M=np.eye(3), t=(0, 0, 0), sc=1.0):
    hx, hy, hz = np.array(size) / 2; uv = sw_uv(col)
    for ax in range(3):
        for sg in (-1, 1):
            n = np.zeros(3); n[ax] = sg
            o = [i for i in range(3) if i != ax]
            quad = []
            for a, bb in ((-1, -1), (1, -1), (1, 1), (-1, 1)):
                p = np.zeros(3); p[ax] = sg; p[o[0]] = a; p[o[1]] = bb
                quad.append(np.array(c) + p * [hx, hy, hz])
            pts = xf(quad, M, t, sc); nn = xf([n], M)
            b.prim(pts, [uv] * 4, [(0, 1, 2), (0, 2, 3)], [nn[0]] * 4)

def cyl(b, c, r, L, axis, col, seg=24, M=np.eye(3), t=(0, 0, 0), sc=1.0, r2=None):
    r2 = r if r2 is None else r2
    A = {'z': np.eye(3), 'x': rot('y', math.pi / 2), 'y': rot('x', -math.pi / 2)}[axis]
    uv = sw_uv(col); pts, tris = [], []
    for i in range(seg + 1):
        a = 2 * math.pi * i / seg
        pts += [[r * math.cos(a), r * math.sin(a), L / 2], [r2 * math.cos(a), r2 * math.sin(a), -L / 2]]
    for i in range(seg):
        p = 2 * i; tris += [(p, p + 1, p + 3), (p, p + 3, p + 2)]
    W = A @ np.eye(3)
    b.prim(xf(xf(pts, A, c), M, t, sc), [uv] * len(pts), tris)
    for zz, rr, sg in ((L / 2, r, 1), (-L / 2, r2, -1)):
        cap = [[0, 0, zz]] + [[rr * math.cos(2 * math.pi * i / seg), rr * math.sin(2 * math.pi * i / seg), zz] for i in range(seg)]
        tr = [(0, 1 + i, 1 + (i + 1) % seg) for i in range(seg)]
        nn = xf([[0, 0, sg]], M @ A)[0]
        b.prim(xf(xf(cap, A, c), M, t, sc), [uv] * len(cap), tr, [nn] * len(cap))

def lathe(b, prof, seg, uvf, t=(0, 0, 0)):
    """prof: list of (z, r) along the z axis; uvf(u, z) -> uv."""
    pts, uvs, tris = [], [], []
    for j, (z, r) in enumerate(prof):
        for i in range(seg + 1):
            u = i / seg; a = 2 * math.pi * u
            pts.append([r * math.sin(a), -r * math.cos(a), z]); uvs.append(uvf(u, z))
    w = seg + 1
    for j in range(len(prof) - 1):
        for i in range(seg):
            p = j * w + i; tris += [(p, p + w, p + w + 1), (p, p + w + 1, p + 1)]
    b.prim(xf(pts, t=t), uvs, tris)

def ellipsoid(b, c, rad, M, col, seg=20, rings=10):
    pts, tris = [], []
    for j in range(rings + 1):
        th = math.pi * j / rings
        for i in range(seg + 1):
            ph = 2 * math.pi * i / seg
            pts.append([math.sin(th) * math.cos(ph), math.sin(th) * math.sin(ph), math.cos(th)])
    w = seg + 1
    for j in range(rings):
        for i in range(seg):
            p = j * w + i; tris += [(p, p + w, p + w + 1), (p, p + w + 1, p + 1)]
    unit = np.array(pts)
    b.prim(xf(unit * rad, M, c), [sw_uv(col)] * len(pts), tris, xf(unit / rad, M))

def torus(b, c, R, r, col, seg=40, tseg=10):
    pts, tris = [], []
    for i in range(seg + 1):
        a = 2 * math.pi * i / seg
        for j in range(tseg + 1):
            q = 2 * math.pi * j / tseg
            pts.append([(R + r * math.cos(q)) * math.cos(a), (R + r * math.cos(q)) * math.sin(a), r * math.sin(q)])
    w = tseg + 1
    for i in range(seg):
        for j in range(tseg):
            p = i * w + j; tris += [(p, p + w, p + w + 1), (p, p + w + 1, p + 1)]
    b.prim(xf(pts, t=c), [sw_uv(col)] * len(pts), tris)

def tube(b, ctrl, r, col, M, t, sc, seg=16, ring=6):
    ctrl = np.array(ctrl, float)
    def cr(u):  # quadratic Bezier through ctrl (smooth enough for a lead wire)
        return (1 - u) ** 2 * ctrl[0] + 2 * (1 - u) * u * ctrl[1] + u * u * ctrl[2]
    pts, tris = [], []
    for i in range(seg + 1):
        u = i / seg; p = cr(u); d = cr(min(1, u + 1e-3)) - cr(max(0, u - 1e-3)); d /= np.linalg.norm(d)
        a = np.cross(d, [0, 0, 1.0]);
        if np.linalg.norm(a) < 1e-4: a = np.cross(d, [0, 1.0, 0])
        a /= np.linalg.norm(a); bb = np.cross(d, a)
        for j in range(ring + 1):
            q = 2 * math.pi * j / ring; pts.append(p + r * (math.cos(q) * a + math.sin(q) * bb))
    w = ring + 1
    for i in range(seg):
        for j in range(ring):
            p = i * w + j; tris += [(p, p + w, p + w + 1), (p, p + w + 1, p + 1)]
    b.prim(xf(pts, M, t, sc), [sw_uv(col)] * len(pts), tris)

# ---------------------------------------------------------------- wing
def le(x):
    ax = abs(x)
    if ax >= 0.3: return 0.9 - (ax - 0.3) * (1.85 / 0.95)
    lo, hi = 0.0, 1.0  # quadratic bezier (0,1.45) c(.11,1.27) (.3,.9): solve x(s)=ax
    for _ in range(40):
        s = (lo + hi) / 2; xs = 2 * (1 - s) * s * 0.11 + s * s * 0.3
        lo, hi = (s, hi) if xs < ax else (lo, s)
    s = (lo + hi) / 2
    return (1 - s) ** 2 * 1.45 + 2 * (1 - s) * s * 1.27 + s * s * 0.9

def te(x):
    ax = abs(x)
    if ax <= 0.26: return -1.0
    if ax < 0.32: return -1.0 - (ax - 0.26) / 0.06 * 0.15
    return -1.15

def naca(t):
    return (0.2969 * math.sqrt(t) - 0.126 * t - 0.3516 * t * t + 0.2843 * t ** 3 - 0.1036 * t ** 4) / 0.1003

def wing(b):
    NS, NC = 48, 20
    xs = [-1.25 + 2.5 * i / NS for i in range(NS + 1)]
    ts = [(1 - math.cos(math.pi * j / NC)) / 2 for j in range(NC + 1)]   # cosine spacing, dense at both edges
    ring = [(t, 1) for t in reversed(ts)] + [(t, -1) for t in ts[1:]]    # TE(top) -> LE -> TE(bottom)
    pts, uvs, tris = [], [], []
    for x in xs:
        T = 0.06 * (1 + 1.6 * (1 - abs(x) / 1.25) ** 2)
        l, e = le(x), te(x)
        for t, sg in ring:
            z = l - t * (l - e); y = sg * T / 2 * max(naca(t), 0.004)
            pts.append([x, y, z]); uvs.append(wing_uv(x, z))
    w = len(ring)
    for i in range(NS):
        for j in range(w - 1):
            p = i * w + j; tris += [(p, p + w, p + w + 1), (p, p + w + 1, p + 1)]
    b.prim(pts, uvs, tris)
    for x, sg in ((-1.25, -1), (1.25, 1)):   # tip caps
        i0 = 0 if sg < 0 else NS * w
        cap = [np.mean(pts[i0:i0 + w], axis=0)] + pts[i0:i0 + w]
        b.prim(cap, [sw_uv("grey")] * len(cap), [(0, 1 + k, 2 + k) for k in range(w - 1)], [[sg, 0, 0]] * len(cap))

def fins(b):
    shape = [(0, .04), (.26, .28), (.45, .29), (.45, -.34), (.26, -.34), (0, -.04)]
    for s in (-1, 1):
        x0, x1 = (1.25, 1.28) if s > 0 else (-1.28, -1.25)
        n = len(shape)
        for xx, nx in ((x0, -1), (x1, 1)):
            pts = [[xx, bb, -0.73 - a] for a, bb in shape]
            b.prim(pts, [sw_uv("grey")] * n, [(0, k, k + 1) for k in range(1, n - 1)], [[nx, 0, 0]] * n)
        for k in range(n):
            a0, b0 = shape[k]; a1, b1 = shape[(k + 1) % n]
            q = [[x0, b0, -0.73 - a0], [x1, b0, -0.73 - a0], [x1, b1, -0.73 - a1], [x0, b1, -0.73 - a1]]
            d = np.array([0, b1 - b0, -(a1 - a0)]); nrm = np.cross([1, 0, 0], d)
            if np.dot(nrm, [0, (b0 + b1) / 2, -0.73 - (a0 + a1) / 2 + 0.95]) < 0: nrm = -nrm
            b.prim(q, [sw_uv("grey")] * 4, [(0, 1, 2), (0, 2, 3)], [nrm] * 4)

# ---------------------------------------------------------------- body
def body(b):
    zs = np.linspace(-1.0, 1.6, 6)
    lathe(b, [(z, 0.14) for z in zs], 40,
          lambda u, z: ((640 + u * 384) / TEX, ((1.6 - z) / 2.6 * 640) / TEX))
    nose = [(1.6 + 0.308 * math.sin(math.pi / 2 * k / 14), 0.14 * math.cos(math.pi / 2 * k / 14) + 1e-4) for k in range(15)]
    lathe(b, nose, 40, lambda u, z: sw_uv("grey"))
    cap = [[0, 0, -1.0]] + [[0.14 * math.sin(2 * math.pi * i / 40), -0.14 * math.cos(2 * math.pi * i / 40), -1.0] for i in range(40)]
    b.prim(cap, [sw_uv("dark")] * 41, [(0, 1 + i, 1 + (i + 1) % 40) for i in range(40)], [[0, 0, -1]] * 41)
    torus(b, (0, 0, -1.0), 0.137, 0.012, "dark")

def engine(b):
    t, sc, I = (0, 0, -1.14), 0.85, np.eye(3)
    cyl(b, (0, 0, 0), .06, .34, 'z', "dark", 24, I, t, sc)
    cyl(b, (0, 0, -.2), .05, .08, 'z', "alu", 24, I, t, sc, r2=.07)
    for s in (-1, 1):
        for zz in (.08, -.08):
            for i in range(9):
                box(b, (s * (.07 + i * .016), 0, zz), (.012, .13, .12), "alu", I, t, sc)
            box(b, (s * .13, 0, zz), (.15, .08, .08), "alu", I, t, sc)
            box(b, (s * .215, 0, zz), (.025, .14, .13), "dark", I, t, sc)
            cyl(b, (s * .255, 0, zz), .015, .06, 'x', "white", 12, I, t, sc)
            cyl(b, (s * .1, .14, zz), .02, .16, 'y', "alu", 14, I, t, sc)
            tube(b, [(s * .285, 0, zz), (s * .26, .1, zz), (0, .09, 0)], .006, "wire", I, t, sc)
    cyl(b, (0, 0, -1.34), .025, .16, 'z', "dark", 16)

def prop(b):
    t = (0, 0, -1.42); I = np.eye(3)
    cyl(b, (0, 0, 0), .11, .02, 'z', "alu", 40, I, t)
    cyl(b, (0, 0, -.03), .06, .04, 'z', "dark", 32, I, t)
    for i in range(6):
        a = i * math.pi / 3
        cyl(b, (math.cos(a) * .035, math.sin(a) * .035, -.055), .01, .02, 'z', "alu", 10, I, t)
    for sx in (1, -1):
        M = rot('x', 0.3 if sx > 0 else -0.3)
        ellipsoid(b, np.array(t) + [sx * .27, 0, 0], np.array([.25, .055, .012]), M, "black")

# ---------------------------------------------------------------- texture
def texture():
    rng = np.random.default_rng(7)
    base = np.array([143, 155, 157], float)
    img = np.ones((TEX, TEX, 3)) * base + 0
    im = Image.fromarray(np.clip(img, 0, 255).astype(np.uint8)); d = ImageDraw.Draw(im, "RGBA")
    line, hi = (28, 34, 36, 205), (255, 255, 255, 50)

    def rivet(x, y):
        d.ellipse([x - 2.2, y - 2.2, x + 2.2, y + 2.2], fill=(35, 42, 44, 200)); d.point((x - 1, y - 1), fill=(255, 255, 255, 90))

    def poly(pts, f):
        q = [f(*p) for p in pts]; d.polygon(q, outline=line); d.line(q + [q[0]], fill=line, width=2)
        cx, cy = np.mean(q, axis=0)
        for i in range(len(q)):
            a, b_ = np.array(q[i]), np.array(q[(i + 1) % len(q)]); n = max(2, int(np.linalg.norm(b_ - a) / 26))
            for k in range(n):
                p = a + (b_ - a) * k / n; v = np.array([cx, cy]) - p; p = p + v / (np.linalg.norm(v) or 1) * 5; rivet(*p)

    # wing (planform, design units)
    WP = lambda x, z: ((x + 1.45) / 2.9 * 640, (1.6 - z) / 2.9 * 640)
    R2 = lambda x0, z0, x1, z1: [(x0, z0), (x1, z0), (x1, z1), (x0, z1)]
    M = lambda ps: [(-x, z) for x, z in ps]
    for p in (R2(.2, -.45, .6, -.85), R2(.66, -.5, 1.02, -.85), [(.6, -.1), (.67, -.1), (.82, -.35), (.6, -.35)]):
        poly(p, WP); poly(M(p), WP)
    poly(M([(.2, .5), (.33, .5), (.58, .05), (.2, .05)]), WP); poly(M(R2(.18, -.12, .3, -.35)), WP); poly(R2(.2, 0, .42, .45), WP)
    for c in (.24, .32):
        for i in range(4):
            x, y = WP(c, .38 - i * .09); d.rounded_rectangle([x, y, x + 13, y + 11], 3, fill=(28, 34, 36, 220))
    x, y = WP(.28, .58); d.ellipse([x - 3, y - 3, x + 3, y + 3], fill=(28, 34, 36, 220))
    y = WP(0, -.95)[1]; d.line([(0, y), (640, y)], fill=(28, 34, 36, 150), width=2)
    for v in (.3, .42, .95):
        for u in (v, -v):
            x, y = WP(u, -.92); d.line([(x, y), (x, y + 22)], fill=(28, 34, 36, 170), width=2)
    # body (u around, v along)
    BP = lambda u, z: (640 + u * 384, (1.6 - z) / 2.6 * 640)
    y0 = BP(0, 1.496)[1]; d.rectangle([640, y0 - 4, 1024, y0 + 4], fill=(28, 34, 36, 220))
    for z0, z1 in ((.41, .06), (-.29, -.95)):
        poly([(0.39, z0), (0.61, z0), (0.61, z1), (0.39, z1)], BP)
    # swatches
    cols = {"grey": (143, 155, 157), "dark": (52, 54, 56), "alu": (176, 180, 184), "black": (24, 24, 26), "white": (236, 232, 222), "wire": (18, 18, 18)}
    for n, (u, v) in SW.items():
        d.rectangle([u - 60, v - 60, u + 60, v + 60], fill=cols[n] + (255,))
    # soft weathering streaks on the panels
    for _ in range(60):
        x, y = rng.uniform(0, 1024), rng.uniform(0, 640)
        d.line([(x, y), (x + rng.uniform(-3, 3), y + rng.uniform(40, 110))], fill=(40, 46, 48, 14), width=5)
    return im.quantize(colors=128, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE)

# ---------------------------------------------------------------- export
def build():
    b = B(); wing(b); fins(b); body(b); engine(b)
    ps = len(b.T); prop(b)
    P = np.array(b.P); N = np.array(b.N)
    P = np.stack([P[:, 0] * K, -P[:, 1] * K + YAX, -(P[:, 2] - ZC) * K + ZG], 1)
    N = np.stack([N[:, 0], -N[:, 1], -N[:, 2]], 1)
    return P, N, np.array(b.U), np.array(b.T), ps

if __name__ == "__main__":
    P, N, U, I, ps = build()
    assert len(P) < 65536, len(P)
    tex = texture()
    root = os.path.join(os.path.dirname(__file__), "..")
    for tree in ("forge-1.20.1", "neoforge-1.21.1"):
        a = os.path.join(root, tree, "src/main/resources/assets/airwar")
        n = meshio.save(os.path.join(a, "meshes/shahed_136.mesh"), P, N, U, I, ps, pc=(0.0, YAX))
        for k in ("shahed_131", "shahed_136"):
            tex.save(os.path.join(a, "textures/entity/drone", k + ".png"), optimize=True)
    print("verts", len(P), "tris", len(I), "propStart", ps, "bytes", n)
    print("bbox", P.min(0).round(2), P.max(0).round(2))
