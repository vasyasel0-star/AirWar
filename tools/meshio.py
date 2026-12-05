import struct,numpy as np
def load(path):
    d=open(path,'rb').read();m=d[:4];nv,t,ps=struct.unpack('<III',d[4:16]);off=16;extra={}
    if m==b'AMS2':
        extra['re']=struct.unpack('<4i',d[16:32]);extra['cx']=struct.unpack('<4f',d[32:48]);extra['cz']=struct.unpack('<4f',d[48:64]);off=64
    else:
        extra['pc']=struct.unpack('<2f',d[16:24]);off=24
    P=np.frombuffer(d[off:off+nv*12],'<f4').reshape(-1,3);o=off+nv*12
    N=np.frombuffer(d[o:o+nv*3],'i1').reshape(-1,3)/127.;o+=nv*3
    U=np.frombuffer(d[o:o+nv*8],'<f4').reshape(-1,2);o+=nv*8
    I=np.frombuffer(d[o:o+t*6],'<u2').reshape(-1,3)
    return m,P,N,U,I,ps,extra
def save(path,P,N,U,I,ps,pc=(0.,0.)):
    out=struct.pack('<4sIIIff',b'AMS3',len(P),len(I),ps,pc[0],pc[1])
    out+=P.astype('<f4').tobytes()+np.clip(np.round(N*127),-127,127).astype('i1').tobytes()+U.astype('<f4').tobytes()+I.astype('<u2').tobytes()
    open(path,'wb').write(out);return len(out)
