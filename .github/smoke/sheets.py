"""Prints the pictures as small contact sheets, base64 between markers, so that the job log carries them."""
import base64, glob, io, sys
from PIL import Image, ImageDraw

files = sorted(glob.glob(sys.argv[1] + "/*.png"))
cells = []
for f in files:
    try:
        im = Image.open(f).convert("RGB")
    except OSError as e:
        print("unreadable", f, e)
        continue
    im.thumbnail((1200, 800))
    cell = Image.new("RGB", (im.width + 12, 840), "white")
    cell.paste(im, (6, 34))
    ImageDraw.Draw(cell).text((8, 10), f.rsplit("/", 1)[-1][:-4], fill="black")
    cells.append(cell)
sheets, row, width = [], [], 0
for c in cells + [None]:
    if row and (c is None or width + c.width > 2000):
        s = Image.new("RGB", (width, 840), "white")
        x = 0
        for r in row:
            s.paste(r, (x, 0))
            x += r.width
        sheets.append(s)
        row, width = [], 0
    if c is not None:
        row.append(c)
        width += c.width
for n, s in enumerate(sheets):
    b = io.BytesIO()
    s.save(b, "JPEG", quality=72)
    t = base64.b64encode(b.getvalue()).decode()
    print(f"@@SHEET {n}")
    for i in range(0, len(t), 4000):
        print("@@" + t[i:i + 4000])
    print("@@END")
