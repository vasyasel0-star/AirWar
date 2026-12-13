"""FPV-7 mesh fix: removes the rear antennas, replaces the flat navy 'lens' with a modelled multi-ring lens
(texture patch is drawn by enhance_fpv7_texture.py at atlas px 100,536 size 96). usage: build_fpv7_mesh.py in.mesh out.mesh"""
import sys,struct; sys.path.insert(0,'tools')
import meshio, numpy as np
m,P,N,U,I,ps,ex=meshio.load(sys.argv[1])
re=ex['re'];cx=ex['cx'];cz=ex['cz']
body=I[:ps]; rot=I[ps:]
key={};ids=np.zeros(len(P),int)
for i,p in enumerate(P): ids[i]=key.setdefault(tuple(np.round(p,3)),len(key))
par=list(range(len(key)))
def f(a):
    while par[a]!=a: par[a]=par[par[a]]; a=par[a]
    return a
for t in body:
    a,b,c=[ids[v] for v in t]; par[f(a)]=f(b); par[f(b)]=f(c)
comp={}
for ti,t in enumerate(body): comp.setdefault(f(ids[t[0]]),[]).append(ti)
uvm=U[body].mean(1)
drop=set()
for c,tl in comp.items():
    vs=np.unique(body[tl].ravel()); lo=P[vs].min(0)
    if (len(tl)==24 and lo[2]>3.5 and abs(lo[1]+1.6)<0.3) or (len(tl)==88 and lo[1]<-4 and lo[2]>3): drop.update(tl)
keep=[t for t in range(len(body)) if t not in drop and uvm[t][1]<=0.80]   # also drops the 120 navy lens triangles
print('removed',len(body)-len(keep),'triangles')
nb=body[keep]
L=np.array([0.0,-1.1,0.0]); R0=0.42; seg=28
verts=[];nors=[];uvs=[];tris=[]
PX0,PY0=100,536
def add(p,n,uv): verts.append(p);nors.append(n/np.linalg.norm(n));uvs.append(uv);return len(verts)-1
zb=-5.30; zr=-5.95
metal=((PX0+3)/512.0,(PY0+3)/640.0)
ang=np.linspace(0,2*np.pi,seg,endpoint=False)
for i in range(seg):
    a0,a1=ang[i],ang[(i+1)%seg]
    ix=[add(np.array([L[0]+R0*np.cos(a),L[1]+R0*np.sin(a),z]),np.array([np.cos(a),np.sin(a),0.0]),metal) for a,z in [(a0,zb),(a1,zb),(a1,zr),(a0,zr)]]
    tris+=[(ix[0],ix[1],ix[2]),(ix[0],ix[2],ix[3])]
rings=[(0.42,zr,0.0),(0.31,zr,0.0),(0.30,zr+0.03,0.25),(0.20,zr-0.02,0.55),(0.10,zr-0.05,0.8),(0.0,zr-0.065,1.0)]
idx=[]
for r,z,tilt in rings:
    idx.append([add(np.array([L[0]+r*np.cos(a),L[1]+r*np.sin(a),z]),np.array([r*np.cos(a)/R0*tilt,r*np.sin(a)/R0*tilt,-1.0]),
                    ((PX0+48+r*np.cos(a)/R0*46)/512.0,(PY0+48+r*np.sin(a)/R0*46)/640.0)) for a in ang])
for k in range(len(rings)-1):
    for i in range(seg):
        a,b=idx[k][i],idx[k][(i+1)%seg];c,d=idx[k+1][(i+1)%seg],idx[k+1][i]
        tris+=[(a,b,c),(a,c,d)]
V=np.array(verts);NN=np.array(nors);UU=np.array(uvs);T=np.array(tris)
cr=np.cross(V[T[:,1]]-V[T[:,0]],V[T[:,2]]-V[T[:,0]]);dd=(cr*(NN[T[:,0]]+NN[T[:,1]]+NN[T[:,2]])).sum(1)
if (dd>0).mean()<.5: T=T[:,[0,2,1]]
off=len(P)
P2=np.vstack([P,V]);N2=np.vstack([N,NN]);U2=np.vstack([U,UU]);body2=np.vstack([nb,T+off])
I2=np.vstack([body2,rot])
used=np.unique(I2.ravel());remap=np.full(len(P2),-1);remap[used]=np.arange(len(used))
P2,N2,U2=P2[used],N2[used],U2[used];I2=remap[I2]
out=struct.pack('<4sIII',b'AMS2',len(P2),len(I2),len(body2))+struct.pack('<4i',*re)+struct.pack('<4f',*cx)+struct.pack('<4f',*cz)
out+=P2.astype('<f4').tobytes()+np.clip(np.round(N2*127),-127,127).astype('i1').tobytes()+U2.astype('<f4').tobytes()+I2.astype('<u2').tobytes()
open(sys.argv[2],'wb').write(out);print('verts',len(P2),'tris',len(I2),'body',len(body2),'rotors',re)
