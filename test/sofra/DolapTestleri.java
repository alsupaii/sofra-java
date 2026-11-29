package sofra;

import java.util.ArrayList;
import sofra.model.DolapUrunu;
import sofra.ui.DolapPaneli;

// JUnit yok: sade main + check(). Dolap formu: oneri, Enter ile ekleme, +/- adimlayici. Dosyaya yazmaz.
public class DolapTestleri {

    private static int toplam = 0;
    private static int basarisiz = 0;

    private static void check(boolean kosul, String ad) {
        toplam++;
        if (!kosul) {
            basarisiz++;
            System.out.println("HATA: " + ad);
        }
    }

    public static void main(String[] args) {
        DolapPaneli p = new DolapPaneli("veri/dolap_yok_test.txt");
        String sut = "süt";

        ArrayList<String> oneri = p.oneriler(sut);
        check(!oneri.isEmpty(), "oneri: 'sut' icin en az bir ad");
        check(oneri.size() <= 6, "oneri: en cok 6");
        check(p.oneriler("  ").isEmpty(), "oneri: bos yazi bos liste");

        // "sut ekle": yaz + Enter. Birim ve tarih varsayilani otomatik dolmali.
        p.getAdAlani().setText(sut);
        p.girisOnayla();
        check(p.getDolap().getUrunler().size() == 1, "Enter: urun eklendi");
        DolapUrunu u = p.getDolap().getUrunler().get(0);
        check(u.getAd().equals(oneri.get(0)), "Enter: ilk oneri secildi");
        check(!u.getBirim().isEmpty(), "Enter: birim otomatik");
        check(u.kalanGun() == 7, "Enter: son kullanma bugun + 7");
        check(p.getAdAlani().getText().isEmpty(), "Enter: form temizlendi");

        p.miktarDegis(0, 1);
        check(p.getDolap().getUrunler().get(0).getMiktar() == 2, "+ : miktar 2");
        p.miktarDegis(0, -1);
        p.miktarDegis(0, -1);
        check(p.getDolap().getUrunler().isEmpty(), "- : miktar 0 olunca satir silinir");

        // Eslesme yoksa ve birim yoksa hata: urun eklenmez.
        p.getAdAlani().setText("zzzxyz");
        p.girisOnayla();
        check(p.getDolap().getUrunler().isEmpty(), "bilinmeyen urun birimsiz eklenmez");

        System.out.println(toplam + " test, " + basarisiz + " hata");
        if (basarisiz > 0) {
            System.exit(1);
        }
    }
}
