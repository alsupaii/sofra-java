package sofra;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import sofra.model.DolapUrunu;
import sofra.model.Malzeme;
import sofra.servis.Dolap;
import sofra.servis.DosyaIslemleri;
import sofra.ui.DolapPaneli;

// JUnit yok: sade main + check(). Siparisten dolaba ekleme. Sadece gecici dizin kullanir.
public class SiparisDolapTestleri {

    private static int toplam = 0;
    private static int basarisiz = 0;

    private static void check(boolean kosul, String ad) {
        toplam++;
        if (!kosul) {
            basarisiz++;
            System.out.println("HATA: " + ad);
        }
    }

    private static ArrayList<Malzeme> liste(Malzeme... m) {
        ArrayList<Malzeme> l = new ArrayList<Malzeme>();
        for (Malzeme x : m) {
            l.add(x);
        }
        return l;
    }

    public static void main(String[] args) throws Exception {
        LocalDate bugun = LocalDate.of(2026, 11, 29);
        LocalDate son = bugun.plusDays(Dolap.VARSAYILAN_RAF_OMRU_GUN);
        Path dizin = Files.createTempDirectory("sofra_siparis_dolap_test");

        // 1. Bos dolaba 3 satir
        Dolap d = new Dolap();
        int n = d.siparistenEkle(liste(new Malzeme("sut", 2, "lt", 0), new Malzeme("un", 500, "gr", 0),
                new Malzeme("yumurta", 6, "adet", 0)), bugun);
        check(n == 3 && d.getUrunler().size() == 3, "bos dolap: 3 urun");
        check(d.getUrunler().get(0).getSonKullanmaTarihi().equals(son), "bos dolap: tarih bugun+7");
        check(d.getUrunler().get(1).getMiktar() == 500 && d.getUrunler().get(2).getBirim().equals("adet"),
                "bos dolap: miktar ve birim dogru");

        // 2. Ayni ad+birim+tarih: toplanir
        d.siparistenEkle(liste(new Malzeme("sut", 1, "lt", 0)), bugun);
        check(d.getUrunler().size() == 3 && d.getUrunler().get(0).getMiktar() == 3, "ayni tarih: miktar toplandi");

        // 3. Farkli tarih: ayri satir, eski tarih ayni
        Dolap e = new Dolap();
        LocalDate eskiTarih = bugun.plusDays(2);
        e.ekle(new DolapUrunu("sut", 1, "lt", eskiTarih));
        e.siparistenEkle(liste(new Malzeme("sut", 2, "lt", 0)), bugun);
        check(e.getUrunler().size() == 2, "farkli tarih: ayri satir");
        check(e.getUrunler().get(0).getSonKullanmaTarihi().equals(eskiTarih) && e.getUrunler().get(0).getMiktar() == 1,
                "farkli tarih: eski urun degismedi");

        // 4. Buyuk/kucuk harf ve Turkce karakter
        Dolap f = new Dolap();
        f.siparistenEkle(liste(new Malzeme("Süt", 1, "LT", 0)), bugun);
        f.siparistenEkle(liste(new Malzeme("süt", 1, "lt", 0)), bugun);
        check(f.getUrunler().size() == 1 && f.getUrunler().get(0).getMiktar() == 2, "Sut/sut ayni sayildi");

        // 5. Birim farkli
        Dolap g = new Dolap();
        g.siparistenEkle(liste(new Malzeme("un", 500, "g", 0), new Malzeme("un", 1, "kg", 0)), bugun);
        check(g.getUrunler().size() == 2, "g / kg ayri satir");

        // 6. Bos liste
        Dolap h = new Dolap();
        h.ekle(new DolapUrunu("tuz", 1, "gr", son));
        check(h.siparistenEkle(new ArrayList<Malzeme>(), bugun) == 0 && h.getUrunler().size() == 1, "bos liste: degismedi");

        // 7. Taze (bugunden 7 gun sonra)
        check(Dolap.durumBul(Dolap.VARSAYILAN_RAF_OMRU_GUN).equals("TAZE"), "7 gun: TAZE");

        // 8. Dosya turu
        DosyaIslemleri di = new DosyaIslemleri();
        String yol = dizin.resolve("dolap.txt").toString();
        di.dolapKaydet(yol, d.getUrunler());
        ArrayList<DolapUrunu> yuklenen = di.dolapYukle(yol);
        check(yuklenen.size() == 3 && di.getHataliSatirSayisi() == 0 && yuklenen.get(0).getMiktar() == 3,
                "dosya turu: okundu, bozuk satir 0");

        // 9. Bozuk satirli dosya: kayit reddedilir, bellek ve dosya ayni
        Path bozuk = dizin.resolve("bozuk.txt");
        Files.writeString(bozuk, "sut;1.0;lt;01.12.2026\nbozuk satir\n", StandardCharsets.UTF_8);
        DolapPaneli p = new DolapPaneli(bozuk.toString());
        String mesaj = p.siparistenEkle(liste(new Malzeme("un", 1, "kg", 0)));
        check(mesaj.startsWith("Sipariş kaydedildi, ama dolaba eklenemedi"), "bozuk dolap: mesaj");
        check(p.getDolap().getUrunler().size() == 1, "bozuk dolap: bellek degismedi");
        check(Files.readString(bozuk, StandardCharsets.UTF_8).contains("bozuk satir"), "bozuk dolap: dosya degismedi");

        // 10. Panel basari yolu: bellek + dosya + mesaj
        DolapPaneli q = new DolapPaneli(dizin.resolve("yeni.txt").toString());
        check(q.siparistenEkle(liste(new Malzeme("un", 1, "kg", 0))).equals("1 ürün dolaba eklendi.")
                && Files.exists(dizin.resolve("yeni.txt")), "panel: eklendi ve kaydedildi");
        check(!Files.exists(dizin.resolve("yeni.txt.tmp")), "panel: .tmp kalmadi");

        // 11. Atomiklik: 2. satir birlesince Infinity olur (DolapUrunu reddeder); 1. satir da eklenmemeli
        Dolap a = new Dolap();
        a.ekle(new DolapUrunu("un", Double.MAX_VALUE, "kg", son));
        boolean atti = false;
        try {
            a.siparistenEkle(liste(new Malzeme("tuz", 1, "gr", 0), new Malzeme("un", Double.MAX_VALUE, "kg", 0)), bugun);
        } catch (sofra.hata.GecersizGirdiException ex) {
            atti = true;
        }
        check(atti, "atomik: gecersiz satir istisna verdi");
        check(a.getUrunler().size() == 1 && a.getUrunler().get(0).getAd().equals("un")
                && a.getUrunler().get(0).getMiktar() == Double.MAX_VALUE, "atomik: dolap ayni kaldi");

        // 12. Null oge atlanir
        Dolap z = new Dolap();
        int nz = z.siparistenEkle(liste(null, new Malzeme("tuz", 1, "gr", 0), null), bugun);
        check(nz == 1 && z.getUrunler().size() == 1, "null oge: atlandi, gecerli satir eklendi");

        // 13. Kaydetme hatasi: ust yol dosya oldugu icin yazilamaz; bellek eski haline doner
        Path dosyaYol = dizin.resolve("dosya.txt");
        Files.writeString(dosyaYol, "x", StandardCharsets.UTF_8);
        DolapPaneli r = new DolapPaneli(dosyaYol.resolve("dolap.txt").toString());
        String hataMesaji = r.siparistenEkle(liste(new Malzeme("un", 1, "kg", 0)));
        check(hataMesaji.startsWith("Sipariş kaydedildi, ama dolaba eklenemedi"), "kayit hatasi: mesaj");
        check(r.getDolap().getUrunler().isEmpty(), "kayit hatasi: bellek geri alindi");

        try (java.util.stream.Stream<Path> agac = Files.walk(dizin)) {
            agac.sorted(java.util.Comparator.reverseOrder()).forEach(x -> x.toFile().delete());
        }
        System.out.println(toplam + " test, " + basarisiz + " hata");
        if (basarisiz > 0) {
            System.exit(1);
        }
    }
}
