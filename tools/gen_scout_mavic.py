"""FPV scout = Mavic-3-style folding camera quadcopter (swept forward arms, under-nose 3-axis gimbal, side fisheye sensors). Fully procedural, our own geometry and our own painted texture
(no third-party model data). Output: AMS2 mesh (see MeshModel.java: body tris, then rotor0..3 groups spun around
their hub) + 512x512 palette texture. Model space: 16px=1 block, +y down, nose -z, feet at y=+1.3.
Camera mount (DroneLayers.cameraMount FPV_SCOUT) = (0, 0.77, -2.96): the main lens."""
import numpy as np, math, struct, sys
from scipy.interpolate import PchipInterpolator
from PIL import Image, ImageDraw, ImageFont, ImageFilter

TEX=512
# ---------------------------------------------------------------- atlas layout
TOP=(0,0,176,448); BOT=(184,0,360,448)
LENS=(368,200,496,328)
SW={}  # swatch name -> (x0,y0,c0,c1)
names=[('graphite',(88,91,96),(66,68,73)),('dark',(56,58,62),(40,41,45)),('black',(26,27,30),(14,15,17)),
       ('gray',(124,127,132),(96,99,104)),('lgray',(160,163,168),(128,131,136)),('orange',(226,116,28),(194,92,18)),
       ('rubber',(40,40,43),(24,24,26)),('prop',(46,48,52),(70,72,77)),('hub',(100,103,108),(68,70,75)),
       ('motor',(92,95,100),(58,60,65)),('metal',(176,178,183),(104,106,110)),('glass',(18,24,40),(6,8,16))]
for i,(n,c0,c1) in enumerate(names):
    SW[n]=(368+(i%5)*26,8+(i//5)*26,c0,c1)
def sw(name,t=0.5):
    x0,y0,_,_=SW[name]; t=min(max(t,0),1)
    return ((x0+12)/TEX,(y0+2+t*19)/TEX)
def uv_top(p):
    x,z=p[0],p[2]
    return ((4+(x+4.4)/8.8*168)/TEX,(4+(11.2-z)/22.4*440)/TEX)
def uv_bot(p):
    x,z=p[0],p[2]
    return ((BOT[0]+4+(x+4.4)/8.8*168)/TEX,(4+(11.2-z)/22.4*440)/TEX)
def uv_lens(lx,ly,r):  # lx,ly in lens-local coords, r radius
    return ((LENS[0]+64+lx/r*60)/TEX,(LENS[1]+64-ly/r*60)/TEX)

# ---------------------------------------------------------------- mesh builder
class Mesh:
    def __init__(s): s.P=[];s.N=[];s.UV=[];s.T=[]
    def add(s,P,N,UV,T):
        b=len(s.P); s.P+=list(P); s.N+=list(N); s.UV+=list(UV); s.T+=[(a+b,c+b,d+b) for a,c,d in T]
def sg(x,e): return math.copysign(abs(x)**e,x)
def surf(m,f,nu,nv,uvf,center=None,closed_v=True,fixed_n=None):
    eps=2e-3
    P=[];N=[];UV=[]
    for i in range(nu+1):
        for j in range(nv+1):
            u=i/nu;v=j/nv
            p=np.array(f(u,v),float)
            uc=min(max(u,eps*2),1-eps*2)
            du=np.array(f(min(uc+eps,1),v))-np.array(f(max(uc-eps,0),v))
            dv=np.array(f(uc,(v+eps)))-np.array(f(uc,(v-eps)))
            n=np.cross(du,dv)
            ln=np.linalg.norm(n)
            n=n/ln if ln>1e-12 else np.array([0,1.,0])
            P.append(p);N.append(n);UV.append(uvf(p,u,v))
    if fixed_n is not None: N=[np.array(fixed_n,float)]*len(P)
    elif center is not None:
        c=np.array(center,float)
        s=sum(np.dot(n,p-c) for p,n in zip(P,N))
        if s<0: N=[-n for n in N]
    T=[]
    W=nv+1
    for i in range(nu):
        for j in range(nv):
            a=i*W+j;b=(i+1)*W+j;c=i*W+j+1;d=(i+1)*W+j+1
            T+=[(a,b,c),(c,b,d)]
    # orient triangles to match normals
    T2=[]
    for a,b,c in T:
        cr=np.cross(P[b]-P[a],P[c]-P[a])
        if np.linalg.norm(cr)<1e-14: continue
        nn=N[a]+N[b]+N[c]
        T2.append((a,b,c) if np.dot(cr,nn)>=0 else (a,c,b))
    m.add(P,N,UV,T2)
def frame(d,up=(0,1,0)):
    d=np.array(d,float);d/=np.linalg.norm(d);up=np.array(up,float)
    if abs(np.dot(d,up))>0.95: up=np.array([1.,0,0])
    s=np.cross(up,d);s/=np.linalg.norm(s);u=np.cross(d,s)
    return s,u,d
def tube(m,p0,p1,sec,nl,ns,uvf,center=None,up=(0,1,0),caps=True,capuv=None):
    p0=np.array(p0,float);p1=np.array(p1,float);s,u,d=frame(p1-p0,up)
    def f(t,v):
        a,b,n=sec(t);ph=2*math.pi*v;c=math.cos(ph);sn=math.sin(ph);e=2/n
        return p0+(p1-p0)*t+s*a*sg(c,e)+u*b*sg(sn,e)
    cen=center if center is not None else (p0+p1)/2
    surf(m,f,nl,ns,uvf,center=cen)
    if caps:
        for t,sgn in ((0,-1),(1,1)):
            a,b,n=sec(t);e=2/n
            def g(r,v,t=t,a=a,b=b,e=e):
                ph=2*math.pi*v
                return p0+(p1-p0)*t+r*(s*a*sg(math.cos(ph),e)+u*b*sg(math.sin(ph),e))
            cuv=capuv or (lambda p,r,v,t=t:uvf(p,t,v))
            surf(m,g,1,ns,lambda p,r,v,t=t:(capuv(p) if capuv else uvf(p,t,v)),fixed_n=d*sgn)
def cyl(m,base,top,r,ns,uvf,r1=None,up=(0,1,0),capuv=None):
    r1=r if r1 is None else r1
    tube(m,base,top,lambda t:(r+(r1-r)*t,r+(r1-r)*t,2),1,ns,uvf,up=up,capuv=capuv)
def rbox(m,c,size,n,uvf,nu=10,nv=16):
    c=np.array(c,float);a,b,d=[x/2 for x in size];e=2/n
    def f(u,v):
        th=-math.pi/2+math.pi*u;ph=2*math.pi*v
        ct=math.cos(th);st=math.sin(th)
        return c+np.array([a*sg(ct,e)*sg(math.cos(ph),e),b*sg(st,e),d*sg(ct,e)*sg(math.sin(ph),e)])
    surf(m,f,nu,nv,uvf,center=c)

# ---------------------------------------------------------------- body
Z_=[-11.0,-10.7,-10.0,-9.0,-6.0,0.0,3.0,5.0,7.0,9.0,10.0,10.6,11.0]
HW=[1.5,2.7,3.55,3.9,4.0,3.95,3.85,3.7,3.45,3.3,3.1,2.7,1.7]
YT=[1.1,2.1,3.1,3.6,3.9,3.95,3.9,3.8,3.7,3.6,3.35,3.0,2.3]
YB=[-0.7,-1.5,-2.2,-2.5,-2.75,-2.8,-2.7,-1.9,-0.2,0.6,0.9,1.1,1.5]
ST=np.array([[z,h,(t+b_)/2,(t-b_)/2,3] for z,h,t,b_ in zip(Z_,HW,YT,YB)])  # z, hw, centre y, half height, n
fz=[PchipInterpolator(ST[:,0],ST[:,k]) for k in (1,2,3,4)]
def body_surface(half):
    def f(u,v):
        z=ST[0,0]+(ST[-1,0]-ST[0,0])*u
        hw,cy,hh,n=[float(g(z)) for g in fz]
        ph=math.pi*v+(0 if half==0 else math.pi);e=2/n
        c=math.cos(ph);s=math.sin(ph)
        return np.array([hw*sg(c,e),cy+hh*sg(s,e),z])
    return f
def uv_top_s(p,u,v): return uv_top(p)
def uv_bot_s(p,u,v): return uv_bot(p)

def glass(m,c,d,r):
    s_,u_,dn=frame(d);c=np.array(c,float)
    def f(rr,v):
        ph=2*math.pi*v
        return c+rr*r*(s_*math.cos(ph)+u_*math.sin(ph))
    surf(m,f,1,16,lambda p,rr,v:uv_lens(rr*r*math.cos(2*math.pi*v),rr*r*math.sin(2*math.pi*v),r),fixed_n=dn)

GZ=8.0;GY=-3.3
LENS_POS=(0.0,GY-0.55,GZ+2.52)   # main (wide) lens front surface, builder coords
AXIS={0:46.6,1:133.4,2:71.6,3:108.4}  # blade axis angles (deg) per rotor, from top-view reference

def build():
    G={'body':Mesh()}
    for i in range(4): G[f'r{i}']=Mesh()
    B=G['body']
    surf(B,body_surface(0),30,14,uv_top_s,center=(0,0,0))
    surf(B,body_surface(1),30,14,uv_bot_s,center=(0,0,0))
    for ue,nz in ((0.0,-1.0),(1.0,1.0)):
        def capf(r,v,ue=ue):
            z=ST[0,0]+(ST[-1,0]-ST[0,0])*ue
            hw,cy,hh,n=[float(g(z)) for g in fz];e=2/n;ph=2*math.pi*v;c=math.cos(ph);sn=math.sin(ph)
            return np.array([r*hw*sg(c,e),cy+r*hh*sg(sn,e),z])
        surf(B,capf,1,24,lambda p,r,v:uv_top(p),fixed_n=(0,0,nz))
    # ---- side fisheye sensors on the nose
    for sx in (-1,1):
        d=np.array([sx*0.72,0.0,0.69]);d/=np.linalg.norm(d)
        c=np.array([sx*2.55,2.1,8.9])
        tube(B,c-d*0.5,c+d*0.22,lambda t:(1.65,1.65,2),1,18,lambda p,u,v:sw('black',u),up=(0,1,0),capuv=lambda p:sw('black',0.5))
        glass(B,c+d*0.23,d,1.3)
    # ---- 3-axis gimbal under the nose
    cyl(B,(0,0.7,GZ-0.3),(0,GY+1.4,GZ-0.3),1.3,14,lambda p,u,v:sw('black',u),capuv=lambda p:sw('black',0.5))
    rbox(B,(0,GY,GZ),(4.4,3.9,4.0),4.5,lambda p,u,v:sw('black',u),nu=10,nv=18)
    for sx in (-1,1):   # roll motors on both sides
        cyl(B,(sx*1.9,GY+0.1,GZ-0.5),(sx*3.1,GY+0.1,GZ-0.5),1.5,16,lambda p,u,v:sw('dark',u),capuv=lambda p:sw('motor',0.5))
    rbox(B,(0,GY-0.1,GZ+2.0),(3.7,3.3,0.5),4.0,lambda p,u,v:sw('dark',u),nu=4,nv=10)       # lens bezel
    rbox(B,(0,GY+0.9,GZ+2.3),(2.7,0.85,0.16),3.0,lambda p,u,v:sw('glass',u),nu=3,nv=8)     # tele window
    cyl(B,(0,GY-0.55,GZ+2.2),(0,GY-0.55,GZ+2.5),1.05,16,lambda p,u,v:sw('black',u),up=(0,1,0),capuv=lambda p:sw('black',0.5))
    glass(B,(0,GY-0.55,GZ+2.52),(0,0,1),0.9)
    # ---- arms, motors, legs, rotors
    HUB={}
    spec={0:(-1,True),1:(1,True),2:(1,False),3:(-1,False)}
    for k,(sx,front) in spec.items():
        if front:
            p0=np.array([sx*3.3,-0.9,5.8]);mc=np.array([sx*13.4,-3.4,18.2])
        else:
            p0=np.array([sx*3.8,-0.9,-3.4]);mc=np.array([sx*17.0,-1.6,-7.4])
        tube(B,p0,mc,lambda t:(1.2-0.45*t,0.78-0.22*t,3),5,10,lambda p,u,v:sw('graphite',1-u),up=(0,1,0))
        cyl(B,p0+np.array([0,-0.7,0]),p0+np.array([0,0.7,0]),1.45,12,lambda p,u,v:sw('gray',u),capuv=lambda p:sw('dark',0.5))
        # motor (black can with grooves)
        mb=mc+np.array([0,-1.5,0]);mt=mc+np.array([0,1.1,0])
        cyl(B,mb,mt,1.3,16,lambda p,u,v:sw('black',u),capuv=lambda p:sw('motor',0.5))
        for yy in (-0.9,-0.2,0.5):
            cyl(B,mc+np.array([0,yy,0]),mc+np.array([0,yy+0.14,0]),1.36,16,lambda p,u,v:sw('dark',0.5),capuv=lambda p:sw('dark',0.5))
        # landing leg
        if front:
            top=mc+np.array([sx*0.5,-1.3,0.2]);foot=np.array([mc[0]+sx*3.0,-7.6,mc[2]+1.4]);lw=(0.95,0.8)
        else:
            top=mc+np.array([0,-1.3,0]);foot=np.array([mc[0]+sx*0.9,-6.4,mc[2]-0.5]);lw=(0.8,0.7)
        tube(B,top,foot,lambda t,lw=lw:(lw[0]-0.25*t,lw[1]-0.2*t,3),4,8,lambda p,u,v:sw('dark',u),up=(0,1,0))
        rbox(B,foot+np.array([0,-0.1,0.1]),(1.5,0.5,2.0 if front else 1.3),2.4,lambda p,u,v:sw('rubber',u),nu=4,nv=8)
        # rotor group
        hy=mt[1]+0.3
        HUB[k]=(mc[0],hy,mc[2])
        R=G[f'r{k}']
        cyl(R,(mc[0],hy,mc[2]),(mc[0],hy+0.75,mc[2]),1.3,16,lambda p,u,v:sw('hub',1-u),capuv=lambda p:sw('hub',0.3))
        tube(R,(mc[0],hy+0.7,mc[2]),(mc[0],hy+1.0,mc[2]),lambda t:(0.9*(1-0.25*t),0.9*(1-0.25*t),2),1,12,lambda p,u,v:sw('motor',1-u),caps=True,capuv=lambda p:sw('motor',0.2))
        ang0=math.radians(AXIS[k]);pos_spin=(k%2==0)
        for bl in (0,1):
            add_blade(R,(mc[0],hy+0.45,mc[2]),ang0+bl*math.pi,pos_spin)
    return G,HUB

RAD=12.6
def add_blade(m,hub,ang,pos_spin,ns=14,nc=3):
    hx,hy,hz=hub;ca,sa=math.cos(ang),math.sin(ang)
    lead=-1 if pos_spin else 1
    def chord(r): # slim neck, paddle widest ~70%, squared tip
        t=(r-1.0)/(RAD-1.0)
        if t<=0.7: return 1.0+1.7*math.sin(t/0.7*math.pi/2)**1.4
        return 2.7-1.35*((t-0.7)/0.3)**1.6
    def twist(r): t=(r-1.0)/(RAD-1.0); return math.radians(24-17*t)
    def sec(i,j):  # station i (0..ns), section point j around closed loop (0..2nc)
        t=i/ns; r=1.0+(RAD-1.0)*t**1.0
        w=max(chord(r),0.9); al=twist(r)
        k=j%(2*nc)
        if k<=nc: s=-0.5+k/nc; top=1   # upper surface leading->trailing
        else: s=0.5-(k-nc)/nc; top=-1
        zl=lead*(-s)*w   # lead edge at -0.5 side
        th=(0.20*(1-(2*(s+0.5)-1)**2)+0.03)*(1 if top>0 else -1)*0.5
        camber=0.06*(1-(2*(s+0.5)-1)**2)*(1 if True else 0)
        yy=-(zl*lead)*math.sin(al)
        yy+=th+camber-0.012*r*r/11.6   # slight droop toward tip
        return np.array([hx+r*ca-zl*sa,hy+yy,hz+r*sa+zl*ca])
    P=[];N=[];UV=[];
    nj=2*nc
    pts=np.array([[sec(i,j) for j in range(nj+1)] for i in range(ns+1)])
    cen=np.array([hx+ (RAD*0.5)*ca,hy,hz+(RAD*0.5)*sa])
    def f(u,v):
        i=u*ns;j=v*nj
        i0=min(int(i),ns-1);j0=min(int(j),nj-1);fi=i-i0;fj=j-j0
        a=pts[i0,j0]*(1-fj)+pts[i0,j0+1]*fj;b=pts[i0+1,j0]*(1-fj)+pts[i0+1,j0+1]*fj
        return a*(1-fi)+b*fi
    def uvf(p,u,v): return sw('prop',u**0.8)
    # build directly on grid (no finite diff) with flat-ish normals
    base=0;Pl=[];Nl=[];Ul=[]
    W=nj+1
    for i in range(ns+1):
        for j in range(nj+1):
            Pl.append(pts[i,j]);Ul.append(sw('prop',i/ns))
            # normal: avg of neighbours cross
            a=pts[min(i+1,ns),j]-pts[max(i-1,0),j];b=pts[i,min(j+1,nj)]-pts[i,max(j-1,0)]
            n=np.cross(a,b);ln=np.linalg.norm(n);Nl.append(n/ln if ln>1e-12 else np.array([0,1.,0]))
    # closed loop j=0 == j=nj? sec(i,0) leading, sec(i,nj)=k%nj=0 -> same point
    c=cen
    T=[]
    for i in range(ns):
        for j in range(nj):
            a=i*W+j;b=(i+1)*W+j;c2=i*W+j+1;d=(i+1)*W+j+1
            T+=[(a,b,c2),(c2,b,d)]
    # orient: normals outward from blade mid-surface (compare to vector from section centre)
    for idx,(p,n) in enumerate(zip(Pl,Nl)):
        i=idx//W
        sc=np.mean([pts[i,jj] for jj in range(nj)],axis=0)
        if np.dot(n,p-sc)<0: Nl[idx]=-n
    T2=[]
    for a,b,c2 in T:
        cr=np.cross(Pl[b]-Pl[a],Pl[c2]-Pl[a]);nn=Nl[a]+Nl[b]+Nl[c2]
        T2.append((a,b,c2) if np.dot(cr,nn)>=0 else (a,c2,b))
    m.add(Pl,Nl,Ul,T2)
    # tip cap
    i=ns;ring=[pts[i,j] for j in range(nj)]
    cc=np.mean(ring,axis=0);dd=pts[ns,0]-pts[ns-1,0];dd/=np.linalg.norm(dd)
    Pc=[cc]+ring;Nc=[dd]*len(Pc);Uc=[sw('prop',1.0)]*len(Pc)
    Tc=[]
    for j in range(nj):
        a,b=1+j,1+(j+1)%nj
        cr=np.cross(Pc[a]-Pc[0],Pc[b]-Pc[0]);Tc.append((0,a,b) if np.dot(cr,dd)>=0 else (0,b,a))
    m.add(Pc,Nc,Uc,Tc)

# ---------------------------------------------------------------- texture
def RR(d,box,**kw):
    x0,y0,x1,y1=box;d.rounded_rectangle((min(x0,x1),min(y0,y1),max(x0,x1),max(y0,y1)),**kw)
def paint():
    im=Image.new('RGB',(TEX,TEX),(24,25,28));d=ImageDraw.Draw(im)
    def X(x): return 4+(x+4.4)/8.8*168
    def Zp(z): return 4+(11.2-z)/22.4*440
    # TOP shell
    d.rectangle(TOP,fill=(56,58,62))
    for px in range(4,172):
        x=(px-4)/168*8.8-4.4;k=1-min(abs(x)/4.0,1)**2.2
        c=int(60+26*k)
        d.line([(px,0),(px,447)],fill=(c,c+1,c+4))
    # edge margin dark again
    d.rectangle((0,0,175,3),fill=(54,56,60));d.rectangle((0,444,175,447),fill=(54,56,60))
    seam=(26,27,30);hi=(78,80,86)
    for z in (4.6,-5.2,9.0,-9.6):
        d.line([(X(-3.6),Zp(z)),(X(3.6),Zp(z))],fill=seam,width=2)
    RR(d,(X(-2.7),Zp(-4.9),X(2.7),Zp(4.3)),radius=14,outline=seam,width=2)
    RR(d,(X(-2.5),Zp(-4.7),X(2.5),Zp(4.1)),radius=12,outline=(56,58,63),width=1)
    # rear vent slit field
    RR(d,(X(-2.4),Zp(-8.2),X(2.4),Zp(-9.6)),radius=3,fill=(18,19,22))
    for k in range(14):
        zz=-8.35-k*0.09
        d.line([(X(-2.3),Zp(zz)),(X(2.3),Zp(zz))],fill=(52,54,58),width=1)
    # nose grille between the fisheye sensors
    RR(d,(X(-1.3),Zp(10.3),X(1.3),Zp(9.0)),radius=3,fill=(16,17,20))
    for k in range(9):
        xx=-1.1+k*0.275
        d.line([(X(xx),Zp(10.2)),(X(xx),Zp(9.1))],fill=(60,62,67),width=1)
    # sloped shoulder seams
    for sx in (-1,1):
        d.line([(X(sx*3.3),Zp(8.0)),(X(sx*3.55),Zp(-6.0))],fill=seam,width=1)
    # BOTTOM
    d.rectangle(BOT,fill=(26,27,30))
    for px in range(BOT[0]+4,BOT[0]+172):
        x=(px-BOT[0]-4)/168*8.8-4.4;k=1-min(abs(x)/4.0,1)**2.2
        c=int(34+18*k);d.line([(px,0),(px,447)],fill=(c,c+1,c+3))
    def XB(x): return BOT[0]+X(x)
    for z in (3.0,-4.0,-8.0): d.line([(XB(-3.4),Zp(z)),(XB(3.4),Zp(z))],fill=(14,14,16),width=2)
    RR(d,(XB(-2.4),Zp(2.4),XB(2.4),Zp(-3.5)),radius=10,outline=(14,14,16),width=2)
    for z in (6.0,-6.2):
        for x in (-1.5,1.5):
            RR(d,(XB(x)-9,Zp(z)-6,XB(x)+9,Zp(z)+6),radius=4,fill=(8,9,12),outline=(40,44,56))
            d.ellipse((XB(x)-2,Zp(z)-2,XB(x)+2,Zp(z)+2),fill=(70,90,130))
    for k in range(5):
        d.line([(XB(-1.5),Zp(-1.2-k*0.5)),(XB(1.5),Zp(-1.2-k*0.5))],fill=(12,12,14),width=2)
    # swatches
    for n,(x0,y0,c0,c1) in SW.items():
        for yy in range(24):
            t=yy/23;c=tuple(int(c0[k]+(c1[k]-c0[k])*t) for k in range(3))
            if n=='prop' and yy>=21: c=(226,116,28)
            d.line([(x0,y0+yy),(x0+23,y0+yy)],fill=c)
    # lens
    lx,ly=LENS[0],LENS[1];c=64
    d.rectangle((lx,ly,lx+127,ly+127),fill=(14,15,18))
    for r,col in ((62,(26,27,30)),(57,(122,125,132)),(51,(40,42,46)),(46,(14,14,18))):
        d.ellipse((lx+c-r,ly+c-r,lx+c+r,ly+c+r),fill=col)
    for r in range(44,0,-1):
        t=r/44;col=(int(10+14*t),int(14+16*t+8*math.sin(t*9)),int(26+30*t+14*math.sin(t*7)))
        d.ellipse((lx+c-r,ly+c-r,lx+c+r,ly+c+r),fill=col)
    d.ellipse((lx+c-26,ly+c-30,lx+c-8,ly+c-14),fill=(70,100,150))
    d.ellipse((lx+c+8,ly+c+10,lx+c+16,ly+c+18),fill=(120,70,140))
    d.ellipse((lx+c-18,ly+c-24,lx+c-12,ly+c-18),fill=(220,230,245))
    d.arc((lx+c-34,ly+c-34,lx+c+34,ly+c+34),200,300,fill=(90,150,120),width=2)
    return im

# ---------------------------------------------------------------- export
def export(G,HUB,out_mesh,out_png,S=0.24):
    # builder -> minecraft: (x,-y,-z)*S, feet at +1.3, bbox z centre -0.67
    allP=np.concatenate([np.array(G[k].P) for k in G])
    ymin=allP[:,1].min();zc=(allP[:,2].min()+allP[:,2].max())/2
    def tp(p): return np.array([p[0]*S,-(p[1]-ymin)*S+1.3,-(p[2]-zc)*S-0.67])
    def tn(n): return np.array([n[0],-n[1],-n[2]])
    P=[];N=[];U=[];T=[];counts=[];base=0
    for k in G:
        m=G[k];P+= [tp(p) for p in m.P];N+=[tn(n) for n in m.N];U+=m.UV
        T+=[(a+base,b+base,c+base) for a,b,c in m.T];counts.append(len(m.T));base+=len(m.P)
    P=np.array(P,'<f4');N=np.array(N);U=np.array(U,'<f4');T=np.array(T,'<u2')
    assert len(P)<65535
    # rotor centres in mc coords, group order rot0..3
    cx=[tp(HUB[k])[0] for k in range(4)];cz=[tp(HUB[k])[2] for k in range(4)]
    out=struct.pack('<8i',0x32534D41,len(P),len(T),counts[0],counts[1],counts[2],counts[3],counts[4])
    out+=struct.pack('<4f4f',*cx,*cz)
    out+=P.tobytes()+np.clip(np.round(N*127),-127,127).astype(np.int8).tobytes()+U.tobytes()+T.tobytes()
    open(out_mesh,'wb').write(out)
    print('LENS front mc',tp(np.array(LENS_POS)).round(3),'-> camera mount = x,y-0.10,z+0.86 =',(tp(np.array(LENS_POS))+np.array([0,-0.10,0.86])).round(2))
    print('mesh bytes',len(out),'verts',len(P),'tris',len(T),'counts',counts,'bounds',P.min(0).round(2),P.max(0).round(2))
    return dict(cx=cx,cz=cz,ymin=ymin,zc=zc,S=S,tp=tp)

if __name__=='__main__':
    # usage: python3 tools/gen_scout_mavic.py   (needs numpy, scipy, Pillow). Writes mesh + texture into both versions.
    import os
    root=os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    G,HUB=build()
    im=paint().quantize(colors=96,method=Image.Quantize.MEDIANCUT,dither=Image.Dither.NONE).convert('RGB')
    for v in ('forge-1.20.1','neoforge-1.21.1'):
        res=os.path.join(root,v,'src/main/resources/assets/airwar')
        export(G,HUB,os.path.join(res,'meshes','fpv_scout.mesh'),None)
        im.save(os.path.join(res,'textures/entity/drone/fpv_scout.png'),optimize=True)
