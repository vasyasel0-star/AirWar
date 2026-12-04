"""Texture for Shahed129Model (512x512). Bands are selected by texOffs v in the model."""
import random, sys
from PIL import Image
random.seed(129)
W = H = 512
im = Image.new("RGBA", (W, H), (0, 0, 0, 255))
px = im.load()
BANDS = [  # (v0, v1, rgb)
    (0, 128, (34, 40, 46)),      # dark: tyres, sensor ball, prop, intake
    (128, 200, (50, 181, 201)),  # main blue hull (kept from the old skin)
    (200, 270, (38, 137, 152)),  # darker blue: seams, ruddervators
    (270, 340, (30, 43, 66)),    # navy belly
    (340, 410, (82, 92, 70)),    # olive munitions
    (410, 512, (150, 160, 168)), # steel: gear, exhaust
]
for v0, v1, c in BANDS:
    for y in range(v0, v1):
        for x in range(W):
            n = random.randint(-3, 3)
            px[x, y] = (max(0, min(255, c[0] + n)), max(0, min(255, c[1] + n)), max(0, min(255, c[2] + n)), 255)
# wheel hubs (WheelSwap.sh129 uses u=489,v=70 for hubs, u=203,v=95 for tyres)
for y in range(70, 90):
    for x in range(489, 512):
        px[x, y] = (110, 118, 126, 255)
im.save(sys.argv[1])
