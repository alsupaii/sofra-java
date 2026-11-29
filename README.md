# Sofra (pencere + konsol) - israfi azaltan akilli mutfak asistani

BLP 203 nesne tabanli programlama odevi. Sofra Spring Boot uygulamasinin sade, satir satir anlatilabilir surumu.
Saf Java. Framework, Maven, record, enum ve stream yok. Lambda neredeyse yok: `PuanDeposu`'nda 2 `computeIfAbsent(... k -> ...)` ve `Pencere`'de 1 metot referansi (`dolapPaneli::siparistenEkle`); dinleyiciler anonim ic sinif. Derleme: JDK 17 ya da ustu.

Fikir: Saglikli yemek tarifini sec, malzemesini marketten siparis et (ilk amac: sagliksiz urun yememek). Ek olarak israfi azaltir: Dolaptaki urunun son kullanma tarihi yaklasinca, o urunu kullanan tarifi once pisirmeni oner.

## Kod nerede

Kodun tamami `src/sofra/` icinde: 31 Java dosyasi, yaklasik 4.180 satir. Diger klasorler kod degildir.

| Klasor | Ne var |
|---|---|
| `src/sofra/model/` | Yemek, Corba, AnaYemek, Tatli, Malzeme, DolapUrunu |
| `src/sofra/servis/` | Dolap, AlisverisListesi, Siparis, SiparisDeposu, TarifDeposu, DosyaIslemleri |
| `src/sofra/hata/` | GecersizGirdiException, Dogrulama |
| `src/sofra/ui/` | Pencere, SepetPaneli, DolapPaneli, Tema ve diyaloglar |
| `test/sofra/` | Testler (7 test sinifi: 53 + 11 + 26 + 21 + 20 + 18 + 16 test) ve ekran goruntusu uretici |
| `veri/` | tarifler, dolap, siparisler (`veri/yedek/` = eski kopyalar) |
| `resim/` | 88 tarif cizimi |
| `tools/` | Python betikleri: fiyat cekme, cizim uretme (Java kodu degil) |
| `docs/` | ekran goruntuleri, anlatim notlari, rol dagilimi, katilim rehberi |

Programi acan dosyalar: `ui/PencereMain.java` (pencere), `ui/Main.java` (konsol).

## Calistirma

1. `derle.bat` calistir. Cikti `Derleme tamam.` olmali. Uyari cikmaz (`-Xlint:all`).
2. `calistir.bat` calistir: Swing penceresi acilir (siyah konsol cikmaz).
   `calistir-konsol.bat` calistir: eski konsol menusu acilir.
3. `test.bat` calistir. Cikti `Toplam: 53  Basarisiz: 0`, sonra `11 test, 0 hata`, `26 test, 0 hata`, `21 test, 0 hata`, `20 test, 0 hata`, `18 test, 0 hata`, `16 test, 0 hata` olmali.
4. Ekran goruntuleri (`docs\ekran-*.png`): `java -Dfile.encoding=UTF-8 -cp out sofra.Ekran` (pencere acmadan PNG cizer).

Konsolda Turkce harf bozuksa: `chcp 65001` yaz. `calistir.bat` bunu kendisi yapar.
Programi `sofra-java` klasorunden baslat. Dosyalar goreli `veri/` yolundan okunur.

## Konsol menusu (`calistir-konsol.bat`)

| No | Islem |
|---|---|
| 1 | Tarifleri listele. Id yazarsan yemegin detayi cikar. |
| 2 | Tarif ara: ada gore ya da kategoriye gore (en az puan filtresiyle). |
| 3 | Yeni yemek ekle. `veri/kullanici_tarifleri.txt` dosyasina kaydedilir, acilista tekrar yuklenir. |
| 4 | Yemege 1-5 puan ver. |
| 5 | Alisveris listesi: birden fazla id sec, istersen kisi sayisi gir. Birlesik liste ve toplam maliyet cikar. |
| 6 | Dolabim: liste (durumlariyla) ve yeni urun ekleme (`gg.AA.yyyy`). |
| 7 | Elimdekiyle ne pisirebilirim + once bunu pisir. |
| 0 | Cikis |

Dolap durumu: `SON KULLANMA GECTI` (kalan gun < 0), `BUGUN BITIYOR` (0), `YAKINDA` (1-3), `TAZE` (4+).

## Pencere ozellikleri (`calistir.bat`)

- **Tarifler sekmesi**: arama kutusu (bos iken gri "Tarif ara..." ipucu), tarif listesi, malzeme tablosu, kisi sayisina gore miktar ve fiyat, alisveris sepeti.
- **Puan ver**: tarif kartinda 1-5 dugmesi, ortalama yaninda gorunur. Puanlar `veri/puanlar.txt` dosyasina yazilir (ilk puandan sonra dosya olusur), program kapaninca kaybolmaz.
- **Yeni yemek ekle**: ad, tur (AnaYemek/Corba/Tatli), kategori, porsiyon, "Malzeme ekle" ile istedigin kadar malzeme satiri. Hatali girdi (`;`, bos ad, sayi olmayan deger) kirmizi etikette gorunur. Kayit `veri/kullanici_tarifleri.txt` dosyasina yazilir, liste yenilenir, yeni yemek secilir.
- **Dolabim sekmesi**: `veri/dolap.txt` tablosu. Durum hucresi renkli: kirmizi = suresi gecti, turuncu = 0-3 gun, yesil = taze. Urun ekle, secileni sil, dosyaya kaydet.
- **Kullanim kolayligi**: "Temizle" doluysa `Sepette N kalem var. Temizlensin mi?` diye sorar. Sepet ve Dolabim bosken tablonun yaninda bos durum yazisi gorunur. Kisi sayisi tarif basina hatirlanir (yalniz o oturumda, dosyaya yazilmaz).
- **Elimdekiyle ne pisirebilirim**: butun malzemesi dolapta olan tarifler. Tarihi en yakin urunu kullanan tarif basta ve "Once bunu pisir" etiketli.

## Sinif agaci


```
sofra
|-- model
|   |-- Yemek (abstract, implements Puanlanabilir)
|   |   |-- Corba
|   |   |-- AnaYemek
|   |   `-- Tatli
|   |-- Puanlanabilir (interface)
|   |-- Malzeme
|   |-- MarketUrunu (fiyat-magaza.txt satiri, degismez)
|   `-- DolapUrunu
|-- servis
|   |-- TarifDeposu
|   |-- AlisverisListesi
|   |-- DosyaIslemleri
|   |-- Siparis, SiparisDeposu (sepet -> veri/siparisler.txt)
|   |-- FiyatKaynagi (veri/fiyat-magaza.txt, yalniz gosterim)
|   `-- Dolap
|-- hata
|   |-- GecersizGirdiException (checked)
|   `-- Dogrulama (ortak kontrol metotlari)
|-- ui
|   |-- Main              (konsol, calistir-konsol.bat)
|   |-- PencereMain       (pencereyi acar, calistir.bat)
|   |-- Pencere           (JFrame; sekmeler ve yerlesim)
|   |-- SepetPaneli       (sag sutun: sepet, Siparis ver, Siparislerim)
|   |-- TarifKartiPaneli  (tarif karti, Sepete ekle)
|   |-- Bildirim          (mesaj, siparis onayi, tablo penceresi)
|   |-- YeniYemekDialog   (JDialog; kaydet() mantigi pencere olmadan da cagrilir)
|   |-- DolapPaneli       (JPanel; Dolabim sekmesi)
|   |-- OneriDialog       (JDialog; Elimdekiyle ne pisirebilirim)
|   |-- PuanSatiri        (JPanel; Puanlanabilir arayuzunu kullanir)
|   |-- MalzemeModeli, TarifHucresi, Tema (tablo modeli, liste cizici, renkler)
`-- Testler (test/sofra/Testler.java)
```

## Hangi sinif hangi konuyu gosterir

Hafta numaralarini ders planindan doldur. Dogrulamadim: yalniz "paket = 5. hafta" bilgisi verildi.

| Sinif / yapi | Konu |
|---|---|
| `sofra.model`, `sofra.servis`, `sofra.hata`, `sofra.ui` | paketler (5. hafta) |
| `Malzeme`, `DolapUrunu` | kapsulleme: private alan, getter, kontrollu setter |
| `MarketUrunu` | kapsulleme: `private final` alan, kurucuda dogrulama, `GecersizGirdiException` |
| `FiyatKaynagi` | koleksiyon (`HashMap<String, ArrayList<MarketUrunu>>`), dosya okuma, bozuk satiri atlama |
| `Yemek` + `Corba`, `AnaYemek`, `Tatli` | kalitim, soyut sinif, soyut metot, override (`bilgiYazdir`, `tur`) |
| `Puanlanabilir` | arayuz (interface) |
| `Yemek.sayac` | static alan |
| `TarifDeposu.ara(...)` iki surum | metot asiri yukleme (overloading) |
| `GecersizGirdiException` | kendi istisna sinifin, checked exception |
| `Main` | try-catch (her hata turu icin ayri catch), switch |
| `DosyaIslemleri` | dosya okuma/yazma, try-with-resources, multi-catch |
| `AlisverisListesi` | HashMap, anahtar uretme |
| `Dolap` | if / else if zinciri, ArrayList dongusu |
| `Pencere`, `YeniYemekDialog`, `OneriDialog`, `DolapPaneli`, `PuanSatiri` | kalitim (JFrame/JDialog/JPanel), anonim ve adlandirilmis ic sinif dinleyicileri |
| `DolapPaneli.DurumCizici` | polimorfizm: `DefaultTableCellRenderer` ezilir |
| `PuanSatiri` -> `Puanlanabilir` | arayuz uzerinden kullanim |
| `YeniYemekDialog` | istisna mesaji arayuzde gosterilir, program cokmez |

## Veri

- `veri/tarifler.txt`: 88 tarif (63 AnaYemek, 7 Corba, 18 Tatli) ve 862 malzeme satiri. 58 tarif Sofra projesinin SQL migration dosyalarindan gelir. 30 tarif yemek.com ve lezzet.com.tr'den gelir. Bu 30 tarifte yalniz olgu alinir: malzeme, miktar, birim, porsiyon. Metin kopyalanmaz. Kaynaklar: `veri/yeni-kaynak.md`. Yedekler `veri/yedek/` icinde.
- Kategori: Sofra etiketlerinden (etli, tavuklu, balik, sporcu, tatli, saglikli, vegan). Adinda "corba" gecen `Corba`, tatli etiketlisi `Tatli`, gerisi `AnaYemek`. Etiketi olmayan = `genel`.
- Fiyat: marketfiyati.org.tr verisinden ortalama alinir (Kasim 2026). Fiyatlar yaklasiktir. Market fisi degildir. Her malzeme icin en ucuz urun secilir. Birim fiyat = urun fiyati / paket gram (ml, adet) x tarifteki miktar. Cevirme tahminleri (bardak, kasik, adet agirligi) `veri/fiyat-yeni-not.md` icinde. Magaza satirlari `veri/fiyat-magaza.txt` icinde. Bu dosya artik tarif kartinda gosterim icin okunur: malzeme satiri secilince tablonun altinda `Fiyat kaynagi: ...` etiketi urunu, marketi ve fiyati yazar (yalniz gosterim; toplam maliyeti etkilemez). `python -I tools/fiyat_kontrol.py` fiyatlari denetler ve `SONUC: TAMAM` yazar.
- **Fiyat yok** (birimFiyat = 0): 862 satirin 282'si. Bu satirlar 40 ayri malzemedir. Tuz, yag, baharat, su gibi temel malzemeler alisveris maliyetine girmez. Bazi taze otlar ve nadir urunler icin urun eslemesi yoktur. Toplam maliyet bu satirlari saymaz. Ekranda "fiyati olmayan N satir sayilmadi" yazar.
- Resim: `resim/` icinde 88 tarif cizimi var. Cizimleri biz urettik (Python PIL, `tools/cizim_yeni_*.py`). Webden fotograf kullanilmaz. Hicbir resim baska siteden alinmadi.
- `veri/dolap.txt`: 6 ornek urun, tarihli. Dolap tarihleri Kasim 2026 icin ayarlidir. Tarihler gecince `YAKINDA` gostermez. Menu 6 ile yeni tarihli urun ekle ya da dosyayi duzenle.
- `veri/siparisler.txt`: kayitli siparisler. Sepet paneli bu dosyayi yazar. Dosya ilk siparisle olusur.

Dosya bicimi: her satir `;` ile ayrilir. `;` iceren ad kabul edilmez.
- Yemek: `tur;ad;kategori;porsiyon;malzemeSayisi;(ad;miktar;birim;birimFiyat)...`
- Dolap: `ad;miktar;birim;gg.AA.yyyy`

Bozuk satir atlanir. Sayisi ekrana yazilir.

## Bilinen Sınırlar

- Market verisi 69 satir; kaynagi olmayan malzemede 'Market verisi yok' yazar. Uygulama marketler arasinda fiyat karsilastirmaz ve marka secimi yapmaz, yalniz fiyatin hangi urunden geldigini gosterir.
- Birim cevirme yok. "2 su bardagi" ile "300 g" ayni malzeme olsa bile ayri satir olur. Ayni ad + ayni birim toplanir.
- Eslesme tam ada gore yapilir (kucuk/buyuk harf ve Turkce `I/i` farki yok sayilir). "Domates" ile "Cherry domates" ayri.
- Sepet dolabi bilir ama birim cevirmez: urun dolapta ayni birimle ve yeterli miktarda varsa kutu bos baslar, aksi halde Dolapta sutunu miktari gosterir ve karar kullanicidadir.
- "Elimdekiyle ne pisirebilirim" onerisi (sepetten ayri) miktara bakmaz. Dolapta 1 yumurta varsa 3 yumurtali tarif de "pisirilebilir" cikar. Son kullanma tarihi gecmis urun sayilmaz.
- Puanlar yemek adiyla saklanir. Ayni adli iki yemek varsa puanlar karisabilir.
- Tek kullanici. Pencere tek dil (Turkce) ve sabit boyutlu diyaloglar kullanir. Yeni yemekler `AnaYemek`/`Corba`/`Tatli` ile sinirli.
- Dosya yolu `veri/` goreli. Baska klasorden baslatirsan tarifler yuklenmez.
