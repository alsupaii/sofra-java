# fiyat-yeni notu (2026-11-28)

Araç: `tools/fiyat_yeni.py` (Sofra `harvest_prices.py` içe aktarılır; `accepts/search/grams` aynı). Kaynak: marketfiyati.org.tr, Sofra'nın konumu (LAT/LON/DIST). 113 istek (üst sınır 250), saniyede 1, kelime başına <=3 sayfa. `fetch` ham veriyi proje dışına yazar; `build` istek atmaz.
Fiyat kuralı: kelime başına filtreyi geçen EN UCUZ birim fiyatlı (TL/g, TL/ml, TL/adet) ürün; tarif miktarı g/ml/adete çevrilir.

## Tahminler (kodda `YOGUNLUK`, `ADET_G`, `AVUC_G`, `KASE_G`, `DEMET`)
- Hacim: su bardağı 200 ml, çay bardağı 100 ml, yemek kaşığı 15 ml, tatlı kaşığı 10 ml, çay kaşığı 5 ml.
- Yoğunluk (g/ml, TAHMİN): un 0.55, pirinç 0.9, bulgur 0.85, kırmızı mercimek 0.95, toz şeker 0.85, tereyağı 0.95, süt/su 1.0, yağ 0.92, salça 1.1 vb. Ürün ml ile satılıyorsa (süt, yağ, limon suyu, sirke) yoğunluk gerekmez.
- Adet (orta boy, TAHMİN; küçük x0.7, büyük x1.3): domates 150 g, havuç 100, elma 180, patates 200, patlıcan 250, sivri biber 30, dolmalık 100, kırmızı biber 100, kapya 120, soğan 120, kuru incir 35, kuru kayısı 10, tavuk but 200 (kemiksiz).
- Avuç: ceviz/fındık 30 g, maydanoz 15 g (= 0.3 demet); tutam = 0.1 demet; kase yoğurt 200 g (sarımsaklı yoğurtta sarımsak fiyatı sayılmadı).
- Demet otlar (dereotu, maydanoz) ve yumurta: ürün "1 ADET" olarak satılıyor. Yumurta sarısı = 1 yumurta fiyatı (beyazı başka yerde kullanılsa da).
- "paket" birimi (krem şanti, krema, lazanya yaprağı, yulaflı bisküvi): en ucuz birim fiyatlı paketin raf fiyatı x miktar.
- Krema: bitkisel krema DIŞLANDI (süt kremasının en ucuzu alındı).

## DUZELTME (fiyat-duzelt): fiyat = TL / 1 satir-birimi
- Uygulama `Σ miktar x fiyat` hesaplar; `yeni-tarifler.txt` artik hep birim fiyat (onceki surum karisikti: toplam + birim). Eski surum: `yeni-tarifler.toplamli.txt`. 30 tarif, 198 fiyat alani degisti.
- Arac: `python -I tools/fiyat_yeni.py build` (ham veri `veri/fiyat-yeni.json`, istek yok) = `fiyatsiz.txt` yapisi + fiyat. Oncelik: (1) `tarifler.txt` ilk 58 satirdaki ayni malzeme+birim fiyati (birden cok varsa en sik); (2) piyasa en ucuz urun x (1 satir-birimi kac g/ml/adet); (3) 0.
- Elle duzeltilen (yeni dosyada): Biber salçası/tatlı kaşığı eski 0.558 (= yemek kaşığı/3) -> piyasa 1.35; Taze soğan/dal eski 29.95 (toplam/demet) -> 3.74 (eski dosyadaki diger satir).
- Kontrol: `python -I tools/fiyat_kontrol.py` (tarif toplami, ayni malzeme+birim fiyat farki, uyari <30 / >900 TL, biçim). Yeni 30 satir: fark 0, biçim hatası 0. Uyari: Ezogelin 26.28, Tarhana 17.39 (gercekten ucuz).

## ESKI 58 satirda supheli (DUZELTILMEDI, mudur karar versin)
- Ayni malzeme+birim farkli fiyat (10): Tereyağı/yk 9.3 vs 9.92; Biber salçası/yk 1.67 vs 0; Domates salçası/yk 1.22 / 1.19 / 0; Domates salçası/tk 0.41 vs 0; Tavuk but/adet kemiksiz 14.99 vs 16.49; Taze soğan/dal 29.95 (x3) / 3.74 / 0; Un/su bardağı 3.27 vs 3.45; Yoğurt/yk 3.2 vs 3.13; Yulaf ezmesi/yk 1.69 vs 1.80; Toz şeker/su bardağı 7.88 vs 7.01. (0 olanlar fiyatsiz satir.)
- Taze soğan/dal 29.95 = muhtemelen demet fiyati, dal basina degil.
- Biber salçası/tatlı kaşığı 0.558 (yemek kaşığı 1.67'nin 1/3'u; olmasi gereken ~2/3).
- Yoğurt/su bardağı 42.67 ve yemek kaşığı 3.2 (~213 TL/kg) piyasa en ucuz (~43 TL/kg) ile 5 kat ayrisiyor; yeni dosyada eski kopyalandi (Yayla corbasi 2 bardak = 85 TL).
- Toplami < 30 TL: Ispanaklı omlet 27.44, Patates yemeği 27.31, Yeşil mercimek yemeği 22.70, Etsiz nohut yemeği 15.61 (kisi sayisi 1-4; fiyatsiz/eksik satir olabilir).
- Önceki surumdeki "Dana kuşbaşı 300 g = 0.65" kaygisi yersiz: 0.65 TL/g birim fiyat, dogru.

## Fiyatı 0 kalan satırlar (322 satırdan 95)
- Baharat/tuz/su, 88 satır (Sofra `tarifler.txt` davranışı: 0): Su, Tuz, Karabiber, Kimyon, Pul biber, Toz kırmızı biber, Kekik, Sumak, Nane, Kuru nane, Defne yaprağı, Karanfil, Kabartma tozu, Vanilin, Vanilya.
- Diğer, 7 satır:
  - Et suyu (su bardağı): ev yapımı et suyu/tablet; ürün seçilmedi.
  - Bayat ekmek içi (adet): artık malzeme.
  - Portakal kabuğu (adet): portakalın yan ürünü.
  - Arorot (yemek kaşığı): aramada ürün çıkmadı (0 ham ürün).
  - Bal kabağı (kg): aramada yalnız bebek maması çıktı.
  - Keçi sütü (su bardağı): yalnız sabun ve bebek maması çıktı.
  - Manda sütü (su bardağı): yalnız manda sütlü yoğurt çıktı.
- Anahtar tablosu 65 giriş (70-90 hedefi altında: baharat girişleri bilerek yok, brief 0 bırak diyor).


## ORTALAMA (fiyat-ortalama brief)
- Fiyat kurali DEGISTI: kelime basina filtreyi gecen urun-depo ciftlerinin birim fiyat ORTALAMASI (en ucuz degil). Medyanin (median_low) 3 katindan pahali ya da 1/3'unden ucuz olan cikarildi. Eski dosyadan gelen (58 satir) fiyatlar oncelikli oldugu icin onlar eski (en ucuz) kuralda kaldi; ornegin Yumurta/Sut eski 5.27/6.5, piyasa ortalamasi 11.0/13.8 (iki kat; dokunulmadi).
- Yedekler: yeni-tarifler.enucuz.txt (en ucuz surum), tarifler.oncekibirlestirme.txt. tarifler.txt = tarifler.58.txt + yeni-tarifler.txt (88 satir).
- Yogurt: 3 istek (75 ham urun), baslikta "yogurt", paket 500-1500 g, "suzme" dislandi (ayri anahtar; dahil olunca 28.8 TL/bardak). 50 urun-depo, ort 0.1219 TL/g; su bardagi = 200 g = 24.38 TL (eski 42.67), yemek kasigi 15 g = 1.83, cay bardagi 12.19.
- esitle (`python -I tools/fiyat_yeni.py esitle`): tarifler.58.txt'te ayni malzeme+birim tek fiyat (sifir-disi medyan; Taze sogan/dal elle 3.74375 - 29.95 demet fiyati). 10 cift (Tereyagi/yk, Biber salcasi/yk, Domates salcasi/yk+tk, Tavuk but/adet kemiksiz, Taze sogan/dal, Un/su bardagi, Yogurt/yk, Yulaf ezmesi/yk, Toz seker/su bardagi) + Yogurt su bardagi/cay bardagi piyasadan + Biber salcasi/tatli kasigi = yemek kasigi x 2/3 (1.1154).
- Birlestirme kontrolu 58'de 0 kalan baska satirlari da yakaladi (yeni dosyada fiyatli): Sivi yag yk/su b./cay b., Zeytinyagi yk/cay b., Un yk, Toz seker yk, Maydanoz demet: 58'deki 0 -> yeni dosyadaki fiyata esitlendi (58'de 56 satir degisti). Bu kasitli: kabul olcutu "tum dosyada tek fiyat".
- Hala duzeltilmemis: Taze sogan/adet 29.95 (Mercimek koftesi, 5 adet = 150 TL), Domates salcasi/tatli kasigi 0.4066 (yk/3, olmasi gereken ~2/3), Tarhana corbasi 22.15 (<30 uyari).
- Yeni fiyat toplamlari (once -> sonra): Etli guvec 295.05 -> 339.15; Tas kebabi 558.04 -> 560.38; Dugun corbasi 352.05 -> 352.18; Baklava 547.08 -> 803.02; Cheesecake 513.41 -> 676.26; Yayla corbasi 122.35 -> 106.26 (yogurt 85 -> 48.8, ama 58'deki 0 olan zeytinyagi/tereyagi satirlari fiyatlandi).

### Ortalanan urun sayisi (malzeme: kalan/toplam urun-depo)
- aşurelik buğday: 8/8 urun-depo ortalandi (ort 0.06091 TL/birim)
- bamya: 6/6 urun-depo ortalandi (ort 0.43270 TL/birim)
- beyaz peynir: 59/61 urun-depo ortalandi (ort 0.45418 TL/birim)
- bezelye: 11/12 urun-depo ortalandi (ort 0.16275 TL/birim)
- sivri biber: 5/6 urun-depo ortalandi (ort 0.10837 TL/birim)
- dolmalık biber: 1/1 urun-depo ortalandi (ort 0.13167 TL/birim)
- kırmızı biber: 1/2 urun-depo ortalandi (ort 0.15300 TL/birim)
- kapya biber: 2/2 urun-depo ortalandi (ort 0.12445 TL/birim)
- biber salçası: 25/25 urun-depo ortalandi (ort 0.19638 TL/birim)
- domates salçası: 34/36 urun-depo ortalandi (ort 0.13148 TL/birim)
- brokoli: 2/3 urun-depo ortalandi (ort 0.42823 TL/birim)
- bulgur: 44/47 urun-depo ortalandi (ort 0.05487 TL/birim)
- buğday nişastası: 9/9 urun-depo ortalandi (ort 0.16509 TL/birim)
- mısır nişastası: 9/9 urun-depo ortalandi (ort 0.12020 TL/birim)
- ceviz: 19/23 urun-depo ortalandi (ort 0.80902 TL/birim)
- dana kıyma: 11/11 urun-depo ortalandi (ort 0.75657 TL/birim)
- dana kuşbaşı: 9/9 urun-depo ortalandi (ort 0.85590 TL/birim)
- kuzu gerdan: 1/1 urun-depo ortalandi (ort 0.79900 TL/birim)
- dereotu: 1/1 urun-depo ortalandi (ort 19.95000 TL/birim)
- maydanoz: 3/3 urun-depo ortalandi (ort 20.78333 TL/birim)
- domates: 11/12 urun-depo ortalandi (ort 0.08701 TL/birim)
- domates püresi: 7/7 urun-depo ortalandi (ort 0.11235 TL/birim)
- elma: 28/29 urun-depo ortalandi (ort 0.07522 TL/birim)
- tereyağı: 73/73 urun-depo ortalandi (ort 0.91433 TL/birim)
- antep fıstığı: 20/20 urun-depo ortalandi (ort 1.71388 TL/birim)
- fındık: 8/8 urun-depo ortalandi (ort 1.08898 TL/birim)
- galeta unu: 9/9 urun-depo ortalandi (ort 0.11727 TL/birim)
- havuç: 5/6 urun-depo ortalandi (ort 0.04009 TL/birim)
- süt: 27/27 urun-depo ortalandi (ort 0.06892 TL/birim)
- krem şanti: 14/14 urun-depo ortalandi (ort 0.45146 TL/birim)
- krema: 29/29 urun-depo ortalandi (ort 0.36952 TL/birim)
- kuru incir: 7/7 urun-depo ortalandi (ort 0.60279 TL/birim)
- kuru kayısı: 8/8 urun-depo ortalandi (ort 0.65598 TL/birim)
- kuru üzüm: 14/14 urun-depo ortalandi (ort 0.29063 TL/birim)
- kırmızı mercimek: 26/26 urun-depo ortalandi (ort 0.11497 TL/birim)
- kırık pirinç: 6/6 urun-depo ortalandi (ort 0.03140 TL/birim)
- pirinç: 29/30 urun-depo ortalandi (ort 0.11042 TL/birim)
- pirinç unu: 11/11 urun-depo ortalandi (ort 0.23862 TL/birim)
- labne: 50/50 urun-depo ortalandi (ort 0.42971 TL/birim)
- lazanya: 5/5 urun-depo ortalandi (ort 0.34857 TL/birim)
- limon suyu: 8/8 urun-depo ortalandi (ort 0.17042 TL/birim)
- margarin: 68/68 urun-depo ortalandi (ort 0.25020 TL/birim)
- patates: 8/8 urun-depo ortalandi (ort 0.04433 TL/birim)
- patlıcan: 12/16 urun-depo ortalandi (ort 0.13517 TL/birim)
- pudra şekeri: 11/11 urun-depo ortalandi (ort 0.18033 TL/birim)
- yoğurt: 50/50 urun-depo ortalandi (ort 0.12191 TL/birim)
- süzme yoğurt: 19/19 urun-depo ortalandi (ort 0.23262 TL/birim)
- sirke: 7/9 urun-depo ortalandi (ort 0.18823 TL/birim)
- kuru soğan: 4/4 urun-depo ortalandi (ort 0.03218 TL/birim)
- spagetti: 23/24 urun-depo ortalandi (ort 0.06992 TL/birim)
- tahin: 27/35 urun-depo ortalandi (ort 0.26880 TL/birim)
- tam buğday unu: 8/8 urun-depo ortalandi (ort 0.05842 TL/birim)
- tavuk but: 1/1 urun-depo ortalandi (ort 0.13900 TL/birim)
- tarhana: 5/5 urun-depo ortalandi (ort 0.30479 TL/birim)
- toz şeker: 35/35 urun-depo ortalandi (ort 0.05313 TL/birim)
- yulaflı bisküvi: 14/14 urun-depo ortalandi (ort 0.26251 TL/birim)
- yumurta: 46/46 urun-depo ortalandi (ort 11.00607 TL/birim)
- bitter çikolata: 25/25 urun-depo ortalandi (ort 1.35031 TL/birim)
- ayçiçek yağı: 59/59 urun-depo ortalandi (ort 0.11943 TL/birim)
- zeytinyağı: 80/81 urun-depo ortalandi (ort 0.39013 TL/birim)
- un: 32/32 urun-depo ortalandi (ort 0.04161 TL/birim)

## Müdür düzeltmesi (2026-11-28)
Ortalama dondurulmuş ürünle şişti; kaynağa göre elle: Brokoli 0.09 TL/g (Hakmar 1 kg = 89.95), Bamya 0.22 TL/g (BİM 450 g = 99), Eritilmiş tereyağı 0.62 TL/g (= Tereyağı). Yedek: veri/tarifler.oncebrokoli.txt.
