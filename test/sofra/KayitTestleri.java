package sofra;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import sofra.model.AnaYemek;
import sofra.model.DolapUrunu;
import sofra.model.Malzeme;
import sofra.model.Yemek;
import sofra.servis.DosyaIslemleri;
import sofra.servis.PuanDeposu;
import sofra.servis.Siparis;
import sofra.servis.SiparisDeposu;

// JUnit yok: sade main + check(). Kayit hatalari: gecici dosya + tasima, tasma, kapatma hatasi. Sadece gecici dizin kullanir.
public class KayitTestleri {

    private static int toplam = 0;
    private static int basarisiz = 0;

    private static void check(boolean kosul, String ad) {
        toplam++;
        if (!kosul) {
            basarisiz++;
            System.out.println("HATA: " + ad);
        }
    }

    public static void main(String[] args) throws Exception {
        Path dizin = Files.createTempDirectory("sofra_kayit_test");
        DosyaIslemleri d = new DosyaIslemleri();

        // Basarili kayit: icerik tam, .tmp kalmaz, yeniden yuklenir.
        Path yemekDosya = dizin.resolve("tarifler.txt");
        ArrayList<Yemek> yemekler = new ArrayList<Yemek>();
        Yemek y = new AnaYemek("Test", "etli", 2);
        y.malzemeEkle(new Malzeme("tuz", 1, "gr", 2));
        yemekler.add(y);
        d.yemekleriKaydet(yemekDosya.toString(), yemekler);
        check(Files.exists(yemekDosya), "yemek kayit: dosya olustu");
        check(!Files.exists(dizin.resolve("tarifler.txt.tmp")), "yemek kayit: .tmp kalmadi");
        check(d.yemekleriYukle(yemekDosya.toString()).size() == 1, "yemek kayit: geri yuklendi");

        Path dolapDosya = dizin.resolve("dolap.txt");
        ArrayList<DolapUrunu> urunler = new ArrayList<DolapUrunu>();
        urunler.add(new DolapUrunu("sut", 2, "lt", LocalDate.now().plusDays(3)));
        d.dolapKaydet(dolapDosya.toString(), urunler);
        check(!Files.exists(dizin.resolve("dolap.txt.tmp")), "dolap kayit: .tmp kalmadi");
        check(d.dolapYukle(dolapDosya.toString()).size() == 1, "dolap kayit: geri yuklendi");

        // Yazma basarisiz: .tmp yolu dizin -> yazma patlar, eski dosya aynen kalir.
        String eski = Files.readString(dolapDosya, StandardCharsets.UTF_8);
        Files.createDirectory(dizin.resolve("dolap.txt.tmp"));
        boolean hata = false;
        try {
            d.dolapKaydet(dolapDosya.toString(), new ArrayList<DolapUrunu>());
        } catch (IOException e) {
            hata = true;
        }
        check(hata, "dolap kayit: yazma hatasi IOException firlatir");
        check(eski.equals(Files.readString(dolapDosya, StandardCharsets.UTF_8)), "dolap kayit: hatada eski dosya bozulmaz");

        // Tasima basarisiz: hedef dolu bir dizin -> eski icerik kalir, .tmp temizlenir.
        Path hedefDizin = Files.createDirectory(dizin.resolve("hedef"));
        Files.writeString(hedefDizin.resolve("x.txt"), "x", StandardCharsets.UTF_8);
        hata = false;
        try {
            d.yemekleriKaydet(hedefDizin.toString(), yemekler);
        } catch (IOException e) {
            hata = true;
        }
        check(hata, "yemek kayit: tasima hatasi IOException firlatir");
        check(Files.exists(hedefDizin.resolve("x.txt")), "yemek kayit: tasima hatasinda eski veri durur");
        check(!Files.exists(dizin.resolve("hedef.tmp")), "yemek kayit: tasima hatasinda .tmp silinir");

        // Tasma: 4 * 1073741824 int'te 0 olur; satir reddedilmeli, program cokmemeli.
        Path tasma = dizin.resolve("tasma.txt");
        Files.write(tasma, Arrays.asList("AnaYemek;X;etli;4;1073741824"), StandardCharsets.UTF_8);
        ArrayList<Yemek> yuklenen = d.yemekleriYukle(tasma.toString());
        check(yuklenen.isEmpty(), "tasma: satir yuklenmedi");
        check(d.getHataliSatirSayisi() == 1, "tasma: satir hatali sayildi");

        // SiparisDeposu: yol dizin -> yazma hatasi yutulmadan IOException olarak gelir.
        Siparis s = new Siparis("S1", LocalDateTime.now(), new ArrayList<String>(Arrays.asList("corba x1")), 10.0);
        hata = false;
        try {
            new SiparisDeposu(dizin.toString()).ekle(s);
        } catch (IOException e) {
            hata = true;
        }
        check(hata, "siparis ekle: yazma hatasi IOException firlatir");
        Path siparisDosya = dizin.resolve("siparisler.txt");
        new SiparisDeposu(siparisDosya.toString()).ekle(s);
        check(new SiparisDeposu(siparisDosya.toString()).oku().size() == 1, "siparis ekle: normal yazma calisir");

        // PuanDeposu: yemek ADIYLA kaydeder, geri yukler (sadece gecici dosya).
        Path puanDosya = dizin.resolve("puanlar.txt");
        Yemek a = new AnaYemek("PuanliA", "etli", 2);
        Yemek b = new AnaYemek("PuanliB", "etli", 2);
        ArrayList<Yemek> puanYemekleri = new ArrayList<Yemek>(Arrays.asList(a, b));
        PuanDeposu pd = new PuanDeposu(puanDosya.toString());
        pd.yukle(puanYemekleri);
        check(a.ortalamaPuan() == 0.0 && pd.getHataliSatirSayisi() == 0, "puan: dosya yok = puan yok, hata degil");
        pd.puanVer(a, 4);
        pd.puanVer(a, 5);
        pd.puanVer(b, 2);
        check(!Files.exists(dizin.resolve("puanlar.txt.tmp")), "puan kayit: .tmp kalmadi");
        Yemek a2 = new AnaYemek("PuanliA", "etli", 2);
        Yemek b2 = new AnaYemek("PuanliB", "etli", 2);
        PuanDeposu pd2 = new PuanDeposu(puanDosya.toString());
        pd2.yukle(new ArrayList<Yemek>(Arrays.asList(a2, b2)));
        check(a2.ortalamaPuan() == 4.5 && b2.ortalamaPuan() == 2.0 && pd2.getHataliSatirSayisi() == 0,
                "puan: kaydet sonra yukle ayni puanlari verir");

        // Bozuk satirlar: bilinmeyen yemek, sayi olmayan, 7 -> sayilir ve atlanir; gecerli satir yuklenir.
        Path bozuk = dizin.resolve("puanlar_bozuk.txt");
        Files.write(bozuk, Arrays.asList("PuanliA;3", "Yok;3", "PuanliB;abc", "PuanliB;7", "PuanliB;5"), StandardCharsets.UTF_8);
        Yemek a3 = new AnaYemek("PuanliA", "etli", 2);
        Yemek b3 = new AnaYemek("PuanliB", "etli", 2);
        PuanDeposu pd3 = new PuanDeposu(bozuk.toString());
        pd3.yukle(new ArrayList<Yemek>(Arrays.asList(a3, b3)));
        check(pd3.getHataliSatirSayisi() == 2, "puan: bozuk satirlar sayildi (abc, 7); bilinmeyen ad sayilmaz");
        check(a3.ortalamaPuan() == 3.0 && b3.ortalamaPuan() == 5.0, "puan: bozuk satir atlandi, gecerliler yuklendi");
        String bozukIcerik = Files.readString(bozuk, StandardCharsets.UTF_8);
        hata = false;
        try {
            pd3.puanVer(a3, 1);
        } catch (IOException e) {
            hata = true;
        }
        check(hata && bozukIcerik.equals(Files.readString(bozuk, StandardCharsets.UTF_8)),
                "puan: bozuk satir varsa dosya uzerine yazilmaz");
        check(a3.ortalamaPuan() == 3.0, "puan: engellenen kayit ortalamayi degistirmez");

        // Bilinmeyen ad satiri: sayilmaz, kilitlemez, yeni puandan sonra aynen geri yazilir.
        Path bilinmeyen = dizin.resolve("puanlar_bilinmeyen.txt");
        Files.write(bilinmeyen, Arrays.asList("PuanliA;4", "Eski;2;3"), StandardCharsets.UTF_8);
        Yemek a4 = new AnaYemek("PuanliA", "etli", 2);
        Yemek b4 = new AnaYemek("PuanliB", "etli", 2);
        PuanDeposu pd5 = new PuanDeposu(bilinmeyen.toString());
        pd5.yukle(new ArrayList<Yemek>(Arrays.asList(a4, b4)));
        check(pd5.getHataliSatirSayisi() == 0, "puan: bilinmeyen ad bozuk sayilmaz");
        pd5.puanVer(b4, 5);
        java.util.List<String> yazilan = Files.readAllLines(bilinmeyen, StandardCharsets.UTF_8);
        check(yazilan.contains("Eski;2;3") && yazilan.contains("PuanliA;4") && yazilan.contains("PuanliB;5"),
                "puan: bilinmeyen ad satiri yeni puandan sonra aynen yazilir");

        // "Ad;3;abc": hicbir deger islenmez, 1 bozuk satir.
        Path yarim = dizin.resolve("puanlar_yarim.txt");
        Files.write(yarim, Arrays.asList("PuanliA;3;abc"), StandardCharsets.UTF_8);
        Yemek a5 = new AnaYemek("PuanliA", "etli", 2);
        PuanDeposu pd6 = new PuanDeposu(yarim.toString());
        pd6.yukle(new ArrayList<Yemek>(Arrays.asList(a5)));
        check(a5.ortalamaPuan() == 0.0 && pd6.getHataliSatirSayisi() == 1, "puan: yarim bozuk satir bellegi degistirmez");

        // Yazma basarisiz: hedef dolu bir dizin -> IOException, .tmp kalmaz.
        Path puanHedefDizin = Files.createDirectory(dizin.resolve("puanhedef"));
        Files.writeString(puanHedefDizin.resolve("x.txt"), "x", StandardCharsets.UTF_8);
        PuanDeposu pd4 = new PuanDeposu(puanHedefDizin.toString());
        hata = false;
        try {
            pd4.puanVer(new AnaYemek("PuanliC", "etli", 2), 3);
        } catch (IOException e) {
            hata = true;
        }
        check(hata, "puan kayit: yazma hatasi IOException firlatir");
        check(!Files.exists(dizin.resolve("puanhedef.tmp")), "puan kayit: hatada .tmp silinir");

        try (java.util.stream.Stream<Path> agac = Files.walk(dizin)) { // kendi gecici dizinimizi sil
            agac.sorted(java.util.Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
        }
        System.out.println(toplam + " test, " + basarisiz + " hata");
        if (basarisiz > 0) {
            System.exit(1);
        }
    }
}
