#!/usr/bin/env python3
"""Original Orlan-10/30 style UAV mesh generator (twin-boom, pusher prop). Pure numpy, our own geometry.
Output: AMS3 mesh (see MeshModel.java) + 128x64 palette texture. Model space: 16px=1 block, +y down, nose -z."""
import sys,math,numpy as np
from PIL import Image,ImageDraw
import os;sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
import meshio
TW,TH=128,64
CELL={'white':0,'lgray':1,'dgray':2,'black':3,'lens':4,'mgray':5,'red':6}
def cuv(name):  # centre of a palette cell (8x8 cells on bottom row band y=48..56)
    k=CELL[name];return ((k*8+4)/TW,(52)/TH)
class B:
    def __init__(s):s.P=[];s.N=[];s.U=[];s.I=[]
    def v(s,p,n,uv):s.P.append(p);s.N.append(n);s.U.append(uv);return len(s.P)-1
    def tri(s,a,b,c):s.I.append((a,b,c))
def norm(v):
    l=np.linalg.norm(v);return v/l if l>1e-12 else v
def grid(b,pts,uvs,centers,wrap=True,smooth=True,capA=None,capB=None):
    R=len(pts);C=len(pts[0]);pts=[[np.array(p,float) for p in r] for r in pts]
    ncol=C if wrap else C-1
    acc={}
    faces=[]
    for r in range(R-1):
        for c in range(ncol):
            c2=(c+1)%C
            q=[(r,c),(r+1,c),(r+1,c2),(r,c2)]
            P=[pts[i][j] for i,j in q]
            cen=(centers[r]+centers[r+1])/2
            for tri in ((0,1,2),(0,2,3)):
                a,b_,c_=[P[t] for t in tri]
                g=np.cross(b_-a,c_-a)
                if np.linalg.norm(g)<1e-10:continue
                if np.dot(g,(a+b_+c_)/3-cen)<0:tri=(tri[0],tri[2],tri[1]);g=-g
                faces.append((q,tri,norm(g)))
                for t in tri:
                    key=q[t][0],q[t][1]%C;acc[key]=acc.get(key,0)+g
    for q,tri,gn in faces:
        ids=[]
        for t in tri:
            i,j=q[t]
            if smooth:n=norm(acc[(i,j%C)])
            else:n=gn
            ids.append(b.v(pts[i][j],n,uvs[i][j] if j<len(uvs[i]) else uvs[i][-1]))
        b.tri(*ids)
    for cap,row,outward in ((capA,0,-1),(capB,R-1,1)):
        if cap is None:continue
        ring=pts[row];cen=np.mean(ring,0)
        for c in range(ncol):
            a,b_=ring[c],ring[(c+1)%C]
            g=np.cross(b_-cen,a-cen) if False else np.cross(a-cen,b_-cen)
            if np.dot(g,cen-centers[row])<0 and np.dot(g,(cen-np.mean(centers,0)))<0:g=-g;a,b_=b_,a
            # orient away from part middle
            mid=np.mean(centers,0)
            g=np.cross(a-cen,b_-cen)
            if np.dot(g,cen-mid)<0:a,b_=b_,a;g=-g
            n=norm(g);u=cap
            b.tri(b.v(cen,n,u),b.v(a,n,u),b.v(b_,n,u))
def revolve(b,prof,nseg=12,axis_x=0.0,cell='white',rect=None,smooth=True,cap_end=True,cap_start=False):
    """prof: list of (z, rx, ry, yc) along z."""
    pts=[];uvs=[];cen=[]
    n=len(prof)
    for r,(z,rx,ry,yc) in enumerate(prof):
        row=[];ur=[]
        for k in range(nseg+1):
            a=2*math.pi*k/nseg
            row.append((axis_x+rx*math.cos(a),yc+ry*math.sin(a),z))
            if rect:
                x0,y0,x1,y1=rect;ur.append(((x0+(x1-x0)*r/(n-1))/TW,(y0+(y1-y0)*k/nseg)/TH))
            else:ur.append(cuv(cell))
        pts.append(row);uvs.append(ur);cen.append(np.array([axis_x,yc,z]))
    cap=cuv(cell) if not rect else ((rect[0]+rect[2])/2/TW,(rect[1]+rect[3])/2/TH)
    grid(b,[r[:-1] for r in pts],[u[:-1] for u in uvs],cen,True,smooth,capA=cap if cap_start else None,capB=cap if cap_end else None)
def naca(t,m=9):
    xs=[(1-math.cos(math.pi*i/(m-1)))/2 for i in range(m)]
    def yt(x):return 5*t*(0.2969*math.sqrt(x)-0.1260*x-0.3516*x*x+0.2843*x**3-0.1015*x**4)
    up=[(x,yt(x)) for x in xs];lo=[(x,-yt(x)) for x in xs[-2:0:-1]]
    return up+lo
def wing(b,st,rect=None,cell='white'):
    """st: list of (x, y, zLE, chord, thick) stations (span along x). Ring = airfoil in (z,y)."""
    pts=[];uvs=[];cen=[]
    for i,(x,y,z0,ch,th) in enumerate(st):
        af=naca(th/ch if ch else 0.1);row=[];ur=[]
        for k,(xc,yy) in enumerate(af):
            row.append((x,y-yy*ch,z0+xc*ch))   # y down: upper surface -> smaller y
            if rect:
                x0,y0,x1,y1=rect;ur.append(((x0+(x1-x0)*xc)/TW,(y0+(y1-y0)*i/(len(st)-1))/TH))
            else:ur.append(cuv(cell))
        pts.append(row);uvs.append(ur);cen.append(np.array([x,y,z0+ch*0.4]))
    cap=cuv(cell) if not rect else ((rect[0]+rect[2])/2/TW,(rect[1]+rect[3])/2/TH)
    grid(b,pts,uvs,cen,True,False,capA=cap,capB=cap)
def fin(b,st,cell='white'):
    """vertical surface: st list of (y, x, zLE, chord, thick); ring in (z,x)."""
    pts=[];uvs=[];cen=[]
    for (y,x,z0,ch,th) in st:
        af=naca(th/ch);pts.append([(x+yy*ch,y,z0+xc*ch) for xc,yy in af]);uvs.append([cuv(cell)]*len(af));cen.append(np.array([x,y,z0+ch*0.4]))
    grid(b,pts,uvs,cen,True,False,capA=cuv(cell),capB=cuv(cell))
def sphere(b,c,r,cell,nseg=10,stack=6,sz=1.0):
    prof=[]
    for i in range(stack+1):
        a=math.pi*i/stack;prof.append((c[2]-r*sz*math.cos(a),r*math.sin(a)*0.999+1e-3,r*math.sin(a)*0.999+1e-3,c[1]))
    revolve(b,prof,nseg,c[0],cell,cap_end=False)
def prop(b,r,zc,chord=0.95):
    """two flat blades, double-sided, thin; hub at (0,0)."""
    cell=cuv('black')
    for s in (1,-1):
        pts=[(0.3*s,-chord*0.5),(r*s,-chord*0.22),(r*s,chord*0.22),(0.3*s,chord*0.5)]
        for dz,nz in ((-0.07,-1),(0.07,1)):
            vs=[(p[0],p[1],zc+dz) for p in pts]
            ids=[b.v(np.array(v,float),np.array([0,0,nz],float),cell) for v in vs]
            if nz<0:b.tri(ids[0],ids[1],ids[2]);b.tri(ids[0],ids[2],ids[3])
            else:b.tri(ids[0],ids[2],ids[1]);b.tri(ids[0],ids[3],ids[2])
    # hub disc
    revolve(b,[(zc-0.4,0.55,0.55,0),(zc+0.4,0.55,0.55,0)],10,0,'dgray',cap_start=True,cap_end=True)

def build(big):
    """Orlan-10/30: single fuselage, mid wing with dihedral, single swept fin + stabiliser, tractor prop in nose."""
    b=B();FR=(0,0,64,32);WR=(64,0,128,32)
    k=1.0
    L=-12.2
    prof=[(L,0.02,0.02,0),(L+0.5,1.1,1.1,0),(L+1.6,1.75,1.8,0),(-9,2.0,2.1,0),(-3,2.05,2.1,0),(2,1.85,1.9,-0.1),(7,1.3,1.35,-0.35),(11,0.8,0.85,-0.7),(14,0.45,0.5,-0.95)]
    revolve(b,prof,14,0,rect=FR,cap_end=True)
    # nose sensor window + belly camera bulge
    sphere(b,(0,1.7,-8.8),0.85 if not big else 1.05,'dgray',10,6)
    revolve(b,[(-12.0,0.5,0.5,0.2),(-11.4,0.6,0.6,0.2)],10,0,'lens',cap_start=True,cap_end=False)
    # wing: low-mid, wide chord, rounded tip, dihedral
    span=24.0;st=[]
    for x in (-span,-span*0.9,-span*0.5,0,span*0.5,span*0.9,span):
        f=abs(x)/span;ch=6.6-2.6*f if f<0.95 else 2.2;st.append((x,0.7-1.9*f**1.5,-5.5+0.8*f,ch,1.2-0.65*f))
    wing(b,st,WR)
    # tail: one swept fin + stabiliser
    fin(b,[(-0.4,0,8.6,5.0,0.5),(-2.5,0,9.8,4.0,0.42),(-4.5,0,11.2,3.0,0.36),(-6.6,0,12.6,2.2,0.3)])
    wing(b,[(-6.8,-0.7,11.0,2.0,0.32),(-3.4,-0.7,10.2,3.0,0.4),(0,-0.7,9.8,3.5,0.45),(3.4,-0.7,10.2,3.0,0.4),(6.8,-0.7,11.0,2.0,0.32)])
    ps=len(b.I)
    zc=-12.9
    revolve(b,[(zc-0.9,0.02,0.02,0),(zc-0.5,0.5,0.5,0),(zc+0.4,0.62,0.62,0)],10,0,'dgray',cap_end=True)
    prop(b,2.6 if not big else 2.9,zc+0.5,0.8)
    return b,ps

def finalize(b,ps):
    P=np.array(b.P,float);N=np.array(b.N,float);U=np.array(b.U,float);I=np.array(b.I,int)
    return P,N,U,I

def texture(path,big):
    im=Image.new('RGB',(TW,TH),(238,240,243));d=ImageDraw.Draw(im)
    # fuselage rect (0,0,64,32): u along length, v around
    d.rectangle((0,0,63,31),fill=(238,240,243))
    for x in (8,23,40,52):d.line((x,0,x,31),fill=(200,205,212))
    d.rectangle((0,0,3,31),fill=(210,214,220))       # nose cone slightly gray
    d.rectangle((13,12,20,19),fill=(215,219,225))     # service hatch
    d.rectangle((56,0,63,31),fill=(214,218,224))
    # wing rect (64,0,128,32)
    d.rectangle((64,0,127,31),fill=(240,242,245))
    d.line((66,0,66,31),fill=(190,196,204));d.line((112,0,112,31),fill=(205,210,217))
    d.rectangle((64,0,127,1),fill=(205,210,217));d.rectangle((64,30,127,31),fill=(205,210,217))
    cols=[(238,240,243),(196,201,208),(92,96,104),(22,23,26),(30,44,66),(140,145,152),(176,40,40)]
    for k,c in enumerate(cols):d.rectangle((k*8,48,k*8+7,55),fill=c)
    im.save(path,optimize=True)
if __name__=='__main__':
    out=sys.argv[1]
    for name,big in (('orlan_10',False),('orlan_30',True)):
        b,ps=build(big);P,N,U,I=finalize(b,ps)
        n=meshio.save(f'{out}/{name}.mesh',P,N,U,I,ps,(0.,0.));print(name,len(P),len(I),ps,n,P.min(0).round(1),P.max(0).round(1))
        texture(f'{out}/{name}.png',big)
