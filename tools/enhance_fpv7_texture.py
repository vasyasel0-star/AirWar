"""FPV-7 texture realism pass. Keeps the atlas layout / palette strip, adds detail by modulating the original pixels.
usage: python3 enhance_fpv7_texture.py in.png out.png"""
import sys, numpy as np
from PIL import Image, ImageFilter
rng = np.random.default_rng(7)
src = np.asarray(Image.open(sys.argv[1]).convert('RGBA')).astype(np.float32)
out = src.copy()

def noise(h, w, scale, amp=1.0):
    """smooth value noise 0..1 (bilinear upsample of random grid)"""
    gh, gw = max(2, h // scale + 2), max(2, w // scale + 2)
    g = rng.random((gh, gw)).astype(np.float32)
    im = Image.fromarray((g * 255).astype(np.uint8)).resize((w, h), Image.BICUBIC)
    return np.asarray(im).astype(np.float32) / 255.0

def fbm(h, w):
    return 0.5 * noise(h, w, 64) + 0.28 * noise(h, w, 24) + 0.14 * noise(h, w, 8) + 0.08 * noise(h, w, 3)

def scratches(h, w, n, length=40, strength=0.5):
    from PIL import ImageDraw
    im = Image.new('L', (w, h), 0); d = ImageDraw.Draw(im)
    for _ in range(n):
        x, y = rng.integers(0, w), rng.integers(0, h)
        a = rng.random() * 6.283; l = rng.integers(6, length)
        d.line((x, y, x + np.cos(a) * l, y + np.sin(a) * l), fill=int(120 + rng.random() * 135), width=1)
    return np.asarray(im.filter(ImageFilter.GaussianBlur(0.4))).astype(np.float32) / 255.0 * strength

def apply(q, y0, x0, size, fn):
    blk = out[y0:y0 + size, x0:x0 + size, :3]
    out[y0:y0 + size, x0:x0 + size, :3] = np.clip(fn(blk), 0, 255)

S = 256
# ---- Q1: winter camo paint (top-left): matte paint grain, chipped edges, dirt streaks
def paint_white(b):
    h, w = b.shape[:2]
    grain = (rng.random((h, w)) - 0.5) * 7
    dirt = fbm(h, w); dirt = (dirt - dirt.mean()) * 38
    streak = noise(h, w, 4); streak = np.asarray(Image.fromarray((streak * 255).astype(np.uint8)).resize((w // 8, h)).resize((w, h), Image.BICUBIC)).astype(np.float32) / 255
    streak = (streak - 0.5) * 16
    sc = scratches(h, w, 22, 22, 0.55)
    chip = (rng.random((h, w)) > 0.9996).astype(np.float32)
    chip = np.asarray(Image.fromarray((chip * 255).astype(np.uint8)).filter(ImageFilter.MaxFilter(3))).astype(np.float32) / 255
    k = (grain + dirt + streak)[..., None]
    r = b + k * np.array([1.0, 1.0, 1.05])
    r = r * (1 - 0.18 * sc[..., None]) - 22 * chip[..., None]       # dark chips show primer
    return r
apply(0, 0, 0, S, paint_white)

# ---- Q2: carbon fibre 2x2 twill, with clear-coat sheen variation
def carbon(b):
    h, w = b.shape[:2]
    yy, xx = np.mgrid[0:h, 0:w]
    t = 8                                          # tow width in px
    cu, cv = (xx // t), (yy // t)
    over = ((cu + cv) % 2 == 0)                   # plain weave cell: tow over/under
    fu = (xx % t) / t; fv = (yy % t) / t
    ridge_h = np.sin(fv * np.pi); ridge_v = np.sin(fu * np.pi)
    h_ = np.where(over, ridge_h, ridge_v * 0.85)
    fine = 0.5 + 0.5 * np.sin((np.where(over, xx, yy)) * 2.4)       # fibre filaments
    tex = 0.62 * h_ + 0.18 * fine
    sheen = fbm(h, w); sheen = (sheen - 0.5) * 26
    base = b.mean(axis=2, keepdims=True)
    r = base * 0.55 + (tex[..., None] - 0.5) * 38 + sheen[..., None] + 6
    r = r * np.array([0.98, 1.0, 1.04])
    return r
apply(0, 0, S, S, carbon)

# ---- Q3: black matte plastic / PCB shroud: injection-moulded grain, scuffs, slight blue spec
def plastic(b):
    h, w = b.shape[:2]
    grain = (rng.random((h, w)) - 0.5) * 9
    mott = (fbm(h, w) - 0.5) * 12
    sc = scratches(h, w, 35, 16, 0.5)
    r = b + (grain + mott)[..., None] + sc[..., None] * 22 * np.array([1.0, 1.0, 1.1])
    return r
apply(0, S, 0, S, plastic)

# ---- Q4: green camo + brushed aluminium block (local 128..256 x 128..256)
def green(b):
    h, w = b.shape[:2]
    grain = (rng.random((h, w)) - 0.5) * 9
    dust = (fbm(h, w) - 0.5) * 34
    mud = fbm(h, w); mud = np.clip((mud - 0.62) * 5, 0, 1)
    sc = scratches(h, w, 22, 18, 0.5)
    r = b + (grain + dust)[..., None] * np.array([0.9, 1.0, 0.8])
    r = r * (1 - 0.35 * mud[..., None]) + mud[..., None] * np.array([34, 26, 14])     # dried mud / dust
    r = r + sc[..., None] * 16
    return r
y0, x0 = S, S
apply(0, y0, x0, S, green)
# brushed aluminium (overwrites the flat grey)
h = w = 128
yy = np.arange(h)[:, None]; xx = np.arange(w)[None, :]
brush = np.asarray(Image.fromarray((rng.random((h, w)) * 255).astype(np.uint8)).resize((w, h // 1)).filter(ImageFilter.BoxBlur(0)))
line = rng.random((1, w)); line = np.repeat(line, h, 0)
line = np.asarray(Image.fromarray((line * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(0.6))).astype(np.float32) / 255
grad = np.linspace(-1, 1, h)[:, None]
metal = 178 + (line - 0.5) * 26 + grad * -10 + (rng.random((h, w)) - 0.5) * 5
metal = metal + scratches(h, w, 8, 14, 0.5) * 18
bb = out[y0 + 128:y0 + 256, x0 + 128:x0 + 256, :3]
tint = bb / max(bb.mean(), 1)
out[y0 + 128:y0 + 256, x0 + 128:x0 + 256, :3] = np.clip(metal[..., None] * np.array([0.97, 1.0, 1.03]), 0, 255)

# palette strip (y 512..528) stays untouched
out[512:, :, :] = src[512:, :, :]
# soften quadrant seams? no - UV islands sit inside quadrants.
Image.fromarray(np.clip(out, 0, 255).astype(np.uint8), 'RGBA').save(sys.argv[2], optimize=True)
print('ok', sys.argv[2])

# ---- camera lens patch (atlas px 100,536 size 96): metal barrel colour in the corner, ring, coated glass
def lens_patch():
    n=96; yy,xx=np.mgrid[0:n,0:n].astype(np.float32); dx=xx-47.5; dy=yy-47.5; r=np.hypot(dx,dy); a=np.arctan2(dy,dx)
    img=np.zeros((n,n,3),np.float32)
    img[:]=np.array([46,48,52])                                   # gunmetal (barrel UVs sample the corner)
    img+= (rng.random((n,n,1))-0.5)*8
    ring=(r<46)&(r>=33)
    br=0.5+0.5*np.sin(a*90)                                       # knurled focus ring
    img[ring]=(np.array([58,60,66])+br[ring,None]*14+(rng.random((ring.sum(),1))-0.5)*6)
    img[(r>=44)&(r<46)]=np.array([105,108,115])                   # bright chamfer
    img[(r>=33)&(r<34.5)]=np.array([14,14,16])                    # shadow gap to glass
    g=r<33
    t=np.clip(r/33,0,1)
    glass=np.zeros((n,n,3),np.float32)
    glass[...]=np.array([6,8,14])+ (t**2.2)[...,None]*np.array([34,14,52])      # purple/blue AR coating toward the rim
    for rr,col,w in [(10,(18,34,30),1.2),(17,(30,16,44),1.0),(23,(14,30,52),1.2),(28,(48,40,16),0.9)]:
        glass+= (np.exp(-((r-rr)/w)**2)[...,None])*np.array(col)             # inner lens-element reflections
    glass+= (np.exp(-(((xx-37)/5.0)**2+((yy-36)/4.0)**2))[...,None])*np.array([210,215,225])   # main highlight
    glass+= (np.exp(-(((xx-58)/3.0)**2+((yy-60)/2.2)**2))[...,None])*np.array([90,110,120])   # secondary
    glass+= (np.exp(-(r/6.0)**2)[...,None])*np.array([0,5,14])                  # iris glow
    img[g]=glass[g]
    return np.clip(img,0,255)
lp=lens_patch()
final=np.asarray(Image.open(sys.argv[2]).convert('RGBA')).copy()
final[536:632,100:196,:3]=lp.astype(np.uint8); final[536:632,100:196,3]=255
Image.fromarray(final,'RGBA').save(sys.argv[2],optimize=True)
print('lens patch added')
