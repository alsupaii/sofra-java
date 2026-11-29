# Fetch recipe facts (name, yield, ingredient lines) from JSON-LD. Usage: python -I tarif_cek.py out.json
import json, re, sys, time, urllib.request
UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Safari/537.36"
SITES = ["https://www.nefisyemektarifleri.com/%s/", "https://yemek.com/tarif/%s/", "https://www.lezzet.com.tr/yemek-tarifleri/%s"]
LISTE = "veri/yeni-liste.txt"

def recipe(html):
    for m in re.finditer(r'<script[^>]*ld\+json[^>]*>(.*?)</script>', html, re.S):
        try: d = json.loads(m.group(1))
        except ValueError: continue
        stack = [d]
        while stack:
            x = stack.pop()
            if isinstance(x, list): stack += x
            elif isinstance(x, dict):
                t = x.get("@type")
                if t == "Recipe" or (isinstance(t, list) and "Recipe" in t):
                    return x
                stack += list(x.values())

def get(url):
    time.sleep(1)
    try:
        return urllib.request.urlopen(urllib.request.Request(url, headers={"User-Agent": UA}), timeout=20).read().decode("utf8", "replace")
    except Exception as e:
        return None

out = {}
for line in open(LISTE, encoding="utf8"):
    tur, ad, et, slug = line.strip().split(";")
    for s in SITES:
        url = s % slug
        h = get(url)
        r = recipe(h) if h else None
        if r and r.get("recipeIngredient"):
            out[slug] = {"ad": ad, "url": url, "name": r.get("name"), "yield": r.get("recipeYield"), "ing": r["recipeIngredient"]}
            break
    else:
        out[slug] = None
    print(slug, out[slug] and out[slug]["url"])
json.dump(out, open(sys.argv[1], "w", encoding="utf8"), ensure_ascii=False, indent=0)
