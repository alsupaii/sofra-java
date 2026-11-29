package sofra;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import sofra.hata.GecersizGirdiException;
import sofra.model.MarketUrunu;
import sofra.servis.FiyatKaynagi;

// JUnit yok: sade main + check(). Gecici dosya kullanir, veri/ klasorune dokunmaz.
public class FiyatKaynagiTestleri {

    private static int toplam = 0;
    private static int basarisiz = 0;

    private static void check(boolean kosul, String ad) {
        toplam++;
        if (!kosul) {
            basarisiz++;
            System.out.println("HATA: " + ad);
        }
    }

    private static boolean reddedildi(String malzeme, String urun, double fiyat) {
        try {
            new MarketUrunu(malzeme, "BİM", urun, "1 KG", fiyat, LocalDate.of(2026, 11, 28));
            return false;
        } catch (GecersizGirdiException e) {
            return true;
        }
    }

    public static void main(String[] args) throws Exception {
        File gecici = File.createTempFile("sofra_fiyat", ".txt");
        try {
            String icerik = "Beyaz peynir;bim;Aknaz Az Yağlı Beyaz Peynir 1 Kg;1 KG;199.0;2026-11-28\n"
                    + "Beyaz peynir;migros;Sütaş Beyaz Peynir 500 Gr;500 GR;120.5;2026-11-27\n"
                    + "Irmik;hakmar;Pakmaya Irmik 500 Gr;500 GR;30;2026-11-28\n"
                    + "Soğan;tarim_kredi;Kuru Soğan 1 Kg;1 KG;26.9;2026-11-28\n"
                    + "Kırmızı mercimek;yenimarket;Mercimek 1 Kg;1 KG;70;2026-11-28\n"
                    + "\n"
                    + "bozuk satir\n"
                    + "Tuz;bim;Tuz 1 Kg;1 KG;abc;2026-11-28\n"
                    + "Tuz;bim;Tuz 1 Kg;1 KG;-5;2026-11-28\n"
                    + "Tuz;bim;Tuz 1 Kg;1 KG;9;28.11.2026\n"
                    + "Tuz;bim;;1 KG;9;2026-11-28\n";
            Files.write(gecici.toPath(), icerik.getBytes(StandardCharsets.UTF_8));
            FiyatKaynagi k = new FiyatKaynagi();
            k.yukle(gecici.getPath());

            ArrayList<MarketUrunu> peynir = k.bul("Beyaz peynir");
            check(peynir.size() == 2, "ayni malzemede iki market");
            check(peynir.get(0).getMarket().equals("BİM") && peynir.get(1).getMarket().equals("Migros"),
                    "market kodu gorunur ada cevrilir");
            check(peynir.get(0).getUrunAdi().equals("Aknaz Az Yağlı Beyaz Peynir 1 Kg")
                    && peynir.get(0).getFiyat() == 199.0 && peynir.get(0).getPaket().equals("1 KG")
                    && peynir.get(0).getTarih().equals(LocalDate.of(2026, 11, 28)), "iyi satir okunur");
            check(k.getAtlanan() == 5, "bozuk satirlar atlanir ve sayilir (5)");
            check(k.bul("Tuz").isEmpty(), "bozuk satirdan urun olusmaz");
            check(k.bul("BEYAZ PEYNİR").size() == 2 && k.bul("  beyaz peynir ").size() == 2,
                    "ad eslesmesi buyuk/kucuk harftan etkilenmez");
            check(k.bul("KIRMIZI MERCİMEK").size() == 1 && k.bul("Kırmızı Mercimek").size() == 1,
                    "Turkce I/i farki etkilemez");
            check(k.bul("Irmik").get(0).getMarket().equals("Hakmar"), "hakmar -> Hakmar");
            check(k.bul("Kırmızı mercimek").get(0).getMarket().equals("Yenimarket"), "digerleri ilk harf buyuk");
            check(k.bul("SOĞAN").get(0).getMarket().equals("Tarim kredi"), "alt cizgi bosluk olur");
            check(k.bul("Bilinmeyen").isEmpty(), "bilinmeyen malzeme bos liste");
            k.bul("Irmik").clear();
            check(k.bul("Irmik").size() == 1, "bul() kopya doner");
        } finally {
            gecici.delete();
        }

        FiyatKaynagi yok = new FiyatKaynagi();
        yok.yukle("olmayan_klasor/olmayan_dosya.txt");
        check(yok.bul("Beyaz peynir").isEmpty() && yok.getAtlanan() == 0, "dosya yoksa bos, cokme yok");

        check(reddedildi("Un", "Un 1 Kg", 0), "fiyat 0 reddedilir");
        check(reddedildi("Un", "Un 1 Kg", -1), "negatif fiyat reddedilir");
        check(reddedildi(" ", "Un 1 Kg", 10), "bos malzeme adi reddedilir");
        check(reddedildi("Un", "", 10), "bos urun adi reddedilir");
        check(!reddedildi("Un", "Un 1 Kg", 10), "gecerli urun kabul edilir");

        System.out.println(toplam + " test, " + basarisiz + " hata");
        if (basarisiz > 0) {
            System.exit(1);
        }
    }
}
