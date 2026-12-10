# Makes circle_atlas_sheet.png, the review sheet of the frozen glyph atlas (big_moves.md 7.3, BM5): the white-on-
# transparent atlas over a dark backing with each cell's index. Run: python3 -I atlas_sheet.py ATLAS_PNG OUT_PNG
# The atlas is 16 x 16 cells of 64 px: cells 0-223 the glyphs, 224-231 the line and mark cells (magic_circle.py).
import sys

from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
CELL, PAD, TOP = 64, 14, 30
atlas = Image.open(sys.argv[1]).convert("RGBA")
n = atlas.width // CELL
rows = -(-232 // n)
sheet = Image.new("RGB", (n * (CELL + 4) + 4, TOP + rows * (CELL + PAD + 4) + 4), (20, 22, 30))
d = ImageDraw.Draw(sheet)
f = ImageFont.truetype(FONT, 11)
d.text((6, 8), "glyph atlas review sheet: 224 glyphs (0-223) and 8 line and mark cells (224-231);"
       " sketch, not the in-game effect", fill=(235, 235, 240), font=ImageFont.truetype(FONT, 13))
white = Image.new("RGB", (CELL, CELL), (240, 240, 248))
for i in range(min(232, n * n)):
    r, c = divmod(i, n)
    x, y = 4 + c * (CELL + 4), TOP + r * (CELL + PAD + 4)
    d.rectangle([x, y, x + CELL - 1, y + CELL - 1], fill=(44, 48, 62) if i < 224 else (62, 44, 44))
    sheet.paste(white, (x, y), atlas.crop((c * CELL, r * CELL, (c + 1) * CELL, (r + 1) * CELL)))
    d.text((x + 2, y + CELL + 1), str(i), fill=(190, 196, 210), font=f)
sheet.save(sys.argv[2], optimize=True)
