"""Fiyat kontrolu: python -I tools/fiyat_kontrol.py  (uygulama toplami = sum miktar x fiyat; fiyat TL / 1 satir-birimi)."""
import sys
from pathlib import Path

sys.stdout.reconfigure(encoding="utf-8")
VERI = Path(__file__).resolve().parent.parent / "veri"
ALT, UST = 30, 900


def oku(yol, ilk=None):
    return (VERI / yol).read_text(encoding="utf-8").splitlines()[:ilk]


def kontrol(etiket, satirlar, yeni):
    print(f"\n=== {etiket} ({len(satirlar)} satir) ===")
    fiyat, hata, uyari = {}, 0, []
    for no, line in enumerate(satirlar, 1):
        f = line.split(";")
        try:
            n = int(f[4])
            ok = len(f) == 5 + 4 * n
            toplam = 0.0
            for i in range(n if ok else 0):
                j = 5 + 4 * i
                q, p = float(f[j + 1]), float(f[j + 3])
                if q <= 0 or p < 0:
                    ok = False
                toplam += q * p
                fiyat.setdefault((f[j], f[j + 2]), {}).setdefault(p, []).append(f[1])
        except (ValueError, IndexError):
            ok = False
        if not ok:
            hata += 1
            print(f"BICIM HATASI satir {no}")
            continue
        print(f"{f[1]} ({f[3]} kisi): {toplam:.2f} TL")
        if not ALT <= toplam <= UST:
            uyari.append(f"{f[1]} {toplam:.2f}")
    print(f"biçim hatası: {hata}")
    print(f"uyarı (<{ALT} ya da >{UST} TL): {uyari}")
    farkli = {k: v for k, v in fiyat.items() if len(v) > 1}
    print(f"aynı malzeme+birim farklı fiyat ({'HATA' if yeni else 'eski dosya, listelendi'}): {len(farkli)}")
    for k, v in farkli.items():
        print("  ", k, {p: len(t) for p, t in v.items()})
    return hata + (len(farkli) if yeni else 0)


bad = kontrol("ESKI tarifler.58.txt", oku("yedek/tarifler.58.txt"), True)
bad += kontrol("YENI yeni-tarifler.txt", oku("yeni-tarifler.txt"), True)
bad += kontrol("BIRLESIK tarifler.txt (eski+yeni birlikte)", oku("tarifler.txt"), True)
print("\nSONUC:", "TAMAM" if bad == 0 else f"{bad} yeni-dosya hatasi")
