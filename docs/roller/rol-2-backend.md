# Rol 2 Backend: payımı nasıl anlatırım

## Payın
`servis` paketi ve konsol `Main` sende. Benzetme: mutfak. Servis hesabı ve dosya işini yapar, pencere çizmez.

## Dosyalar
- `servis/DosyaIslemleri.java`: tarif dosyası okuma, `guvenliYaz` (A1, A9)
- `servis/TarifDeposu.java`: tarif listesi, `ara` (A4)
- `servis/Dolap.java`: dolap, `durumBul`, öneri, `siparistenEkle` (A5, A6, A14)
- `servis/AlisverisListesi.java`: aynı malzemeyi birleştirir (A7)
- `servis/PuanDeposu.java`: puanları dosyaya yazar (A10)
- `servis/SiparisDeposu.java`, `Siparis.java`: sipariş kaydı
- `servis/FiyatKaynagi.java`: market fiyat dosyası
- `ui/Main.java`: konsol menüsü
- Servis testleri: `DolapTestleri`, `SiparisDolapTestleri`, `KayitTestleri`, `DolapSepetTestleri`, `FiyatKaynagiTestleri`

## 1 dakikada anlat
Servis katmanı işi yapar. Dosyadan tarifi okur, malzemeleri toplar, dolabı yönetir. Dosyaya yazarken önce `.tmp` dosyasına yazar. Yazma yarıda kalırsa asıl dosya bozulmaz. `HashMap` aynı ad ve birimdeki malzemeyi tek satırda toplar. C#'taki `Dictionary` gibi. `ara` metodunun iki sürümü var: biri adla, biri kategori ve puanla arar.

## Kodda göster
- `DosyaIslemleri.java:56`: `ATOMIC_MOVE`, taşıma ya tam olur ya hiç olmaz
- `SiparisDeposu.java:40`: `finally` ve `close()` hatası
- `AlisverisListesi.java:16`: `HashMap<String, Malzeme>` ve anahtar
- `Dolap.java:139-140`: kopya liste gerçek listeyle yer değiştirir

## Hoca sorarsa
1. **`guvenliYaz` neden önce `.tmp`'ye yazar?** Yazma yarıda kalırsa asıl dosya sağlam kalır. Başarılı olunca dosya yerine taşınır.
2. **`SiparisDeposu.ekle`'de `close()` hatası neden yutulmaz?** `close()` son tamponu yazar, hata veri kaybıdır. Önceki hata varsa `addSuppressed` ile ona eklenir.
3. **`AlisverisListesi` neden `HashMap`, `TarifDeposu` neden `ArrayList`?** `HashMap` anahtarla "bu malzeme var mı" sorusunu tek adımda yanıtlar. `ArrayList` yemekleri sıralı tutar.
4. **Aşırı yükleme ile ezme farkı?** Aşırı yüklemede aynı sınıfta aynı ad, farklı parametre var: `ara(String)` ve `ara(String, double)`. Ezmede alt sınıf aynı imzayı yeniden yazar: `Corba.tur()`.
5. **`Yemek.sayac` neden `static`?** `static` alan sınıfa aittir. Her yeni yemekte tek sayaç artar ve id'yi verir.

## Dürüst söyle
- Birim çevirme yok. "2 su bardağı" ile "300 g" ayrı satır olur.
- "Elimdekiyle ne pişirebilirim" miktara bakmaz. Dolapta 1 yumurta varsa 3 yumurtalı tarif de çıkar.
- Puanlar yemek adıyla saklanır. Aynı adlı iki yemekte puanlar karışabilir.
