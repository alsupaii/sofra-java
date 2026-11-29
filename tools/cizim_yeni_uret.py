"""30 yeni cizimi resim/<slug>-cizim.jpg yazar + docs/cizim-yeni-tabaka.png (6x5) uretir."""
import sys
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
sys.path.insert(0, str(Path(__file__).parent))
from cizim_yeni_tarifler import YENI   # sys.path'e motoru da ekler
import cizim

KOK = Path(__file__).resolve().parent.parent
satirlar = (KOK / "veri/yeni-liste.txt").read_text(encoding="utf-8").splitlines()
ADLAR = {l.split(";")[3]: l.split(";")[1] for l in satirlar if l.count(";") == 3}
assert set(ADLAR) == set(YENI) and len(YENI) == 30
KALITE = 90
H = 200
tab = Image.new("RGB", (6 * H, 5 * (H + 24)), "white")
d = ImageDraw.Draw(tab)
yazi = ImageFont.truetype("arial.ttf", 14)
for i, (slug, ad) in enumerate(ADLAR.items()):
    im = cizim.draw(YENI[slug], "kagit", slug)
    assert im.size == (720, 720)
    im.save(KOK / "resim" / f"{slug}-cizim.jpg", quality=KALITE)
    x, y = i % 6 * H, i // 6 * (H + 24)
    tab.paste(im.resize((H, H), Image.LANCZOS), (x, y))
    d.text((x + 4, y + H + 4), ad, fill="black", font=yazi)
tab.save(KOK / "docs/cizim-yeni-tabaka.png")
print(len(ADLAR), "uretildi")
