# -*- coding: utf-8 -*-
"""Sofra SQL migration dosyalarindan tarif cikarir (yalniz dosya okur, MySQL'e dokunmaz).

Calistir: python -I tools/tarif_cikar.py   (sofra-java klasorunden)
Yazar:    veri/tarifler.txt, veri/cizim_slug.txt (veri/tarifler.eski.txt = ilk yedek)

Satir bicimi (DosyaIslemleri.yemekOlustur): Kategori;Ad;etiket;porsiyon;malzemeSayisi;
  sonra her malzeme icin: Ad;miktar;birim;fiyat
fiyat = tarifte yazan 1 miktar-birimi icin TL = en ucuz TL/kullanilan_birim * used_amount / amount.
  En ucuz = bagli urunlerin (paket fiyati / paket miktari: g, ml, adet) en kucugu.
  Fiyat kaynagi: V20 yenilemesi + V21 (data/snapshot/2026-11-19-yenileme.json ile ayni).
  V20'de bulunmayan urun icin son bilinen eski fiyat. Urun ya da used_amount yoksa 0.
Etiket: Sofra etiketlerinden ilk bulunan: etli, tavuklu, balik, sporcu, tatli, vegan, saglikli
  (adinda "corba" varsa "corba"; etiketsiz = genel). Kategori: Corba / Tatli / AnaYemek.
Deneme: --maxv N  => yalniz V1..VN okunur, veri/tarifler.deneme.txt'e yazar.
"""
import glob
import os
import re
import shutil
import sys

KOK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
BASE = os.path.dirname(os.path.dirname(KOK))
MIG = os.path.join(BASE, "sofra", "src", "main", "resources", "db", "migration")
VERI = os.path.join(KOK, "veri")

TAG_SIRA = ["etli", "tavuklu", "balik", "sporcu", "tatli", "vegan", "saglikli"]
TAG_YAZI = {"etli": "etli", "tavuklu": "tavuklu", "balik": "balık", "sporcu": "sporcu",
            "tatli": "tatlı", "vegan": "vegan", "saglikli": "sağlıklı"}
R_PACK = re.compile(r"^\s*([\d.,]+)\s*(KG|GR|G|LT|L|ML|ADET)\b", re.I)

R_REC = re.compile(r"INSERT INTO recipe \(slug, title, cook_minutes, servings,.*?VALUES \('([^']*)', '((?:[^']|'')*)', (\d+), (\d+),", re.S)
R_RI = re.compile(r"INSERT INTO recipe_ingredient \(recipe_id, ingredient_id, sort_order, amount, unit, used_amount\) SELECT r\.id, i\.id, (\d+), ([\d.]+), '((?:[^']|'')*)', ([\d.]+) FROM recipe r, ingredient i WHERE r\.slug = '([^']*)' AND i\.name = '((?:[^']|'')*)'$")
R_TAG = re.compile(r"INSERT INTO recipe_tag \(recipe_id, tag\) SELECT id, '(\w+)' FROM recipe WHERE slug IN \(([^)]*)\)")
R_IP = re.compile(r"INSERT INTO ingredient_product .*? i\.name = '((?:[^']|'')*)' AND p\.external_id = '([^']*)'$", re.S)
R_PS = re.compile(r"INSERT INTO price_snapshot .*? SELECT p\.id, c\.id, '((?:[^']|'')*)', (\d+), '([^']*)', '([^']*)' FROM product p, store_chain c WHERE p\.external_id = '([^']*)' AND c\.code = '([^']*)'$", re.S)
R_PROD = re.compile(r"\('([^']*)', '((?:[^']|'')*)', (?:'((?:[^']|'')*)'|NULL), '([^']*)'(?:, (TRUE|FALSE))?\)")


def split_statements(text):
    """SQL metnini ';' ile boler (tirnak ve -- yorum icini sayar)."""
    out, cur, i, n = [], [], 0, len(text)
    q = False
    while i < n:
        c = text[i]
        if q:
            cur.append(c)
            if c == "\\" and i + 1 < n:
                cur.append(text[i + 1])
                i += 1
            elif c == "'":
                if i + 1 < n and text[i + 1] == "'":
                    cur.append("'")
                    i += 1
                else:
                    q = False
        else:
            if c == "'":
                q = True
                cur.append(c)
            elif c == "-" and text.startswith("--", i):
                j = text.find("\n", i)
                i = n if j < 0 else j
                continue
            elif c == ";":
                s = "".join(cur).strip()
                if s:
                    out.append(s)
                cur = []
            else:
                cur.append(c)
        i += 1
    s = "".join(cur).strip()
    if s:
        out.append(s)
    return out


def surum(yol):
    return int(re.match(r"V(\d+)__", os.path.basename(yol)).group(1))


def dosyalar():
    fs = glob.glob(os.path.join(MIG, "V*.sql"))
    fs.sort(key=surum)
    return fs


def build(maxv=999):
    """Migration'lari sirayla uygulayip bellekte tarif modelini kurar."""
    m = dict(recipes={}, ri={}, tags={}, ip={}, ps=[], hist={}, tum=[], prod={})
    for f in dosyalar():
        if surum(f) > maxv:
            continue
        for s in split_statements(open(f, encoding="utf-8").read()):
            u = s.upper()
            if u.startswith("DELETE FROM RECIPE_INGREDIENT"):
                m["ri"].clear()
            elif u.startswith("DELETE RI FROM RECIPE_INGREDIENT"):
                m["ri"].pop(re.search(r"r\.slug = '([^']*)'", s).group(1), None)
            elif u.startswith("DELETE FROM RECIPE_TAG"):
                m["tags"].clear()
            elif u.startswith("DELETE FROM RECIPE"):
                m["recipes"].clear()
                m["ri"].clear()
                m["tags"].clear()
            elif u.startswith("DELETE FROM INGREDIENT_PRODUCT"):
                m["ip"].clear()
            elif u.startswith("DELETE FROM PRICE_SNAPSHOT"):
                m["ps"].clear()
            elif u.startswith("DELETE FROM PRODUCT"):
                m["prod"].clear()
            elif u.startswith("INSERT INTO RECIPE ("):
                r = R_REC.match(s)
                m["recipes"][r.group(1)] = dict(title=r.group(2).replace("''", "'"), cook=int(r.group(3)), serv=int(r.group(4)))
            elif u.startswith("UPDATE RECIPE SET") and re.search(r"\bWHERE slug = '", s) and re.search(r"\btitle = '", s):
                slug = re.search(r"WHERE slug = '([^']*)'", s).group(1)
                m["recipes"][slug]["title"] = re.search(r"\btitle = '((?:[^']|'')*)'", s).group(1).replace("''", "'")
                sv = re.search(r"\bservings = (\d+)", s)
                if sv:
                    m["recipes"][slug]["serv"] = int(sv.group(1))
            elif u.startswith("INSERT INTO RECIPE_INGREDIENT"):
                r = R_RI.match(s)
                if r:  # V2'nin eski bicimi (quantity_text) V3'te silinir, yok sayilir
                    no, amt, unit, used, slug, name = r.groups()
                    m["ri"].setdefault(slug, []).append((int(no), name.replace("''", "'"), amt, unit.replace("''", "'"), float(used)))
            elif u.startswith("INSERT INTO RECIPE_TAG"):
                r = R_TAG.match(s)
                for slug in re.findall(r"'([^']*)'", r.group(2)):
                    m["tags"].setdefault(slug, []).append(r.group(1))
            elif u.startswith("INSERT INTO INGREDIENT_PRODUCT"):
                r = R_IP.match(s)
                m["ip"].setdefault(r.group(1), []).append(r.group(2))
            elif u.startswith("INSERT INTO PRICE_SNAPSHOT"):
                r = R_PS.match(s)
                d = dict(kurus=int(r.group(2)), time=r.group(4), ext=r.group(5), chain=r.group(6))
                m["ps"].append(d)
                m["hist"][(d["ext"], d["chain"])] = d
                m["tum"].append(d)
            elif u.startswith("INSERT INTO PRODUCT"):
                for t in R_PROD.finditer(s):
                    m["prod"][t.group(1)] = dict(title=t.group(2), pack=t.group(4))
    return m


def pack_miktar(label):
    r = R_PACK.match(label)
    if not r:
        return None
    n = float(r.group(1).replace(",", "."))
    return n * (1000 if r.group(2).upper() in ("KG", "LT", "L") else 1)


def birim_fiyat(isim, m, kaynak):
    """En ucuz TL / (g, ml ya da adet). Fiyat yoksa None."""
    en = None
    for ext in m["ip"].get(isim, []):
        pm = pack_miktar(m["prod"].get(ext, {}).get("pack", ""))
        if not pm:
            continue
        for d in kaynak:
            if d["ext"] == ext:
                v = d["kurus"] / 100.0 / pm
                if en is None or v < en:
                    en = v
    return en


def say(x):
    s = ("%.6g" % x)
    return "0" if s in ("", "-0") else s


def temiz(t):
    return t.replace(";", ",").replace("\n", " ").strip()


def main():
    maxv = 999
    if "--maxv" in sys.argv:
        maxv = int(sys.argv[sys.argv.index("--maxv") + 1])
    m = build(maxv)
    gecmis = list(m["hist"].values())
    satirlar, slugler, atla = [], [], []
    for slug, r in m["recipes"].items():
        kalemler = sorted(m["ri"].get(slug, []))
        if not kalemler:
            atla.append((r["title"], "malzeme yok"))
            continue
        if r["serv"] <= 0:
            atla.append((r["title"], "porsiyon 0"))
            continue
        tags = m["tags"].get(slug, [])
        tag = next((t for t in TAG_SIRA if t in tags), None)
        if "çorba" in r["title"].lower():
            kat, etiket = "Corba", "çorba"
        else:
            kat = "Tatli" if "tatli" in tags else "AnaYemek"
            etiket = TAG_YAZI[tag] if tag else "genel"
        alanlar = [kat, temiz(r["title"]), etiket, str(r["serv"]), str(len(kalemler))]
        bozuk = None
        for no, ad, miktar, birim, used in kalemler:
            amt = float(miktar)
            if amt <= 0:
                bozuk = "miktar <= 0: " + ad
                break
            bf = birim_fiyat(ad, m, m["tum"])
            fiyat = 0.0 if (bf is None or used <= 0) else bf * used / amt
            alanlar += [temiz(ad), say(amt), temiz(birim), say(fiyat)]
        if bozuk:
            atla.append((r["title"], bozuk))
            continue
        satirlar.append(";".join(alanlar))
        slugler.append(temiz(r["title"]) + ";" + slug)
    if maxv == 999:
        v18 = open(glob.glob(os.path.join(MIG, "V18__*.sql"))[0], encoding="utf-8").read()
        if "CONCAT(slug, '-cizim.jpg')" not in v18:
            print("UYARI: V18 beklenen bicimde degil, cizim_slug.txt elle kontrol et")
    yol = os.path.join(VERI, "tarifler.txt")
    eski = os.path.join(VERI, "yedek", "tarifler.eski.txt")
    cikis = yol if maxv == 999 else os.path.join(VERI, "tarifler.deneme.txt")
    if maxv == 999 and os.path.exists(yol) and not os.path.exists(eski):
        shutil.copyfile(yol, eski)
    with open(cikis, "w", encoding="utf-8", newline="\n") as f:
        f.write("\n".join(satirlar) + "\n")
    if maxv == 999:
        with open(os.path.join(VERI, "cizim_slug.txt"), "w", encoding="utf-8", newline="\n") as f:
            f.write("\n".join(slugler) + "\n")
    for ad, neden in atla:
        print("ATLANDI:", ad, "-", neden)
    print("%d tarif yazildi" % len(satirlar))


if __name__ == "__main__":
    main()
