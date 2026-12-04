import numpy as np, struct
z=np.load('raw.npz');G=z['G'];P=z['P'].copy();N=z['N'];U=z['U']
# glb -> minecraft model space
S=0.30
P=P*np.array([-1,-1,1])*S
N=N*np.array([-1,-1,1])
P[:,:,1]+=1.3-P[:,:,1].max()   # lowest point (max y, y down) sits at +1.3 like the old model
# rotor index by position of centroid (front-right=0, front-left=1, rear-left=2, rear-right=3)
ridx={}
cen={}
for g in range(4):
    c=P[G==g].reshape(-1,3).mean(0); cen[g]=c
    fr = c[2]<0; left = c[0]>0
    ridx[g]= (0 if not left else 1) if fr else (2 if left else 3)
G2=G.copy()
for g in range(4): G2[G==g]=ridx[g]
G=G2
def decimate(P,N,U,h,uvh):
    V=P.reshape(-1,3);Nn=N.reshape(-1,3);UU=U.reshape(-1,2)
    key=np.concatenate([np.floor(V/h),np.floor(UU/uvh)],1).astype(np.int64)
    _,inv=np.unique(key,axis=0,return_inverse=True); inv=inv.ravel()
    n=inv.max()+1
    cnt=np.bincount(inv,minlength=n).astype(float)[:,None]
    def avg(A):
        o=np.zeros((n,A.shape[1]));np.add.at(o,inv,A);return o/cnt
    vp,vn,vu=avg(V),avg(Nn),avg(UU)
    vn/=np.maximum(np.linalg.norm(vn,axis=1,keepdims=True),1e-9)
    t=inv.reshape(-1,3)
    ok=(t[:,0]!=t[:,1])&(t[:,1]!=t[:,2])&(t[:,0]!=t[:,2])
    t=t[ok]
    # dedupe identical triangles
    s=np.sort(t,1);_,u=np.unique(s,axis=0,return_index=True);t=t[np.sort(u)]
    return vp,vn,vu,t
def fit(sel,target,h0,uvh):
    lo,hi=0.005,2.0
    best=None
    for _ in range(14):
        h=(lo*hi)**0.5
        r=decimate(P[sel],N[sel],U[sel],h,uvh)
        if len(r[3])>target: lo=h
        else: hi=h; best=r
    return best
parts=[]
body=fit(G==-1,7000,0.1,0.02); parts.append(body)
for g in range(4): parts.append(fit(G==g,450,0.1,0.05))
print('tris',[len(p[3]) for p in parts])
vp=[];vn=[];vu=[];tt=[];base=0
for p in parts:
    vp.append(p[0]);vn.append(p[1]);vu.append(p[2]);tt.append(p[3]+base);base+=len(p[0])
vp=np.concatenate(vp);vn=np.concatenate(vn);vu=np.concatenate(vu);tt=np.concatenate(tt)
assert len(vp)<65536,len(vp)
vu=vu.copy()  # glTF uv origin top-left already == minecraft
cx=[];cz=[]
for k in range(1,5):
    pv=np.unique(parts[k][3].ravel()); q=parts[k][0][pv]
    cx.append(float((q[:,0].min()+q[:,0].max())/2));cz.append(float((q[:,2].min()+q[:,2].max())/2))
print('centers',cx,cz,'verts',len(vp),'bounds',vp.min(0),vp.max(0))
cnts=[len(p[3]) for p in parts]
out=bytearray()
out+=struct.pack('<iiiiiiii',0x32534D41,len(vp),len(tt),cnts[0],cnts[1],cnts[2],cnts[3],cnts[4])
out+=struct.pack('<4f4f',*cx,*cz)
out+=vp.astype('<f4').tobytes()
out+=np.clip(np.round(vn*127),-127,127).astype(np.int8).tobytes()
out+=vu.astype('<f4').tobytes()
out+=tt.astype('<u2').tobytes()
open('fpv_scout.mesh','wb').write(out);print('bytes',len(out))
