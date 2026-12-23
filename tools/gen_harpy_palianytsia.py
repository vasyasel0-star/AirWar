#!/usr/bin/env python3
"""Smooth meshes for Harpy (garpiya_a1) and Palianytsia. Units: model pixels, y down, +z = tail."""
import struct, sys, numpy as np
from math import cos, sin, pi
root = sys.argv[1] if len(sys.argv) > 1 else '.'

class Mesh:
    def __init__(s, size): s.size=size; s.P=[]; s.N=[]; s.U=[]; s.T=[]
    def tri(s, pts, nrm, uv):
        pts=np.array(pts,float); face=np.cross(pts[1]-pts[0],pts[2]-pts[0])
        if np.linalg.norm(face)<1e-7: return
        if face.dot(np.sum(nrm,0))<0: pts=pts[[0,2,1]]; nrm=[nrm[0],nrm[2],nrm[1]]; uv=[uv[0],uv[2],uv[1]]
        s.T.append(range(len(s.P),len(s.P)+3))
        for p,n,u in zip(pts,nrm,uv): s.P.append(p); s.N.append(n/np.linalg.norm(n)); s.U.append(np.array(u)/s.size)
    def loft(s, rings, uvf, caps=(True,True)):
        """rings: equal-length closed point loops; smooth shading along the surface."""
        R=np.array(rings,float); n,m,_=R.shape; C=R.mean(1); NR=np.zeros_like(R)
        for i in range(n):
            for j in range(m):
                a=R[min(i+1,n-1),j]-R[max(i-1,0),j]; b=R[i,(j+1)%m]-R[i,(j-1)%m]
                v=np.cross(a,b); o=R[i,j]-C[i]
                if np.linalg.norm(v)<1e-6: v=o if np.linalg.norm(o)>1e-6 else C[i]-C[n-1-i]
                NR[i,j]=v if v.dot(o)>=0 else -v
        for i in range(n-1):
            for j in range(m):
                k=(j+1)%m
                for t in (((i,j),(i+1,j),(i+1,k)),((i,j),(i+1,k),(i,k))):
                    s.tri([R[a] for a in t],[NR[a] for a in t],[uvf(R[a]) for a in t])
        for i,o,on in ((0,1,caps[0]),(n-1,n-2,caps[1])):
            if on:
                nv=C[i]-C[o]
                for j in range(m):
                    p=[C[i],R[i,j],R[i,(j+1)%m]]; s.tri(p,[nv]*3,[uvf(q) for q in p])
    def plate(s, outline, axis, lo, hi, uvf):
        """Extrude a convex outline (2D, in the two other axes) between lo and hi, sharp smooth edges."""
        def p3(q,w):
            v=list(q); v.insert(axis,w); return np.array(v,float)
        c=np.mean(outline,0); e=np.zeros(3); e[axis]=1
        for w,n in ((lo,-e),(hi,e)):
            for i in range(1,len(outline)-1):
                p=[p3(outline[k],w) for k in (0,i,i+1)]; s.tri(p,[n]*3,[uvf(q) for q in p])
        for a,b in zip(outline,outline[1:]+outline[:1]):
            p=[p3(a,lo),p3(b,lo),p3(b,hi),p3(a,hi)]
            out=p3((np.array(a)+b)/2-c,0); d=p3(np.array(b)-a,0); out-=d*out.dot(d)/d.dot(d)
            for t in ((0,1,2),(0,2,3)): s.tri([p[k] for k in t],[out]*3,[uvf(p[k]) for k in t])
    def save(s, name, prop_start=None, pivot=(0,0)):
        nt=len(s.T); P=np.array(s.P,'<f4'); assert len(P)<65536
        data=struct.pack('<4i2f',0x33534D41,len(P),nt,nt if prop_start is None else prop_start,*pivot)
        data+=P.tobytes()+np.round(np.array(s.N)*127).astype('i1').tobytes()+np.array(s.U,'<f4').tobytes()+np.arange(nt*3,dtype='<u2').tobytes()
        for v in ('forge-1.20.1','neoforge-1.21.1'):
            open(f'{root}/{v}/src/main/resources/assets/airwar/meshes/{name}.mesh','wb').write(data)
        print(name,len(P),nt)

def ellipse(z,rx,ry,cy,m=24,power=1.0):
    f=lambda v:np.sign(v)*abs(v)**power
    return [(rx*f(cos(2*pi*j/m)),cy+ry*f(sin(2*pi*j/m)),z) for j in range(m)]
def lathe(mesh,prof,cy,uvf,**kw): mesh.loft([ellipse(z,r,r,cy) for z,r in prof],uvf,**kw)

# ---------------- Harpy
h=Mesh(256)
skin=lambda p:(40+p[0]+0.3*p[1],87+p[2]); steel=lambda p:(10+0.3*p[0],137+0.2*p[1]); black=lambda p:(10+0.3*p[0],149+0.2*p[1])
# one tube of constant rounded-square section; it sinks into the wing about 4 px before the intake
def sq(z,w,cy): return ellipse(z,w,w,cy,32,0.75)
W=2.35
tube=[sq(-31+2.2*(1-cos(a)),W*max(sin(a),0.05)**0.6,-3.5) for a in np.linspace(0,pi/2,8)]
tube+=[sq(z,W,-3.5) for z in (-20,-10,-2,1)]+[sq(3,2.15,-3.5),sq(4.8,1.75,-3.5),sq(6.3,1.0,-3.5)]
h.loft(tube,skin)
# delta wing: rounded airfoil, flat bottom, runs straight into the tip fins
prof=[(0,0),(0.04,0.45),(0.15,0.8),(0.35,1.0),(0.65,0.8),(1.0,0.12)]
def section(x):
    a=abs(x); le=-10+1.45*(a-2.5); th=2.4-1.6*min(1,max(0,(a-2)/19)); c=22-le
    return [(x,-2.6-th*t,le+c*u) for u,t in prof]+[(x,-2.6,22),(x,-2.6,le+c*0.04)]
h.loft([section(x) for x in np.linspace(-21.1,21.1,41)],skin)
# tip fins: one outline that contains the whole wing tip section
fin=[(-1.2,16.6),(-2.4,17.2),(-4.9,19.9),(-5.2,20.5),(-5.2,22.4),(-4.9,22.7),(-0.6,22.5),(-0.6,19.8)]
for x in (-21.45,20.85): h.plate([(y-1.4,z) for y,z in fin],0,x,x+0.6,skin)
# intake cowling: rounded-square loft, low hump behind the end of the tube
cowl=[(10.5,1.75,-7.3),(11.2,2.0,-7.65),(13,2.1,-8.05),(15,2.05,-8.1),(17,1.85,-7.8),(18.8,1.5,-7.2),(20,1.15,-6.6)]
def ring(z,w,top,bottom=-3.0): return ellipse(z,w,(bottom-top)/2,(bottom+top)/2+1.0,28,0.6)
h.loft([ring(*c) for c in cowl],skin,caps=(False,True))
# intake mouth: thick lip, inner duct going back, black bottom
mouth=[ring(10.5,1.75,-7.3),ring(10.35,1.55,-7.1,-3.3),ring(10.6,1.35,-6.9,-4.6)]
h.loft(mouth,skin,caps=(False,False))
h.loft([ring(10.6,1.35,-6.9,-4.6),ring(12.6,1.1,-6.7,-4.8)],black,caps=(False,True))
# motor: crankcase, finned cylinders, exhausts
C=-4.4
lathe(h,[(19.5,1.1),(21.6,1.1),(22.2,0.7),(23.0,0.35)],C,steel)
def cyl(x0,x1,r,z,m,uvf):
    h.loft([[(x,C+r*cos(2*pi*j/12),z+r*sin(2*pi*j/12)) for j in range(12)] for x in (x0,x1)],uvf)
for s in (-1,1):
    cyl(s*0.9,s*2.3,0.55,21.0,12,steel)
    for k in range(4): cyl(s*(1.35+0.28*k),s*(1.47+0.28*k),0.85,21.0,12,steel)
    cyl(s*2.25,s*2.6,0.4,21.0,12,black)
    lathe_pts=[[(s*1.5+px,py,pz) for px,py,pz in ellipse(z,0.3,0.3,-3.4,10)] for z in (21.0,23.0)]
    h.loft(lathe_pts,black)
# ---- propeller (spins about z through (0, C))
start=len(h.T)
for s in (-1,1):
    st=[(0.4,0.45),(1.5,0.75),(3.0,1.0),(4.8,0.95),(6.2,0.75),(7.0,0.45),(7.3,0.12)]
    h.loft([[(s*x,C+s*(w*cos(2*pi*j/12)),23.3+0.14*sin(2*pi*j/12)+0.22*w*cos(2*pi*j/12)) for j in range(12)] for x,w in st],steel)
lathe(h,[(22.8,0.65),(23.6,0.65),(24.1,0.45),(24.5,0.05)],C,steel)
h.save('garpiya_a1',start,(0,C))

# ---------------- Palianytsia
p=Mesh(128)
plain=lambda q:(44+1.5*abs(q[0]),64+2.5*q[2])
body=lambda q:(32+95*abs(np.arctan2(q[0],-q[1]))/pi,64+2.5*q[2]); lip=lambda q:(3+0.1*q[0],83+0.1*q[1]); dark=lambda q:(3+0.1*q[0],67+0.1*q[1]); hole=lambda q:(3+0.1*q[0],95+0.1*q[1])
def rad(z):
    if z<-4: t=max(0,(z+19)/15); return 2.7*max(0,1-(1-t)**2)**0.62
    return 2.7 if z<11 else 2.7-0.75*((z-11)/7)**2
lathe(p,[(z,max(rad(z),0.03)) for z in [-19,-18.85,-18.5,-18,-17,-16,-14.5,-13,-11,-9,-7,-4,3,11,13,15,17]],0,body,caps=(False,True))
for z in (-3,5,11): lathe(p,[(z,2.74),(z+0.25,2.74)],0,dark,caps=(False,False))
lathe(p,[(16.9,1.95),(17.6,1.9)],0,lip); lathe(p,[(17.5,1.5),(18.1,1.45)],0,dark); lathe(p,[(17.6,0.95),(18.14,0.95)],0,hole)
# wings with upturned tips: one continuous surface
for s in (-1,1):
    st=[(2.2,0.3,-5.8,-0.2,0.5),(11,0.3,-4.4,0.26,0.42),(13.0,0.25,-4.1,0.34,0.4),(13.7,-0.05,-3.95,0.2,0.38),(14.5,-0.6,-3.75,-0.15,0.34),(15.6,-1.4,-3.45,-0.7,0.26)]
    p.loft([[(s*x,y,le),(s*x,y-t/2,le+(te-le)*0.2),(s*x,y-t*0.35,le+(te-le)*0.65),(s*x,y,te),(s*x,y+t*0.35,le+(te-le)*0.65),(s*x,y+t/2,le+(te-le)*0.2)] for x,y,le,te,t in st],plain)
    p.plate([(s*2.0,12.0),(s*7.2,12.95),(s*7.7,13.4),(s*7.7,14.9),(s*2.0,15.2)],1,-0.25,0.25,plain)
# dorsal fin
p.plate([(-2.0,9.0),(-8.7,14.6),(-9.2,15.4),(-9.2,18.2),(-8.8,18.5),(-2.0,15.4)],0,-0.3,0.3,plain)
p.save('palianytsia')
