# NTP savunma haritası — 31 dosyayı değil 7 çıktıyı anlat

Kural: Hoca dosya saymaz, **izlence çıktılarını** sorar. Her çıktı için 1 dosya göster.
`ui/` (13 dosya, Swing) izlence dışı. Savunmada "ek olarak, aynı sınıflar iki arayüzde çalışıyor" de.

## 1. Tek dosya ile başla: `model/Yemek.java` (117 satır)

| Çıktı | Dosya : satır | Tek cümle |
|---|---|---|
| Sınıf, nesne, kurucu | `Yemek.java:19` | Kurucu porsiyonu kontrol eder, hatalı nesne oluşmaz. |
| Kapsülleme | `Yemek.java:12` (`private final int id`) | Alan private. Dışarıdan yalnız getter ile okunur. |
| Soyut sınıf | `Yemek.java:8, 31, 34` | `Yemek` soyut. `tur()` ve `bilgiYazdir()` gövdesiz. |
| Arayüz | `Puanlanabilir.java:6` ← `Yemek.java:8` | `Yemek` puan verme sözleşmesini uygular. |
| Kalıtım | `Corba.java:5`, `AnaYemek.java:5`, `Tatli.java:5` | Üç alt sınıf `extends Yemek`. |
| Çok biçimlilik + override | `Corba.java:11-17` | Aynı `tur()` çağrısı her yemekte başka sonuç verir. |
| Bileşim | `Yemek.java:52-56` | Yemek içinde `Malzeme` listesi var. "Yemek malzemeden oluşur." |

## 2. İstisna (hafta 12)

| Ne | Dosya : satır |
|---|---|
| Özel istisna | `hata/GecersizGirdiException.java:4` (`extends Exception`) |
| `throw` | `Yemek.java:23` (porsiyon < 1), `Yemek.java:71` (puan 1-5 dışı) |
| `try-catch-finally` | `servis/SiparisDeposu.java:30-52` (dosya hata olsa da kapanır; kapatma hatası artık yutulmaz, `IOException` olarak çıkar) |

## 3. Koleksiyon, static, paket (hafta 5, 13)

- `ArrayList<Yemek>`: `DosyaIslemleri.java:77-78` (`yemekleriYukle`). Kayıt `yol.tmp` dosyasına yazılır, sonra taşınır (yarım dosya kalmaz).
- `HashMap<String, Malzeme>`: `AlisverisListesi.java:16`. Aynı malzeme tek satırda toplanır (2 yemekte süt → tek satır).
- `static`: `Dolap.java:23` (`durumBul`), `Dogrulama.java` (hepsi static).
- Paket: `model` (veri), `servis` (iş), `hata` (istisna), `ui` (pencere).

## 4. Test + doküman (çıktı 7)

- `test.bat` → `Toplam: 53  Basarisiz: 0`, sonra `11 test, 0 hata`, `26 test, 0 hata`, `21 test, 0 hata`. Hocaya canlı çalıştır.
- `README.md` → "Kod nerede" tablosu.

## 2 dakikalık konuşma

1. "Sofra: tarif seç, eksik malzemeyi gör, sepete ekle, sipariş ver."
2. "`Yemek` soyut sınıf. Çorba, ana yemek, tatlı ondan türer." (`Yemek.java` aç.)
3. "Her yemek kendi `tur()` metodunu yazar. Liste `Yemek` tipinde, davranış alt sınıftan gelir." (çok biçimlilik)
4. "Hatalı giriş `GecersizGirdiException` fırlatır. Dosya işlemi `finally` ile kapanır."
5. "Alışveriş listesi `HashMap` ile aynı malzemeyi toplar."
6. "7 test sınıfı var: 53 + 11 + 26 + 21 + 20 + 18 + 16 test, hepsi geçiyor." (`test.bat` çalıştır.)

## Hocanın sorabileceği 6 soru (cevabı kendi cümlenle yaz)

1. `Yemek` neden `abstract`? `new Yemek(...)` yazsan ne olur?
2. `Puanlanabilir` neden `interface`, neden soyut sınıf değil?
3. `finally` olmasa ve dosya yazarken hata çıksa ne olur?
4. `private` alanı kaldırıp `public` yapsan hangi kontrol atlanır?
5. `Corba` listesini `ArrayList<Yemek>` içine koymak neden çalışır?
6. `HashMap` yerine `ArrayList` kullansan alışveriş listesinde ne bozulur?

## Açıkça söyle (saklama)

- Swing derste yok. Ek özellik.
- Puanlar `veri/puanlar.txt` dosyasına kaydedilir (`servis/PuanDeposu.java`, 2026-11-28 gece eklendi; ilk puandan sonra dosya oluşur).
- Test sayısı arttı: `test.bat` şimdi `Toplam: 53` + `DolapTestleri` 11 + `KayitTestleri` 26 test verir (kapı toplamı: 53 + 37). Hocaya canlı çalıştırınca sayılar bunlardır.
