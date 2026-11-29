package sofra;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import sofra.model.AnaYemek;
import sofra.model.Malzeme;
import sofra.model.Yemek;
import sofra.servis.TarifDeposu;
import sofra.ui.DolapPaneli;
import sofra.ui.SepetPaneli;
import sofra.ui.TarifKartiPaneli;

// JUnit yok: sade main + check(). Kullanim kolayligi: sepet temizleme, bos durum yazilari, kisi sayisini hatirlama.
// Pencere/modal acilmaz; gecici klasor kullanilir.
public class KullanimTestleri {

    private static int toplam = 0;
    private static int basarisiz = 0;

    private static void check(boolean kosul, String ad) {
        toplam++;
        if (!kosul) {
            basarisiz++;
            System.out.println("HATA: " + ad);
        }
    }

    private static Yemek yemek(String ad, int porsiyon) throws Exception {
        Yemek y = new AnaYemek(ad, "Test", porsiyon);
        y.malzemeEkle(new Malzeme("Un", 100, "g", 0.05));
        y.malzemeEkle(new Malzeme("Sut", 1, "litre", 30));
        return y;
    }

    public static void main(String[] args) throws Exception {
        Path dizin = Files.createTempDirectory("sofra_kullanim_test");
        try {
            // Madde 1: sepet temizleme (onay penceresi dugmede; mantik temizle() icinde)
            SepetPaneli sepet = new SepetPaneli(dizin.resolve("siparis.txt").toString());
            check(sepet.temizle() == 0 && sepet.kalemSayisi() == 0, "bos sepet: temizle() 0 doner");
            sepet.ekle(yemek("A", 2).getMalzemeler(), 1);
            check(sepet.kalemSayisi() == 2, "sepette 2 kalem");
            check(sepet.temizleSorusu().equals("Sepette 2 kalem var. Temizlensin mi?"), "soru metni kalem sayisini yazar");
            check(sepet.temizle() == 2, "temizle() silinen kalem sayisini doner");
            check(sepet.kalemSayisi() == 0 && sepet.temizle() == 0, "temizledikten sonra sepet bos");

            // Madde 2: bos durum yazilari
            check(sepet.bosYazisiMetni().equals(SepetPaneli.BOS_YAZISI), "bos sepet: yazi gorunur");
            check(SepetPaneli.BOS_YAZISI.startsWith("Sepet bo"), "sepet yazisi 'Sepet bo...' ile baslar");
            sepet.ekle(yemek("A", 2).getMalzemeler(), 1);
            check(sepet.bosYazisiMetni().isEmpty(), "dolu sepet: yazi gizli");
            DolapPaneli dolap = new DolapPaneli(dizin.resolve("dolap.txt").toString(), new TarifDeposu());
            check(dolap.bosYazisiMetni().equals(DolapPaneli.BOS_YAZISI), "bos dolap: yazi gorunur");
            dolap.urunEkle("Sut", "1", "litre", "05.12.2026");
            check(dolap.bosYazisiMetni().isEmpty(), "urun eklenince dolap yazisi gizlenir");
            dolap.urunSil(0);
            check(dolap.bosYazisiMetni().equals(DolapPaneli.BOS_YAZISI), "son urun silinince yazi geri gelir");

            // Madde 3: kisi sayisini tarif basina hatirla
            TarifKartiPaneli kart = new TarifKartiPaneli(sepet, new HashMap<String, String>());
            Yemek a = yemek("Tarif A", 2);
            Yemek b = yemek("Tarif B", 4);
            kart.goster(a);
            check(kart.kisiSayisi() == 2, "ilk acilista tarifin kendi porsiyonu");
            kart.kisiAyarla(6);
            kart.goster(b);
            check(kart.kisiSayisi() == 4, "baska tarif kendi porsiyonunda acilir");
            kart.goster(a);
            check(kart.kisiSayisi() == 6, "geri donunce son kisi sayisi gelir");
            kart.kisiAyarla(3);
            kart.goster(b);
            kart.goster(a);
            check(kart.kisiSayisi() == 3 && b.getPorsiyon() == 4, "yeni deger de hatirlanir, tarif degismez");
            Yemek c = yemek("Tarif C", 3);
            kart.goster(c);
            check(kart.kisiSayisi() == 3, "gorulmemis tarif: kendi porsiyonu");
        } finally {
            Files.deleteIfExists(dizin.resolve("dolap.txt"));
            Files.deleteIfExists(dizin.resolve("siparis.txt"));
            Files.deleteIfExists(dizin);
        }
        System.out.println(toplam + " test, " + basarisiz + " hata");
        if (basarisiz > 0) {
            System.exit(1);
        }
    }
}
