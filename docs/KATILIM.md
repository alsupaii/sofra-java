# Katılım rehberi: depoyu çatalla, kendi payını gönder

Ana depo: `https://github.com/alsupaii/sofra-java` (özel). Samet ortak dosyaları koydu. Her rol kendi payını gönderir.
Kural: **yalnız kendi payındaki dosyaları gönder.** Ortak dosyaları (README, `.bat`, `veri/`, `resim/`, `docs/`, `tools/`) yalnız Samet değiştirir. Değişiklik gerekirse Samet'e söyle.
Yöntem: depoyu **çatallarsın (fork)**, payını kendi çatalına yüklersin, sonra Samet'e **Pull Request** açarsın. Samet birleştirir.

## Paylar
Rolünü kendin seç. İki kişi aynı rolü seçmesin. Seçince Samet'e söyle.

| Rol | Gönderdiği dosyalar |
|---|---|
| 1 Debugger | `src/sofra/model/`, `src/sofra/hata/`, `test/sofra/Testler.java` |
| 2 Backend | `src/sofra/servis/` (hepsi), `src/sofra/ui/Main.java`, `test/sofra/DolapTestleri.java`, `SiparisDolapTestleri.java`, `KayitTestleri.java`, `DolapSepetTestleri.java`, `FiyatKaynagiTestleri.java` |
| 3 Frontend | `src/sofra/ui/` (`Main.java` hariç hepsi), `test/sofra/Ekran.java`, `test/sofra/KullanimTestleri.java` |

## Hazırlık (bir kez)
1. Git kurulu olsun. Kontrol: `git --version`. Yoksa `https://git-scm.com/download/win` adresinden kur.
2. GitHub'dan gelen davet e-postasındaki **Accept invitation** düğmesine bas. E-posta gelmediyse `https://github.com/alsupaii/sofra-java/invitations` adresini aç.
3. Samet sana `kisi-1-debugger.zip`, `kisi-2-backend.zip` ya da `kisi-3-frontend.zip` dosyasını verir. Yalnız kendi zip'ini kullan.

## Adımlar
1. `https://github.com/alsupaii/sofra-java` sayfasını aç. Sağ üstteki **Fork** düğmesine bas, **Create fork** de. Çatalın `https://github.com/SENIN-ADIN/sofra-java` adresinde açılır.
2. Kendi çatalını indir (SENIN-ADIN yerine GitHub kullanıcı adını yaz):
   `git clone https://github.com/SENIN-ADIN/sofra-java.git`
3. `cd sofra-java`
4. Adını yaz (GitHub'daki ad ve e-postan):
   `git config user.name "Ad Soyad"`
   `git config user.email "github-epostan@ornek.com"`
5. Zip dosyasını `sofra-java` klasörüne aç. "Dosyaları değiştir" sorusuna **Evet** de.
6. Kontrol: `git status`. Yalnız kendi payındaki dosyalar listelenmeli. Başka dosya görürsen dur, Samet'e yaz.
7. Dosyaları ekle:
   - Kişi 1: `git add src/sofra/model src/sofra/hata test/sofra/Testler.java`
   - Kişi 2: `git add src/sofra/servis src/sofra/ui/Main.java test/sofra`
   - Kişi 3: `git add src/sofra/ui test/sofra/Ekran.java test/sofra/KullanimTestleri.java`
8. Commit at: `git commit -m "Kisi N: payim"` (N yerine kendi numaran).
9. Çatalına gönder: `git push origin main`
10. Tarayıcıda çatalının sayfasını aç. **Contribute** düğmesine, sonra **Open pull request** düğmesine bas. Hedef: `alsupaii/sofra-java`, dal `main`. Başlık: `Kisi N: payim`. **Create pull request** de.
11. Samet'e haber ver. Samet **Merge pull request** düğmesine basar.

## Üç pay birleşince
1. Ana depodan güncelle: `git pull https://github.com/alsupaii/sofra-java.git main`
2. `derle.bat` çalıştır. Çıktı `Derleme tamam.` olmalı.
3. `test.bat` çalıştır. Tüm testler `0 hata` vermeli.

Üç paydan biri henüz birleşmediyse derleme hata verir. Bu normaldir.

## Samet için: pull request'i birleştirme
1. `https://github.com/alsupaii/sofra-java/pulls` sayfasını aç.
2. Pull request'in içine gir. **Files changed** sekmesinde yalnız o kişinin payı olmalı.
3. **Merge pull request**, sonra **Confirm merge** düğmesine bas.

## Sorun olursa
- **Fork** düğmesi yoksa ya da pasifse: Samet'e yaz, erişimi değiştirecek.
- `git push` şifre sorarsa: `https://cli.github.com` adresinden `gh` kur, `gh auth login` çalıştır.
- Yanlış dosya ekledin: `git restore --staged <dosya>` yaz.
- Ekran görüntüsü al, Samet'e gönder.
