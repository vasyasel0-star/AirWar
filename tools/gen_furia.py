#!/usr/bin/env python3
"""Builds the A1-CM Furia mesh (AMS3) and its texture for both versions. Model space: px, +y down, nose -z."""
import math, struct, random
from PIL import Image, ImageDraw
P, N, U, T = [], [], [], []
TS = 512
# texture regions (x0,y0,x1,y1) on a 512 atlas
WTOP=(0,0,512,160); WBOT=(0,160,512,320); POD=(0,320,384,448); FIN=(384,320,512,448); GLASS=(0,448,128,512); DARK=(128,448,256,512); PROP=(256,448,384,512)
def uv(r,s,t): return ((r[0]+1+s*(r[2]-r[0]-2))/TS, (r[1]+1+t*(r[3]-r[1]-2))/TS)
def sub(a,b): return [a[i]-b[i] for i in range(3)]
def cross(a,b): return [a[1]*b[2]-a[2]*b[1], a[2]*b[0]-a[0]*b[2], a[0]*b[1]-a[1]*b[0]]
def grid(pts, uvs, out, wrap=False):
    """Smooth surface from rows x cols of points; out(p) = a point inside, used to aim normals outward."""
    R, C = len(pts), len(pts[0]); base = len(P); acc = [[0,0,0] for _ in range(R*C)]; faces = []
    for r in range(R-1):
        for c in range(C-1):
            a,b,d,e = r*C+c, r*C+c+1, (r+1)*C+c, (r+1)*C+c+1
            for f in ((a,b,e),(a,e,d)):
                q = [pts[i//C][i%C] for i in f]; n = cross(sub(q[1],q[0]), sub(q[2],q[0]))
                if sum(x*x for x in n) < 1e-10: continue
                mid = [sum(p[i] for p in q)/3 for i in range(3)]
                if sum(n[i]*(mid[i]-out(mid)[i]) for i in range(3)) < 0: n = [-x for x in n]; f = (f[0],f[2],f[1])
                faces.append(f)
                for i in f:
                    for k in range(3): acc[i][k] += n[k]
    if wrap:
        for r in range(R):
            s = [acc[r*C][k]+acc[r*C+C-1][k] for k in range(3)]; acc[r*C] = s; acc[r*C+C-1] = s
    for i in range(R*C):
        l = math.sqrt(sum(x*x for x in acc[i])) or 1
        P.append(pts[i//C][i%C]); U.append(uvs[i//C][i%C]); N.append([x/l for x in acc[i]])
    T.extend([tuple(base+i for i in f) for f in faces])
CH = [0,.02,.06,.13,.24,.38,.55,.72,.87,1]
def thick(u): return 5*(.2969*math.sqrt(u)-.126*u-.3516*u*u+.2843*u**3-.1036*u**4)
def wing(stations, rtop, rbot, place, span):
    """stations: (s, leading z, chord, thickness, rise); place(s, v, z) -> xyz"""
    for side, reg in ((-1,rtop),(1,rbot)):
        pts, uvs = [], []
        for s,z,c,th,rise in stations:
            pts.append([place(s, rise+side*th*thick(u), z+c*u) for u in CH])
            uvs.append([uv(reg, abs(s)/span, (z+c*u+9)/22) for u in CH])
        def inside(m):
            best = min((p for row in pts for p in row), key=lambda p: sum((p[i]-m[i])**2 for i in range(3)))
            v = place(1, side, 0); o = place(1, 0, 0)
            return [m[i]-(v[i]-o[i]) for i in range(3)]
        grid(pts, uvs, inside)
Y = -6.0
LE = [(1.2,-7.4),(3.5,-3.9),(6,-2.3),(9,-2.2),(13,-3.2),(18,-.9),(23,3.0),(26,6.2),(26.8,8.2)]   # scooped "bat" leading edge
TE = [6.0,5.8,5.8,6.1,6.6,7.5,8.8,9.8,9.5]
for sgn in (1,-1):
    th = [.66,.54,.46,.40,.35,.28,.22,.16,.06]; rise = [0,0,-.35,-.65,-.9,-1.0,-.9,-.8,-.75]
    st = [(x, z, TE[i]-z, th[i], rise[i]) for i,(x,z) in enumerate(LE)]
    wing(st, WTOP, WBOT, lambda x,v,z,g=sgn: [g*x, Y+v, z], 26.8)
    # fin: (height, leading z, chord, thickness) - tall, swept, rounded top
    fin = [(-1.7,2.6,3.0,.14),(-1.2,1.5,4.6,.28),(0,.6,6.0,.34),(1.8,2.2,4.9,.28),(3.8,3.9,3.8,.22),(5.6,5.4,2.9,.17),(6.7,6.5,2.0,.12),(7.1,7.2,.9,.04)]
    for side in (-1,1):
        pts = [[[sgn*(5.0+h*.08+side*t*thick(u)), Y-.2-h, z+c*u] for u in CH] for h,z,c,t in fin]
        uvs = [[uv(FIN, u, (7.1-h)/8.8) for u in CH] for h,*_ in fin]
        grid(pts, uvs, lambda m,side=side,sgn=sgn: [m[0]-side*sgn, m[1], m[2]])
def body(rings, reg, seg=20):
    """rings: (z, half width, half height, centre y)"""
    pts = [[[w*math.cos(2*math.pi*i/seg), cy+h*math.sin(2*math.pi*i/seg), z] for i in range(seg+1)] for z,w,h,cy in rings]
    z0, z1 = rings[0][0], rings[-1][0]
    uvs = [[uv(reg, (r[0]-z0)/(z1-z0), i/seg) for i in range(seg+1)] for r in rings]
    cys = {r[0]:r[3] for r in rings}
    grid(pts, uvs, lambda m: [0, rings[len(rings)//2][3], max(z0+(z1-z0)*.3, min(z1-(z1-z0)*.3, m[2]))], wrap=True)
body([(-14.6,0,0,-5.6),(-14.45,.6,.55,-5.6),(-13.9,1.15,1.1,-5.55),(-12.8,1.62,1.62,-5.5),(-11,1.85,1.85,-5.65),(-7,2.05,2.05,-5.85),(-2,1.95,1.9,-6.0),(3,1.5,1.45,-6.05),(7,1.05,1.05,-6.0),(9.2,.75,.75,-6.0),(9.6,0,0,-6.0)], POD)
Q = math.sqrt
body([(-12.6+d,Q(max(0,2.56-d*d)),Q(max(0,2.56-d*d)),-3.7) for d in (-1.6,-1.35,-.9,-.3,.3,.9,1.35,1.6)], DARK)
def disc(z, r, cy, reg):
    ring = lambda k: [[r*k*math.cos(a*math.pi/10), cy+r*k*math.sin(a*math.pi/10), z] for a in range(21)]
    pts = [ring(0), ring(1)]
    grid(pts, [[uv(reg,.5+p[0]/r/2,.5+(p[1]-cy)/r/2) for p in row] for row in pts], lambda m: [m[0],m[1],m[2]+1])
body([(-14.7,1.0,1.0,-3.7),(-13.6,1.0,1.0,-3.7)], DARK)
disc(-14.72, 1.0, -3.7, GLASS)
def rod(a, b, rw, rh, reg):
    pts = [[[p[0]+rw*x, p[1]+rh*y, p[2]] for x,y in ((-1,-1),(1,-1),(1,1),(-1,1),(-1,-1))] for p in (a,b)]
    mid = [(a[i]+b[i])/2 for i in range(3)]
    for k in range(4):
        face = [[row[k], row[k+1]] for row in pts]
        grid(face, [[uv(reg,.2,.2),uv(reg,.8,.2)],[uv(reg,.2,.8),uv(reg,.8,.8)]], lambda m: mid)
    for p in (a,b):
        q = [[[p[0]-rw,p[1]-rh,p[2]],[p[0]+rw,p[1]-rh,p[2]]],[[p[0]-rw,p[1]+rh,p[2]],[p[0]+rw,p[1]+rh,p[2]]]]
        grid(q, [[uv(reg,.5,.5)]*2]*2, lambda m: mid)
rod([0,-6.0,9.4],[0,-6.0,10.7],.28,.28,DARK)               # motor shaft
prop_start = len(T)
body([], DARK) if False else None
for sgn in (1,-1):   # two thin twisted pusher blades
    st = [(0.3,.45),(1.4,.9),(3.0,1.05),(4.6,.85),(5.7,.25)]
    pts = [[[sgn*r, -6.0+sgn*w*k*.8, 10.4+sgn*0+w*k*.28] for k in (-1,0,1)] for r,w in st]
    uvs = [[uv(PROP, r/5.7, (k+1)/2) for k in (-1,0,1)] for r,w in st]
    grid(pts, uvs, lambda m: [m[0], m[1], m[2]-1])
data = struct.pack('<4i2f', 0x33534D41, len(P), len(T), prop_start, 0.0, -6.0)
data += struct.pack('<%df'%(len(P)*3), *[c for p in P for c in p])
data += struct.pack('<%db'%(len(N)*3), *[int(round(c*127)) for n in N for c in n])
data += struct.pack('<%df'%(len(U)*2), *[c for t in U for c in t])
data += struct.pack('<%dH'%(len(T)*3), *[i for t in T for i in t])
# ---- texture ----
random.seed(7)
im = Image.new('RGBA',(TS,TS),(150,156,160,255)); d = ImageDraw.Draw(im)
def fill(r,c): d.rectangle((r[0],r[1],r[2]-1,r[3]-1), fill=c+(255,))
def noise(r,a):
    for x in range(r[0],r[2]):
        for y in range(r[1],r[3]):
            v = random.randint(-a,a); p = im.getpixel((x,y)); im.putpixel((x,y),(p[0]+v,p[1]+v,p[2]+v,255))
fill(WTOP,(222,225,228)); fill(WBOT,(233,236,239)); fill(POD,(226,229,232)); fill(FIN,(230,233,236)); fill(GLASS,(28,42,56)); fill(DARK,(34,36,38)); fill(PROP,(38,39,41))
for r in (WTOP,WBOT,POD,FIN): noise(r,4)
d = ImageDraw.Draw(im)
def W(r,x,z): return (r[0]+x/26.8*(r[2]-r[0]), r[1]+(z+9)/22*(r[3]-r[1]))
line = (172,177,182,255); hinge = (138,144,150,255)
xs = [x for x,_ in LE]
for r in (WTOP,WBOT):
    d.line([W(r,9,-3.1),W(r,9,3.2)], fill=line); d.line([W(r,18,1.8),W(r,18,5.6)], fill=line)
    d.line([W(r,x,t-1.3) for x,t in zip(xs[3:8],TE[3:8])], fill=hinge, width=2)
    d.line([W(r,x,z+.15) for x,z in LE], fill=hinge, width=2)
for k in (.2,.46,.72): d.line([(POD[0]+k*384,POD[1]),(POD[0]+k*384,POD[3])], fill=line)
d.rectangle((150,POD[1]+80,230,POD[1]+112), outline=line)   # belly / top hatches
d.rectangle((110,POD[1]+20,200,POD[1]+50), outline=line)
for x in (156,224):
    for y in (POD[1]+84,POD[1]+108): d.point((x,y), fill=(60,64,68,255))
d.line([(384,332),(512,332)], fill=hinge, width=2)
d = ImageDraw.Draw(im)
def ring(r,c): d.ellipse((64-2*r,480-r,64+2*r,480+r), fill=c+(255,))   # stays inside GLASS (128x64)
ring(31,(190,194,198)); ring(25,(20,21,23)); ring(17,(70,76,84)); ring(14,(14,22,34)); ring(8,(36,66,104))
d.ellipse((46,471,58,477), fill=(225,240,255,255))
d.rectangle((PROP[2]-22,PROP[1],PROP[2],PROP[3]), fill=(200,200,196,255))
for root in ('forge-1.20.1','neoforge-1.21.1'):
    a = root+'/src/main/resources/assets/airwar/'
    open(a+'meshes/furia.mesh','wb').write(data); im.save(a+'textures/entity/drone/furia.png')
print(len(P),'verts',len(T),'tris, prop from',prop_start)
