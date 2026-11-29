# Rol 1 Debugger: payımı nasıl anlatırım

## Payın
`model` ve `hata` paketleri ile `Testler` sende. Benzetme: depo. Model veriyi tutar, hata paketi bu veriyi kapıda kontrol eder.

## Dosyalar
- `model/Yemek.java`: soyut ata sınıf, porsiyon, puan, maliyet
- `model/Corba.java`, `AnaYemek.java`, `Tatli.java`: yalnız `tur()` ve yazdırma farkı
- `model/Malzeme.java`, `DolapUrunu.java`, `MarketUrunu.java`: veri sınıfları
- `model/Puanlanabilir.java`: puan sözleşmesi (arayüz)
- `hata/Dogrulama.java`: metin ve sayı kontrolü (A11)
- `hata/GecersizGirdiException.java`: projenin kendi hata türü
- `test/sofra/Testler.java`: `check()` ile OK/HATA yazan testler

## 1 dakikada anlat
Model katmanı programın deposu. `Yemek` soyut sınıftır, tek başına nesne olmaz. Alt sınıflar `Corba`, `AnaYemek`, `Tatli` ortak kodu miras alır. Her biri kendi `tur()` metnini yazar. Alanlar `private`. Yanlış veri kurucuda `GecersizGirdiException` ile durur. Bu hata `Exception`'dan türer, yani checked'tir: çağıran `try-catch` yazar. `Testler` bunları JUnit olmadan, düz `main` ile dener.

## Kodda göster
- `Yemek.java:15`: `private int porsiyon`, dışarıdan değişmez (kapsülleme)
- `Yemek.java:8` ve `:31`: `abstract class` ve gövdesiz `tur()`
- `TarifDeposu.java:48`: `y.tur()` çağrısı, çok biçimlilik
- `Dogrulama.java:17`: `metinKontrol`, hata fırlatma

## Hoca sorarsa
1. **Kapsülleme nedir?** Alanı `private` yapıp erişimi kurucu ve getter ile kontrol etmek. `Yemek`'te `setPorsiyon` yok.
2. **`y.tur()` çok biçimliliği nasıl gösterir?** `y` tipi `Yemek`, nesne `Corba` olabilir. Java çalışırken nesnenin kendi `tur()` metodunu çağırır.
3. **`Yemek` neden `abstract`, `tur()` neden gövdesiz?** Düz `Yemek` nesnesi olmaz. Gövdesiz `tur()` her alt sınıfı kendi gövdesini yazmaya zorlar.
4. **`GecersizGirdiException` checked mi?** Evet, `extends Exception`. Çağıran `try-catch` yazar ya da `throws` ile bildirir. C#'ta böyle zorunluluk yok.
5. **`Yemek corba = new Corba(...)`: stack ve heap?** `corba` referansı stack'te, nesne heap'te. Metot bitince referans gider; kimse tutmuyorsa çöp toplayıcı nesneyi siler.

## Dürüst söyle
- `metinKontrol` yalnız `;` engeller, `|` engellemez (`Dogrulama.java:21`). Adında `|` olan kayıt dosyayı bozabilir.
- Arama `ç` harfini `c` yapmaz: "corba" yazan "çorba"yı bulamaz (`Dogrulama.java:12-14`).
- Kurucudan sonra hata veren satır bir `id` harcar. Id'ler ardışık olmayabilir (`Yemek.java:26-27`).
