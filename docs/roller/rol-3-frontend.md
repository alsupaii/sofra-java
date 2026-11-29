# Rol 3 Frontend: payımı nasıl anlatırım

## Payın
`ui` paketi (konsol `Main` hariç) sende. Benzetme: salon. Kullanıcı burada tarifi görür, sepeti doldurur, dolabı yönetir. `ui` izlence dışında; ek katman olarak projede var.

## Dosyalar
- `ui/Pencere.java`: ana pencere, parçaları yerleştirir (A13)
- `ui/PencereMain.java`: pencere uygulamasının girişi
- `ui/TarifKartiPaneli.java`: tarif kartı, kişi sayısı (A3)
- `ui/SepetPaneli.java`: sepet tablosu ve sipariş (A8)
- `ui/DolapPaneli.java`, `OneriDialog.java`: dolap sekmesi, öneri penceresi
- `ui/YeniYemekDialog.java`, `PuanSatiri.java`: yeni yemek formu, puan düğmeleri
- `ui/MalzemeModeli.java`, `TarifHucresi.java`, `Tema.java`, `Bildirim.java`: tablo, liste satırı, renkler, mesaj kutusu
- `test/sofra/Ekran.java`, `KullanimTestleri.java`: ekran kanıtı, kullanım testleri

## 1 dakikada anlat
Salon katmanı Swing ile çizilir. `Pencere` `JFrame`'den türer, C#'taki `Form` gibi. Arama kutusu her harfte listeyi süzer. Tarif seçilince kart güncellenir. Kişi sayısı değişince malzemeler yeniden hesaplanır. Sepet dolabı doğrudan tanımaz, yalnız bir geri-çağrı çağırır. Sipariş verilince dosya ve dolap güncellenir.

## Kodda göster
- `PencereMain`: `SwingUtilities.invokeLater` ile pencere açılır
- `Pencere`: `DocumentListener` ve `listeyiSuz`, yazdıkça arama
- `TarifKartiPaneli.porsiyonDegisti`: çarpan `(double) kisi / porsiyon`
- `SepetPaneli.siparisVer`: önce sipariş dosyası, sonra dolap

## Hoca sorarsa
1. **`invokeLater` neden?** Swing nesneleri ekran iş parçacığında (EDT) kurulmalıdır. `invokeLater` işi o iş parçacığına bırakır.
2. **`getValueIsAdjusting()` neden kontrol edilir?** Seçim sürerken değer true olur. Kontrol, kartın seçim bitince tek kez güncellenmesini sağlar.
3. **`(double)` olmasa ne olur?** Tam sayı bölmesi 2/4 için 0 verir. `double` ile 0,5 çıkar ve miktarlar doğru ölçeklenir.
4. **Sepet dolaba neden `dolabaBagla` ile bağlanır?** `Pencere` dolap metodunu sepete verir. Sepet dolap sınıfını tanımaz, yalnız geri-çağrıyı çağırır.
5. **`siparisVer` onay verilmezse?** `return` ile çıkar. Dosya, dolap ve sepet değişmez.

## Dürüst söyle
- Pencere kapanırken kaydedilmemiş dolap için uyarı yok.
- Dolap "-" düğmesi 0,5 kg ürünü 1 azaltınca satırı onaysız siler.
- Pencere tek dil (Türkçe). Diyaloglar sabit boyutlu.
