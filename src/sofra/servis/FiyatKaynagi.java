package sofra.servis;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import sofra.hata.Dogrulama;
import sofra.hata.GecersizGirdiException;
import sofra.model.MarketUrunu;

// Yalniz gosterim: veri/fiyat-magaza.txt satirlarini okur, malzemenin hangi urunden fiyatlandigini soyler.
// Satir: malzeme;market;urunAdi;paket;fiyat;yyyy-AA-gg. Hicbir fiyati hesaplamaz.
public class FiyatKaynagi {

    private static final Locale TURKCE = Locale.forLanguageTag("tr");

    private final HashMap<String, ArrayList<MarketUrunu>> urunler = new HashMap<String, ArrayList<MarketUrunu>>();
    private int atlanan = 0; // son yukleme cagrisinda atlanan satirlar

    public int getAtlanan() {
        return atlanan;
    }

    // Dosya yoksa bos kalir. Bozuk satir atlanir, sayisi getAtlanan()'da kalir.
    public void yukle(String yol) throws IOException {
        urunler.clear();
        atlanan = 0;
        File dosya = new File(yol);
        if (!dosya.exists()) {
            return;
        }
        try (BufferedReader okuyucu = new BufferedReader(new FileReader(dosya, StandardCharsets.UTF_8))) {
            String satir = okuyucu.readLine();
            while (satir != null) {
                if (!satir.trim().isEmpty()) {
                    try {
                        ekle(urunOlustur(satir));
                    } catch (GecersizGirdiException | NumberFormatException | DateTimeParseException e) {
                        atlanan++;
                    }
                }
                satir = okuyucu.readLine();
            }
        }
    }

    private MarketUrunu urunOlustur(String satir) throws GecersizGirdiException {
        String[] p = satir.split(";", -1);
        if (p.length != 6) {
            throw new GecersizGirdiException("Alan sayisi yanlis.");
        }
        return new MarketUrunu(p[0], marketAdi(p[1]), p[2], p[3], Double.parseDouble(p[4].trim()),
                LocalDate.parse(p[5].trim()));
    }

    private void ekle(MarketUrunu u) {
        String anahtar = Dogrulama.normalle(u.getMalzemeAdi());
        ArrayList<MarketUrunu> liste = urunler.get(anahtar);
        if (liste == null) {
            liste = new ArrayList<MarketUrunu>();
            urunler.put(anahtar, liste);
        }
        liste.add(u);
    }

    // Bilinmeyen malzeme icin bos liste. Doner liste kopyadir.
    public ArrayList<MarketUrunu> bul(String malzemeAdi) {
        ArrayList<MarketUrunu> liste = urunler.get(Dogrulama.normalle(malzemeAdi));
        return liste == null ? new ArrayList<MarketUrunu>() : new ArrayList<MarketUrunu>(liste);
    }

    // Market kodu -> gorunur ad (bim -> BİM). Bos kod GecersizGirdiException'a yol acar (MarketUrunu reddeder).
    private static String marketAdi(String kod) {
        String k = Dogrulama.normalle(kod).replace('_', ' '); // tarim_kredi -> Tarim kredi
        if (k.equals("bim")) {
            return "BİM";
        }
        if (k.isEmpty()) {
            return k;
        }
        return k.substring(0, 1).toUpperCase(TURKCE) + k.substring(1); // carrefour -> Carrefour
    }
}
