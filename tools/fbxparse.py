import struct, zlib, sys
import numpy as np

class Node:
    def __init__(s, name): s.name=name; s.props=[]; s.children=[]
    def find(s, n): return [c for c in s.children if c.name==n]

def read_prop(f):
    t = f.read(1).decode()
    if t=='Y': return struct.unpack('<h', f.read(2))[0]
    if t=='C': return f.read(1)!=b'\0'
    if t=='I': return struct.unpack('<i', f.read(4))[0]
    if t=='F': return struct.unpack('<f', f.read(4))[0]
    if t=='D': return struct.unpack('<d', f.read(8))[0]
    if t=='L': return struct.unpack('<q', f.read(8))[0]
    if t in 'fdlib':
        n, enc, clen = struct.unpack('<III', f.read(12))
        raw = f.read(clen)
        if enc: raw = zlib.decompress(raw)
        dt = {'f':'<f4','d':'<f8','l':'<i8','i':'<i4','b':'u1'}[t]
        return np.frombuffer(raw, dtype=dt)[:n]
    if t=='S':
        n = struct.unpack('<I', f.read(4))[0]; return f.read(n)
    if t=='R':
        n = struct.unpack('<I', f.read(4))[0]; return f.read(n)
    raise ValueError(t)

def read_node(f, ver):
    if ver>=7500:
        end, nprops, plen = struct.unpack('<QQQ', f.read(24))
    else:
        end, nprops, plen = struct.unpack('<III', f.read(12))
    nl = f.read(1)[0]
    if end==0: return None
    n = Node(f.read(nl).decode())
    for _ in range(nprops): n.props.append(read_prop(f))
    while f.tell() < end:
        c = read_node(f, ver)
        if c is None: break
        n.children.append(c)
    f.seek(end)
    return n

def parse(path):
    import io
    data = open(path,'rb').read()
    f = io.BytesIO(data)
    f.seek(23); ver = struct.unpack('<I', f.read(4))[0]
    top = Node('root')
    while True:
        n = read_node(f, ver)
        if n is None: break
        top.children.append(n)
        if f.tell() >= len(data)-200 and False: break
    return top, ver

if __name__=='__main__':
    top, ver = parse(sys.argv[1])
    print('version', ver)
    def dump(n, d=0, maxd=3):
        pr = []
        for p in n.props[:3]:
            if isinstance(p, np.ndarray): pr.append(f'arr{p.shape}')
            elif isinstance(p, bytes): pr.append(p[:40])
            else: pr.append(p)
        print('  '*d + n.name, pr)
        if d<maxd:
            for c in n.children: dump(c, d+1, maxd)
    for c in top.children:
        if c.name in ('Objects',): dump(c,0,2)
