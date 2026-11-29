"""30 yeni tarifin 0 TL malzemelerine marketfiyati.org.tr fiyati yazar. Sofra'nin harvest_prices.py'sini yeniden kullanir.
Kullanim (sofra-java/ icinden):
  python -I tools/fiyat_yeni.py fetch <ham.json>   # API: sn'de 1 istek, kelime basina <=3 sayfa, toplam <=250; ham veri onbellege
  python -I tools/fiyat_yeni.py yogurt             # yalniz yogurt: <=3 istek, sonucu veri/fiyat-yeni.json'a yazar
  python -I tools/fiyat_yeni.py esitle             # tarifler.58.txt: ayni malzeme+birim tek fiyat (medyan/elle/yogurt ortalamasi)
  python -I tools/fiyat_yeni.py build              # veri/fiyat-yeni.json + fiyatsiz.txt -> yeni-tarifler.txt (TL / 1 satir-birimi, ORTALAMA, istek yok)
"""
import json
import re
import statistics
import sys
import time
import urllib.request
from datetime import datetime
from pathlib import Path

sys.stdout.reconfigure(encoding="utf-8")
sys.dont_write_bytecode = True  # Sofra klasorune __pycache__ yazma
sys.path.insert(0, r"C:\Users\samet\OneDrive\Desktop\hersey\blp-2026güz-dersler\sofra\tools")
import harvest_prices as H  # noqa: E402
from harvest_prices import HEADERS, LAT, LON, DIST, SOURCE, accepts, grams, tr_lower  # noqa: E402,F401

ROOT = Path(__file__).resolve().parent.parent
VERI = ROOT / "veri"
RAW = Path(sys.argv[2]) if len(sys.argv) > 2 else None  # ham onbellek yolu (yalniz fetch)
MAX_REQ = 250

# anahtar kelime: (zorunlu kelimeler, paket alt, ust (g/ml/adet), dislama kelimeleri) - Sofra ile ayni bicim.
T = {
    "arorot": (("arorot",), 50, 1100, ()),
    "aşurelik buğday": (("aşurelik", "buğday"), 400, 1100, ()),
    "bal kabağı": (("kabağı",), 500, 6000, ("çekirdek", "reçel", "tatlısı", "püre", "kurutulmuş", "bal")),
    "bamya": (("bamya",), 200, 1100, ("kurutulmuş",)),
    "beyaz peynir": (("beyaz", "peynir"), 200, 1100, ("light", "lor", "krem", "labne", "süzme", "dilim")),
    "bezelye": (("bezelye",), 250, 1100, ("çorba", "salata", "tohum", "kurutulmuş")),
    "sivri biber": (("sivri", "biber"), 200, 1100, ("kıl", "turşu", "közlenmiş", "salça")),
    "dolmalık biber": (("dolmalık", "biber"), 200, 1100, ("turşu", "közlenmiş", "salça")),
    "kırmızı biber": (("kırmızı", "biber"), 200, 1100, ("toz", "pul", "salça", "turşu", "közlenmiş", "kapya", "isot",
                                                      "dolmalık", "kurutulmuş", "ezmesi", "zeytin", "dolgulu",
                                                      "aromalı", "acı", "tatlı")),
    "kapya biber": (("kapya",), 200, 1100, ("turşu", "közlenmiş", "salça")),
    "biber salçası": (("biber", "salça"), 150, 1000, ()),
    "domates salçası": (("domates", "salça"), 150, 1000, ("biber",)),
    "brokoli": (("brokoli",), 200, 1100, ("çorba", "tohum")),
    "bulgur": (("bulgur",), 900, 5100, ("köftelik", "makarna", "kepekli", "bulgurlu", "pilavı")),
    "buğday nişastası": (("nişastası",), 100, 1000, ("mısır", "patates")),
    "mısır nişastası": (("mısır", "nişastası"), 100, 1000, ()),
    "ceviz": (("ceviz",), 100, 1000, ("kaplı", "kaplamalı", "lokum", "sucuk", "baklava", "ezmesi", "yağı", "kek",
                                      "çikolata", "çerez", "karışık", "krem", "ağacı")),
    "dana kıyma": (("dana", "kıyma"), 250, 1100, ("köfte", "burger", "dondurulmuş", "sucuk", "soslu")),
    "dana kuşbaşı": (("dana", "kuşbaşı"), 250, 1000, ()),
    "kuzu gerdan": (("kuzu",), 250, 2100, ("kıyma", "pirzola", "döş", "köfte", "dondurulmuş", "but", "incik", "kaburga",
                                           "sucuk", "kuşbaşı", "külbastı", "bonfile")),
    "dereotu": (("dereotu",), 1, 6, ()),
    "maydanoz": (("maydanoz",), 1, 6, ("kurutulmuş", "tohum")),
    "domates": (("domates",), 900, 1100, ("salça", "rende", "doğranmış", "püre", "kokteyl", "şeker", "salkım",
                                          "kahvaltılık", "sivri", "turuncu", "kurutulmuş", "sos", "turşuluk",
                                          "atıştırmalık")),
    "domates püresi": (("domates", "püresi"), 150, 750, ()),
    "elma": (("elma",), 500, 3100, ("suyu", "sirke", "kuru", "cipsi", "aromalı", "çayı", "şekeri", "pekmez", "püre",
                                    "reçel", "kompostosu", "armut", "nektar", "soda", "gazoz")),
    "tereyağı": (("tereyağı",), 100, 1100, ("margarin", "fıstık", "kakaolu", "bitkisel", "kaşar")),
    "antep fıstığı": (("antep", "fıstığı"), 100, 1000, ("ezmesi", "kaplı", "çikolata", "lokum", "baklava", "krem",
                                                       "badem", "trio", "dondurma", "cornetto", "algida", "gofret",
                                                       "krokan", "lokma", "topu", "rende", "bisküvi", "matcha", "vanilya",
                                                       "bar", "stick")),
    "fındık": (("fındık",), 100, 1000, ("ezmesi", "kreması", "çikolata", "kakaolu", "kaplı", "sütü", "yağı", "bar",
                                        "krem", "çerez", "gevrek", "kakao")),
    "galeta unu": (("galeta",), 150, 1100, ()),
    "havuç": (("havuç",), 300, 1100, ("suyu", "tarator", "püre", "kefir", "elma", "portakal")),
    "keçi sütü": (("keçi", "sütü"), 500, 1100, ("tozu",)),
    "manda sütü": (("manda", "sütü"), 200, 1100, ("tozu",)),
    "süt": (("süt",), 900, 1100, ("tozu", "sütlü", "kakao", "çikolata", "muz", "çilek", "kahve", "bebek", "keçi",
                                 "laktozsuz", "manda")),
    "krem şanti": (("krem", "şanti"), 70, 200, ("sprey", "glutensiz", "meyveli", "vanilinli", "kakao", "eko", "pudra")),
    "krema": (("krema",), 150, 300, ("şanti", "ekşi", "smetana", "kakaolu", "fındık", "fındıklı", "gofret", "sprey",
                                      "cips", "crax", "bitkisel", "grissini", "bisküvi", "pasta", "noutos", "pestolu", "mantarlı")),
    "kuru incir": (("incir",), 150, 1000, ("reçel", "çay", "nektar", "suyu", "bar", "dolgulu")),
    "kuru kayısı": (("kayısı",), 150, 1000, ("reçel", "nektar", "suyu", "çekirdek", "bar")),
    "kuru üzüm": (("kuru", "üzüm"), 100, 1000, ("suyu", "yaprağı", "çekirdeği", "reçel", "pekmez", "sirke", "şarap")),
    "kırmızı mercimek": (("kırmızı", "mercimek"), 900, 1100, ("çorba",)),
    "kırık pirinç": (("kırık", "pirinç"), 400, 5100, ()),
    "pirinç": (("pirinç",), 900, 1100, ("basmati", "esmer", "esmerim", "unu", "glutensiz", "sütlaç", "kırık")),
    "pirinç unu": (("pirinç", "unu"), 100, 1100, ()),
    "labne": (("labne",), 100, 1100, ()),
    "lazanya": (("lazanya",), 200, 1100, ("sos", "hazır")),
    "limon suyu": (("limon", "suyu"), 100, 1100, ("tuzu", "aromalı", "gazoz", "soda", "çay", "sabun")),
    "margarin": (("margarin",), 100, 1000, ()),
    "patates": (("patates",), 900, 2600, ("cips", "dondurulmuş", "parmak", "çubuk", "çıtır", "kızartmalık", "jumbo",
                                          "püre", "baharat", "superfresh")),
    "patlıcan": (("patlıcan",), 200, 1100, ("kızartması", "közlenmiş", "turşu", "dolma", "ezmesi")),
    "pudra şekeri": (("pudra", "şekeri"), 100, 1000, ()),
    "yoğurt": (("yoğurt",), 500, 1500, ("ayran", "meyveli", "çilek", "süzme", "bebek", "kefir", "dondurma",
                                        "kuru", "tozu", "sütlü", "mayası", "cips", "yulaf", "granola")),
    "süzme yoğurt": (("süzme", "yoğurt"), 150, 1100, ()),
    "sirke": (("sirke",), 250, 1100, ("salata", "sos", "balsamik", "turşu", "krem")),
    "kuru soğan": (("soğan",), 900, 2100, ()),
    "spagetti": (("spagetti",), 400, 1100, ("sos", "soslu", "glutensiz")),
    "tahin": (("tahin",), 150, 1000, ("helva", "pekmez", "set")),
    "tam buğday unu": (("tam", "buğday", ("un", "unu")), 900, 5100, ("makarna", "ekmek", "glutensiz", "kraker", "bisküvi")),
    "tavuk but": (("tavuk", "but"), 400, 2500, ("kanat", "baget", "pirzola", "dondurulmuş", "pane", "çıtır", "dilim",
                                                "şnitzel", "fileto", "bonfile", "soslu", "marine")),
    "tarhana": (("tarhana",), 200, 1100, ()),
    "toz şeker": (("toz", "şeker"), 900, 5100, ("pudra", "esmer", "küp")),
    "yulaflı bisküvi": (("yulaflı", "bisküvi"), 100, 600, ()),
    "yumurta": (("yumurta",), 6, 30, ("bıldırcın", "omega")),
    "bitter çikolata": (("bitter", "çikolata"), 60, 400, ("fındıklı", "bademli", "sütlü", "kaplı", "kaplamalı", "bar",
                                                        "gofret", "bisküvi", "dondurma", "sos", "damla", "kuvertür",
                                                        "tatlısı", "kek", "sıcak", "içecek", "kremalı", "dolgulu", "hoşbeş", "special", "gevrek", "kellogg", "granola")),
    "ayçiçek yağı": (("ayçiçek", "yağı"), 900, 5100, ("salata", "kızartma", "sprey")),
    "zeytinyağı": (("zeytinyağı",), 450, 5100, ("sprey", "sabun", "krem")),
    "un": ((("un", "unu"),), 900, 5100, ("glutensiz", "tahıllı", "esmer", "karışım", "organik", "mısır", "pirinç",
                                         "nohut", "galeta", "kepek", "tam buğday", "çavdar", "badem")),
}
H.INGREDIENTS.update(T)
H.COUNTED.update({"dereotu", "maydanoz"})  # demet = ADET etiketi (varsayim: ham veride dogrula)

# tarif adi (kucuk harf) -> anahtar kelime. Burada olmayan sifir-fiyatli ad SIFIR'dadir.
AD = {
    "arorot": "arorot", "aşurelik buğday": "aşurelik buğday", "bal kabağı": "bal kabağı", "bamya": "bamya",
    "beyaz peynir": "beyaz peynir", "bezelye": "bezelye", "biber": "sivri biber", "yeşil biber": "sivri biber",
    "sivri biber": "sivri biber", "dolmalık biber": "dolmalık biber", "kırmızı biber": "kırmızı biber",
    "kırmızı kapya biber": "kapya biber", "biber salçası": "biber salçası", "salça": "domates salçası",
    "brokoli": "brokoli", "bulgur": "bulgur", "pilavlık bulgur": "bulgur", "buğday nişastası": "buğday nişastası",
    "mısır nişastası": "mısır nişastası", "nişasta": "mısır nişastası", "ceviz": "ceviz", "ceviz içi": "ceviz",
    "dana eti": "dana kuşbaşı", "dana kuşbaşı": "dana kuşbaşı", "bitter çikolata": "bitter çikolata", "dana kıyma": "dana kıyma", "kıyma": "dana kıyma", "yağlı dana kıyma": "dana kıyma",
    "kuzu gerdan eti": "kuzu gerdan", "dereotu": "dereotu", "maydanoz": "maydanoz", "domates": "domates",
    "domates püresi": "domates püresi", "elma": "elma", "eritilmiş tereyağı": "tereyağı",
    "fileli antep fıstığı": "antep fıstığı", "fındık": "fındık", "galeta unu": "galeta unu", "havuç": "havuç",
    "keçi sütü": "keçi sütü", "manda sütü": "manda sütü", "inek sütü": "süt", "krem şanti": "krem şanti",
    "krema": "krema", "kuru incir": "kuru incir", "kuru kayısı": "kuru kayısı", "kuru üzüm": "kuru üzüm",
    "kırmızı mercimek": "kırmızı mercimek", "kırık pirinç": "kırık pirinç", "pirinç": "pirinç",
    "pirinç unu": "pirinç unu", "labne peyniri": "labne", "lazanya yaprağı": "lazanya", "limon suyu": "limon suyu",
    "margarin": "margarin", "patates": "patates", "patlıcan": "patlıcan", "pudra şekeri": "pudra şekeri",
    "sarımsaklı yoğurt": "yoğurt", "süzme yoğurt": "süzme yoğurt", "sirke": "sirke", "soğan": "kuru soğan",
    "spagetti": "spagetti", "tahin": "tahin", "tam buğday unu": "tam buğday unu", "tavuk but": "tavuk but",
    "toz tarhana": "tarhana", "toz şeker": "toz şeker", "yulaflı bisküvi": "yulaflı bisküvi",
    "yumurta sarısı": "yumurta", "sıvı yağ": "ayçiçek yağı", "zeytinyağı": "zeytinyağı", "un": "un",
}
# Fiyatlanmayan (Sofra tarifler.txt davranisi: baharat/tuz/su 0 kalir) ya da urunu yok
SIFIR = {
    "karabiber": "baharat (cok kucuk miktar; tarifler.txt'te de 0)", "karanfil": "baharat",
    "kimyon": "baharat", "pul biber": "baharat", "toz kırmızı biber": "baharat", "kekik": "baharat",
    "sumak": "baharat", "nane": "baharat/taze ot, cok kucuk miktar", "kuru nane": "baharat",
    "defne yaprağı": "baharat", "kabartma tozu": "paketli katki, cok kucuk miktar", "vanilin": "katki, cok kucuk miktar",
    "vanilya": "katki, cok kucuk miktar", "tuz": "tuz (tarifler.txt'te de 0)", "su": "su",
    "et suyu": "ev yapimi et suyu/tablet; market urunu secilmedi", "bayat ekmek içi": "bayat ekmek, artik malzeme",
    "portakal kabuğu": "portakalin yan urunu; ayri urun yok",
}

# gram/mL: TAHMIN (kaynak: genel mutfak tablolari; urun etiketinde yok). Sadece paket g ise ve tarif hacimse kullanilir.
YOGUNLUK = {
    "un": 0.55, "tam buğday unu": 0.55, "pirinç": 0.9, "kırık pirinç": 0.9, "bulgur": 0.85, "kırmızı mercimek": 0.95,
    "toz şeker": 0.85, "pudra şekeri": 0.6, "tereyağı": 0.95, "margarin": 0.95, "süt": 1.0, "keçi sütü": 1.0,
    "manda sütü": 1.0, "ayçiçek yağı": 0.92, "zeytinyağı": 0.92, "buğday nişastası": 0.6, "mısır nişastası": 0.6,
    "pirinç unu": 0.55, "galeta unu": 0.45, "tahin": 1.0, "yoğurt": 1.03, "süzme yoğurt": 1.05, "labne": 1.0,
    "limon suyu": 1.0, "sirke": 1.0, "domates salçası": 1.1, "biber salçası": 1.1, "domates püresi": 1.0,
    "ceviz": 0.45, "fındık": 0.6, "kuru üzüm": 0.65, "bezelye": 0.65, "tarhana": 0.5, "aşurelik buğday": 0.8,
    "krema": 1.0, "krem şanti": 1.0, "arorot": 0.6, "beyaz peynir": 0.6, "brokoli": 0.3, "bamya": 0.5,
    "antep fıstığı": 0.55,
}
# adet basina gram (orta boy) - TAHMIN. Kucuk boy x0.7, buyuk boy x1.3.
ADET_G = {
    "domates": 150, "havuç": 100, "elma": 180, "patates": 200, "patlıcan": 250, "sivri biber": 30,
    "dolmalık biber": 100, "kırmızı biber": 100, "kapya biber": 120, "kuru soğan": 120, "kuru incir": 35,
    "kuru kayısı": 10, "tavuk but": 200,
}
# avuc / tutam / kase / demet icin gram - TAHMIN
AVUC_G = {"ceviz": 30, "fındık": 30, "maydanoz": 15}
KASE_G = {"yoğurt": 200}
BOY = {"küçük": 0.7, "küçük boy": 0.7, "orta": 1, "orta boy": 1, "büyük": 1.3, "büyük boy": 1.3, "": 1}
HACIM = {"su bardağı": 200, "çay bardağı": 100, "yemek kaşığı": 15, "tatlı kaşığı": 10, "çay kaşığı": 5, "ml": 1}
# adetle satilanlar: tarif miktari adede cevrilir. demet=1 adet; avuc 0.3, tutam 0.1 demet (TAHMIN)
DEMET = {"demet": 1, "avuç": 0.3, "tutam": 0.1}
PAKET = {"krem şanti", "krema", "lazanya", "yulaflı bisküvi"}  # "paket" biriminde en ucuz paketin fiyati

_n = 0


def _counting_urlopen(orig):
    def f(req, timeout=None):
        global _n
        if _n >= MAX_REQ:
            raise SystemExit(f"istek siniri {MAX_REQ} doldu")
        _n += 1
        print(f"  istek #{_n}", flush=True)
        return orig(req, timeout=timeout)
    return f


def fetch():
    raw = json.loads(RAW.read_text(encoding="utf-8")) if RAW.exists() else {"requests": 0, "products": {}}
    global _n
    _n = raw["requests"]
    urllib.request.urlopen = _counting_urlopen(urllib.request.urlopen)
    for kw in T:
        if kw in raw["products"]:
            continue
        for attempt in range(3):
            try:
                found = H.search(kw)
                break
            except Exception as e:  # noqa: BLE001
                print("  hata", kw, e)
                time.sleep(2)
        else:
            continue  # 3 denemeden sonra birak
        raw["products"][kw] = [{"title": p["title"], "brand": p.get("brand"), "label": p.get("refinedVolumeOrWeight"),
                                "depots": [(d["marketAdi"], d["price"], d["indexTime"])
                                           for d in p.get("productDepotInfoList", [])]} for p in found]
        raw["requests"] = _n
        raw["fetched_at"] = datetime.now().isoformat(timespec="seconds")
        RAW.write_text(json.dumps(raw, ensure_ascii=False), encoding="utf-8")
        print(kw, len(found), "ham urun; toplam istek", _n, flush=True)


def yogurt():
    """Yalniz yogurt (paket 500-1500 g): <=3 istek, fiyat-yeni.json'daki yogurt listesinin yerine yazilir."""
    global _n, MAX_REQ
    MAX_REQ = 3
    urllib.request.urlopen = _counting_urlopen(urllib.request.urlopen)
    found = H.search("yoğurt")
    prods = [{"title": p["title"], "brand": p.get("brand"), "label": p.get("refinedVolumeOrWeight"),
              "depots": [(d["marketAdi"], d["price"], d["indexTime"]) for d in p.get("productDepotInfoList", [])]}
             for p in found]
    c = sorted(candidates("yoğurt", prods), key=lambda x: x["unit"])
    f = VERI / "fiyat-yeni.json"
    js = json.loads(f.read_text(encoding="utf-8"))
    js["ingredients"]["yoğurt"] = {"products": c}
    js["requests"] += _n
    f.write_text(json.dumps(js, ensure_ascii=False, indent=1), encoding="utf-8")
    print(len(found), "ham urun,", len(c), "urun-depo gecti, istek", _n)


def ortalama(prods):
    """Birim fiyatlarin ortalamasi; medyanin 3 katindan pahali / 1/3'unden ucuz olan ortalamadan cikar. (urun, kalan, toplam)."""
    med = statistics.median_low(p["unit"] for p in prods)  # 2 urunde ucuz olan kalir
    keep = [p for p in prods if med / 3 <= p["unit"] <= 3 * med]
    return (dict(keep[0], unit=statistics.mean(p["unit"] for p in keep), price=statistics.mean(p["price"] for p in keep)),
            len(keep), len(prods))


def candidates(kw, products):
    """accepts filtresini gecen urun-depo cifti: (birim fiyat, paket TL, zincir, baslik, etiket, tarih)."""
    out = []
    for p in products:
        label = H.pack_label(p["title"], p["label"])
        if not accepts(kw, p["title"], label):
            continue
        g = grams(label)
        for chain, price, t in p["depots"]:
            out.append({"chain": chain, "title": p["title"], "pack_label": label, "pack_g": g, "price": price,
                        "unit": price / g, "date": "-".join(reversed(t[:10].split(".")))})  # gg.aa.yyyy -> yyyy-aa-gg
    return out


def _cost(name, qty, unit, kw, best):
    """Tarif satiri TL'si. best = en ucuz urun (birim fiyat). Doner (TL, aciklama)."""
    unit = tr_lower(unit)
    if unit == "paket":
        assert kw in PAKET, name
        return qty * best["price"], f"{qty} paket x {best['price']} TL"
    is_adet_pack = best["pack_label"].upper().endswith("ADET")
    # tarif miktari -> g ya da ml ya da adet
    if is_adet_pack:  # yumurta, demet otlar
        if unit == "adet":
            n = qty
        elif unit in DEMET:
            n = qty * DEMET[unit]
        else:
            raise ValueError((name, unit))
        return n * best["unit"], f"{n:g} adet x {best['unit']:.3f}"
    d = YOGUNLUK.get(kw)
    base_ml = best["pack_label"].upper().replace("LT", "L").endswith(("ML", "L")) and not best["pack_label"].upper().endswith("KG")
    if unit in HACIM:
        ml, g = qty * HACIM[unit], None
    elif unit == "g":
        ml, g = None, qty
    elif unit == "kg":
        ml, g = None, qty * 1000
    elif unit.startswith("adet"):
        size = BOY[unit[4:].strip()]
        ml, g = None, qty * size * ADET_G[kw]
    elif unit == "avuç":
        ml, g = None, qty * AVUC_G[kw]
    elif unit == "kase":
        ml, g = None, qty * KASE_G[kw]
    else:
        raise ValueError((name, unit))
    if base_ml:  # urun mL ile satiliyor
        amt = ml if ml is not None else g / (d or 1.0)
    else:  # urun g ile satiliyor
        if g is None:
            if d is None:
                raise ValueError(f"yogunluk yok: {kw}")
            g = ml * d
        amt = g
    return amt * best["unit"], f"{amt:g} {'ml' if base_ml else 'g'} x {best['unit']:.5f}"


def cost(name, unit, kw, best):
    """TL / 1 satir-birimi (miktarla CARPMA: uygulama miktar x fiyat hesaplar). best = en ucuz urun."""
    return _cost(name, 1, unit, kw, best)[0]


def old_prices():
    """tarifler.58.txt: (malzeme, birim) -> en sik gecen sifir-disi fiyat (tutarlilik kaynagi)."""
    seen = {}
    for line in (VERI / "yedek" / "tarifler.58.txt").read_text(encoding="utf-8").splitlines():
        f = line.split(";")
        for i in range(int(f[4])):
            j = 5 + 4 * i
            if float(f[j + 3]) != 0:
                seen.setdefault((f[j], f[j + 2]), []).append(float(f[j + 3]))
    return {k: max(set(v), key=v.count) for k, v in seen.items()}


def esitle():
    """tarifler.58.txt: ayni malzeme+birim birden cok fiyatliysa tek fiyat = sifir-disi medyan (MANUEL oncelikli).
    Yogurt: piyasa ortalamasi, su bardagi = 200 g (yk 15 g, cay bardagi 100 g)."""
    js = json.loads((VERI / "fiyat-yeni.json").read_text(encoding="utf-8"))
    u = ortalama(js["ingredients"]["yoğurt"]["products"])[0]["unit"]
    yol = VERI / "yedek" / "tarifler.58.txt"
    rows = [l.split(";") for l in yol.read_text(encoding="utf-8").splitlines()]
    vals = {}
    for f in rows + [l.split(";") for l in (VERI / "yeni-tarifler.txt").read_text(encoding="utf-8").splitlines()]:
        for i in range(int(f[4])):  # yeni dosyadaki fiyat da sayilir (58'deki 0 satirlar yeni dosyadaki fiyata esitlenir)
            vals.setdefault((f[5 + 4 * i], f[7 + 4 * i]), set()).add(float(f[8 + 4 * i]))
    fix = {k: MANUEL.get(k, statistics.median([x for x in v if x] or [0])) for k, v in vals.items() if len(v) > 1}
    fix[("Biber salçası", "tatlı kaşığı")] = fix.get(("Biber salçası", "yemek kaşığı"), 1.67308) * 2 / 3  # 10 ml / 15 ml
    fix.update({("Yoğurt", "su bardağı"): 200 * u, ("Yoğurt", "yemek kaşığı"): 15 * u, ("Yoğurt", "çay bardağı"): 100 * u})
    for f in rows:
        for i in range(int(f[4])):
            j = 5 + 4 * i
            if (f[j], f[j + 2]) in fix:
                f[j + 3] = f"{fix[(f[j], f[j + 2])]:.6g}"
    yol.write_text("\n".join(";".join(f) for f in rows) + "\n", encoding="utf-8")
    print(len(fix), "cift:", {k: f"{v:.5g}" for k, v in fix.items()})


# Eski fiyat piyasa hesabindan 2 kattan fazla ayriliyorsa ve eski gercekten yanlissa buraya (malzeme, birim) eklenir.
PIYASA = set()  # (malzeme, birim) kumesi; Biber salcasi/tatli kasigi artik esitle()'de 58'e yazilir
# Eski dosyada toplam/demet fiyati girilmis, piyasada karsiligi yok: elle birim fiyat (eski dosyadaki diger satirdan).
MANUEL = {("Taze soğan", "dal"): 3.74375}


def build():
    """Ham veri: veri/fiyat-yeni.json (fetch cikti). Istek atmaz. Cikti: TL / 1 satir-birimi."""
    js = json.loads((VERI / "fiyat-yeni.json").read_text(encoding="utf-8"))
    best, sayim = {}, {}
    for kw, v in js["ingredients"].items():
        if v["products"]:
            best[kw], *sayim[kw] = ortalama(v["products"])
    eski = old_prices()
    out, fark, zero = [], [], {}
    for line in (VERI / "yedek" / "yeni-tarifler.fiyatsiz.txt").read_text(encoding="utf-8").splitlines():
        f = line.split(";")
        for i in range(int(f[4])):
            j = 5 + 4 * i
            name, unit = f[j], f[j + 2]
            kw = AD.get(tr_lower(name)) or (tr_lower(name) if tr_lower(name) in T else None)
            try:
                piyasa = cost(name, unit, kw, best[kw]) if kw in best else None
            except (ValueError, KeyError, AssertionError):
                piyasa = None
            old = eski.get((name, unit))
            if old is not None and piyasa is not None and not 0.5 <= old / piyasa <= 2:
                fark.append(f"{name} ({unit}): eski {old} piyasa {piyasa:.4f}" + (" -> PIYASA" if (name, unit) in PIYASA else ""))
            v = MANUEL.get((name, unit), piyasa if (old is None or (name, unit) in PIYASA) else old)
            if v is None:
                v = 0
                if tr_lower(name) not in SIFIR:
                    zero.setdefault(name, []).append(unit)
            f[j + 3] = f"{v:.6g}"
        out.append(";".join(f))
    (VERI / "yeni-tarifler.txt").write_text("\n".join(out) + "\n", encoding="utf-8")
    print("\n".join(fark))
    print("fiyatsiz (SIFIR disinda):", zero)
    print("ortalanan/toplam urun-depo:", {k: f"{a}/{b} ort {best[k]['unit']:.5f}" for k, (a, b) in sayim.items()})


if __name__ == "__main__":
    {"fetch": fetch, "yogurt": yogurt, "esitle": esitle, "build": build}[sys.argv[1]]()
