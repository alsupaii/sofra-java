# SONRA (ilk teslimden sonra)

Bu liste kapsam disi. Teslimden once eklenmez.

- Yonetici rolu: tarif silme ve duzenleme, kullanici tarifini onaylama.
- Birim cevirme: su bardagi, yemek kasigi, g, kg, ml. Birlesik listede tek satir.
- Bulanik eslesme: "domates" ile "cherry domates" ya da yazim hatasi. Dolap onerisi icin.
- Miktara bakan dolap onerisi (dolapta yeterli miktar var mi).
- (Yapıldı 2026-11-28 gece: puanlar `veri/puanlar.txt` dosyasına kaydedilir.)
- Dolap "-" düğmesi: 0,5 kg ürün 1 azaltınca satır onaysız silinir (bulgu B8). Davranış kararı Samet'in.
- Bozuk-satır kilidi yalnız açılışta hesaplanır; dosya elle düzelse bile uygulama yeniden başlayana dek kaydet kilitli (bulgu-2 C4).
- Testler: `close()` hatası senaryosu test edilmiyor; `YeniYemekDialog`/`Main`/`DolapPaneli` korumaları test dışı (bulgu-2 C5a-b).
- `DolapPaneli(String)` tek parametreli kurucu yalnız testte kullanılıyor, tarifleri yeniden yükler (bulgu-2 C6).
- Pencere kapanırken kaydedilmemiş dolap için uyarı yok (bulgu B9). Davranış kararı Samet'in.
- Veride dakika alani (tarif suresi) yok; arayuz tur/kategori/kisi gosterir.
- Dolap tarihlerini calisma tarihine gore otomatik uretme (ornek dosya tazelenir).
- README "Veri" bölümünün alt kısmı (fiyat yok listesi, 29 tarif, 245 satır) eski ölçüm; savunmadan önce baştan yaz.
- Zayıf çizimler: domates/brokoli çorbası ve mantıda beyaz "C" girdap; su böreği, yayla/tarhana; kazandibi-trileçe-cheesecake benzer.
- Kalan garip fiyatlar: Taze soğan/adet 29.95; eski 58'de Yumurta ve Süt en ucuz fiyatta; Yayla çorbası 106 TL; Baklava 803 TL.
- 95/322 yeni satırda fiyat 0 (88'i tuz/baharat/su; gerçek boşluk: et suyu, bayat ekmek, portakal kabuğu, arorot, bal kabağı, keçi/manda sütü).
- Mağaza adını arayüzde gösterme (sepet/tarif kartı). Veri hazır: veri/fiyat-magaza.txt. Samet 2026-11-28: ortalama fiyat yeter, mağaza adı şart değil.
- Kod rehberi bulguları (2026-11-29, `docs/sunum/kod-rehberi.md`; hepsi kodla doğrulandı, karar Samet'in):
  - Arama `ç` harfini `c` yapmaz: "corba" yazan "Mercimek çorbası"nı bulamaz (`Dogrulama.normalle`, `Dogrulama.java:12-14`).
  - `Dogrulama.metinKontrol` yalnız `;` engeller, `|` engellemez; ama `|` sipariş kaydı ve alışveriş anahtarında ayırıcıdır (`Dogrulama.java:21`, `AlisverisListesi.java:19`, `SiparisDeposu.java:35`). Adında `|` olan malzeme kaydı bozabilir.
  - `Yemek` kurucusundan SONRA hata veren tarif satırı (ör. `Tatli`, miktar `abc`) bir `id` harcar; id'ler ardışık olmayabilir (`Yemek.java:26-27`).
  - Süresi bugün-yarın biten ürün eşiği `3` üç yerde ayrı yazılı (`Dolap.java:28`, `:84`, `OneriDialog.ESIK`); biri değişirse diğerleri değişmez.
  - `Dolap.pisirilebilirler` miktara bakmaz; ürün adı dolapta varsa tarif pişirilebilir sayılır.

- Siparisten dolaba: urun basina raf omru (su an hepsi bugun+7, Dolap.VARSAYILAN_RAF_OMRU_GUN).
