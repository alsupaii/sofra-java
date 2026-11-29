# Rol dağılımı (3 kişi)

Ayırma ölçütü: **anlatım zorluğu**. Satır sayısı ölçüt değildir. Her kişi kendi payını savunmada satır satır anlatır.

| Rol | Pay | Katman | Algoritma |
|---|---|---|---|
| 1 Debugger | `model`, `hata`, `Testler` | depo + hata | A11 (doğrulama, istisna), A12 (sınıf ağacı, `tur()`) |
| 2 Backend | `servis`, konsol `Main`, servis testleri | mutfak | A1, A2, A4, A5, A6, A7, A9, A10, A14 (`Dolap` tarafı) |
| 3 Frontend | `ui` (Swing), demo | salon | A3 (`TarifKartiPaneli.porsiyonDegisti`), A8 (`SepetPaneli`), A13 (`Pencere`) |

Her rolün anlatım dosyası `docs/roller/` klasöründe (`rol-1-debugger.md`, `rol-2-backend.md`, `rol-3-frontend.md`). Roller henüz seçilmedi. Herkes bir rol seçer, iki kişi aynı rolü almaz. Hangi dosyanın hangi rolde olduğu ve nasıl gönderileceği: `docs/KATILIM.md`.

## Savunma konuları

| Rol | Konular |
|---|---|
| 1 Debugger | Kapsülleme, kalıtım, çok biçimlilik, soyut sınıf, arayüz, istisna, Stack ve Heap |
| 2 Backend | `try-catch-finally` ve atomik yazma (`DosyaIslemleri.guvenliYaz`), koleksiyon (`HashMap`, `ArrayList`), `static` ve paket, kurucu / `this` / aşırı yükleme (`TarifDeposu.ara`) |
| 3 Frontend | Pencere akışı, olay dinleyicileri, canlı gösterim. `ui` izlence dışıdır, ek olarak yapıldı. |

## Ortak kural

- Herkes 4 katmanı 3 cümleyle anlatır: `model` veriyi tutar, `servis` işi yapar, `ui` gösterir. `hata` kontrol eder.
- Herkes kendi payındaki bir sınıfı açıp satır satır okuyabilir.
- Hoca başka kişinin payını sorarsa: "Bu kısmı arkadaşım yazdı, o anlatsın" de.
- Anlatım kaynakları: `docs/ANLATIM.md` ve `README.md`.
