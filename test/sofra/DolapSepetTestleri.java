package sofra;

import java.time.LocalDate;
import sofra.model.AnaYemek;
import sofra.model.DolapUrunu;
import sofra.model.Malzeme;
import sofra.model.Yemek;
import sofra.servis.Dolap;
import sofra.ui.MalzemeModeli;

// JUnit yok: sade main + check(). Sepet dolabi bilir: "Dolapta" ipucu ve "Al" kutusu varsayilani. Dosyaya yazmaz.
public class DolapSepetTestleri {

    private static int toplam = 0;
    private static int basarisiz = 0;

    private static void check(boolean kosul, String ad) {
        toplam++;
        if (!kosul) {
            basarisiz++;
            System.out.println("HATA: " + ad);
        }
    }

    // Tek malzemeli yemek; satir 0 test edilir.
    private static MalzemeModeli model(Dolap dolap, String ad, double miktar, String birim) throws Exception {
        Yemek y = new AnaYemek("Deneme", "Test", 2);
        y.malzemeEkle(new Malzeme(ad, miktar, birim, 0));
        MalzemeModeli m = new MalzemeModeli();
        m.dolapAyarla(dolap);
        m.yemekAyarla(y);
        return m;
    }

    private static Dolap dolap(String ad, double miktar, String birim, int gun) throws Exception {
        Dolap d = new Dolap();
        d.ekle(new DolapUrunu(ad, miktar, birim, LocalDate.now().plusDays(gun)));
        return d;
    }

    private static boolean kutu(MalzemeModeli m) {
        return ((Boolean) m.getValueAt(0, 4)).booleanValue();
    }

    public static void main(String[] args) throws Exception {
        // ad ayni + birim ayni + miktar yeterli -> kutu bos, ipucu var
        MalzemeModeli m = model(dolap("yumurta", 6, "adet", 5), "yumurta", 3, "adet");
        check(!kutu(m), "yeterli: kutu bos");
        check(m.isaretliler().isEmpty(), "yeterli: isaretli yok");
        check(m.getValueAt(0, 5).toString().startsWith("Dolapta: 6 adet"), "yeterli: ipucu dolap miktarini yazar");
        check(m.getColumnCount() == 6 && m.getColumnName(5).equals("Dolapta") && !m.isCellEditable(0, 5),
                "6. sutun Dolapta, duzenlenemez");

        // miktar yetmez -> kutu isaretli, ipucu "N gerekli"
        m = model(dolap("yumurta", 1, "adet", 5), "yumurta", 3, "adet");
        check(kutu(m), "yetmez: kutu isaretli");
        check(m.getValueAt(0, 5).toString().contains("3 gerekli"), "yetmez: ipucu '3 gerekli' icerir");

        // birim farkli -> kutu isaretli, ipucu yine var
        m = model(dolap("sut", 5, "litre", 5), "sut", 2, "bardak");
        check(kutu(m), "birim farkli: kutu isaretli");
        check(m.getValueAt(0, 5).toString().contains("2 gerekli"), "birim farkli: ipucu var");

        // suresi gecmis urun eslesmez
        m = model(dolap("yumurta", 6, "adet", -1), "yumurta", 3, "adet");
        check(kutu(m), "suresi gecmis: kutu isaretli");
        check(m.getValueAt(0, 5).toString().isEmpty(), "suresi gecmis: ipucu bos");

        // buyuk/kucuk harf ve Turkce I/i
        m = model(dolap("SUT", 2, "Litre", 5), "sut", 1, "litre");
        check(!kutu(m), "buyuk/kucuk harf: eslesir");
        m = model(dolap("ırmık", 500, "g", 5), "IRMIK", 100, "g"); // dotless: ırmık = IRMIK
        check(!kutu(m), "Turkce I: IRMIK = dotless irmik");
        m = model(dolap("irmik", 500, "g", 5), "İRMİK", 100, "g"); // dotted: irmik = İRMİK
        check(!kutu(m), "Turkce I: noktali buyuk I = irmik");

        // adi baska -> eslesmez (bulanik eslesme yok)
        m = model(dolap("tavuk gogsu", 2, "adet", 5), "tavuk", 1, "adet");
        check(kutu(m) && m.getValueAt(0, 5).toString().isEmpty(), "bulanik eslesme yok");

        // dolap null -> eski davranis
        m = model(null, "yumurta", 3, "adet");
        check(kutu(m) && m.getValueAt(0, 5).toString().isEmpty(), "dolap null: kutu isaretli, ipucu bos");

        // carpan degisince varsayilan yeniden hesaplanir
        m = model(dolap("yumurta", 4, "adet", 5), "yumurta", 2, "adet");
        check(!kutu(m), "carpan 1: kutu bos");
        m.carpanAyarla(3);
        check(kutu(m) && m.getValueAt(0, 5).toString().contains("6 gerekli"), "carpan 3: yetmez, kutu isaretli");

        // kullanici elle degistirebilir; "hepsini sec / hicbirini secme" durumu degistirir
        m = model(dolap("yumurta", 6, "adet", 5), "yumurta", 3, "adet");
        m.setValueAt(Boolean.TRUE, 0, 4);
        check(m.isaretliler().size() == 1, "elle isaretleme");
        m.hepsiniDegistir();
        check(m.isaretliler().isEmpty(), "hepsi isaretliyken dugme: hicbiri");
        m.hepsiniDegistir();
        check(m.isaretliler().size() == 1, "hicbiri isaretliyken dugme: hepsi");

        System.out.println(toplam + " test, " + basarisiz + " hata");
        if (basarisiz > 0) {
            System.exit(1);
        }
    }
}
