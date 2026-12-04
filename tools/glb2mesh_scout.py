import json,struct,sys,numpy as np
from PIL import Image
import io
d=open('/home/claude/dji/source/DJI-Mavic_3.glb','rb').read()
jl=struct.unpack('<I',d[12:16])[0]
j=json.loads(d[20:20+jl])
off=20+jl+8
binc=d[off:]
def acc(i):
    a=j['accessors'][i]; bv=j['bufferViews'][a['bufferView']]
    n={'SCALAR':1,'VEC2':2,'VEC3':3,'VEC4':4}[a['type']]
    ct={5126:'<f4',5123:'<u2',5125:'<u4',5121:'u1'}[a['componentType']]
    o=bv.get('byteOffset',0)+a.get('byteOffset',0)
    arr=np.frombuffer(binc,dtype=ct,count=a['count']*n,offset=o).reshape(-1,n) if bv.get('byteStride') in (None,0,n*np.dtype(ct).itemsize) else None
    return arr
def qmat(q,t,s):
    x,y,z,w=q
    R=np.array([[1-2*(y*y+z*z),2*(x*y-z*w),2*(x*z+y*w)],[2*(x*y+z*w),1-2*(x*x+z*z),2*(y*z-x*w)],[2*(x*z-y*w),2*(y*z+x*w),1-2*(x*x+y*y)]])
    M=np.eye(4); M[:3,:3]=R*np.array(s); M[:3,3]=t; return M
def local(n):
    if 'matrix' in n: return np.array(n['matrix']).reshape(4,4).T
    return qmat(n.get('rotation',[0,0,0,1]),n.get('translation',[0,0,0]),n.get('scale',[1,1,1]))
ROT={39:0,61:1,83:2,105:3}  # RR, LF, LR, RF
out=[] # (group, P(3x3), N, UV)
def walk(i,M,grp):
    n=j['nodes'][i]; M=M@local(n)
    if i in ROT: grp=ROT[i]
    if 'mesh' in n and n['name']!='JT_glass' and n['name']!='black':
        for p in j['meshes'][n['mesh']]['primitives']:
            if p.get('material')==1: continue
            P=acc(p['attributes']['POSITION']).astype(float); N=acc(p['attributes']['NORMAL']).astype(float); U=acc(p['attributes']['TEXCOORD_0']).astype(float)
            I=acc(p['indices']).ravel().astype(int)
            Pw=(M[:3,:3]@P.T).T+M[:3,3]
            Nw=(np.linalg.inv(M[:3,:3]).T@N.T).T
            Nw/=np.maximum(np.linalg.norm(Nw,axis=1,keepdims=True),1e-9)
            tri=I.reshape(-1,3)
            if np.linalg.det(M[:3,:3])<0: tri=tri[:,::-1]
            out.append((grp,Pw[tri],Nw[tri],U[tri]))
    for c in n.get('children',[]): walk(c,M,grp)
walk(0,np.eye(4),-1)
print('groups',[(g,len(p)) for g,p,_,_ in out][:5], 'total tris',sum(len(p) for _,p,_,_ in out))
G=np.concatenate([np.full(len(p),g) for g,p,_,_ in out])
P=np.concatenate([p for _,p,_,_ in out]);N=np.concatenate([n for _,_,n,_ in out]);U=np.concatenate([u for _,_,_,u in out])
print('bounds',P.reshape(-1,3).min(0),P.reshape(-1,3).max(0))
np.savez('raw.npz',G=G,P=P,N=N,U=U)
