package sofra;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import sofra.hata.GecersizGirdiException;
import sofra.model.AnaYemek;
import sofra.model.Corba;
import sofra.model.DolapUrunu;
import sofra.model.Malzeme;
import sofra.model.Yemek;
import sofra.servis.AlisverisListesi;
import sofra.servis.Dolap;
import sofra.servis.DosyaIslemleri;
import sofra.servis.Siparis;
import sofra.servis.SiparisDeposu;
import sofra.servis.TarifDeposu;
import sofra.ui.DolapPaneli;
import sofra.ui.OneriDialog;
import sofra.ui.YeniYemekDialog;

// JUnit yok: sade main + check(). Turkce harfler \\u kodu ile yazildi (dosya ASCII kalsin).
public class Testler {

    private static final String GECICI = "veri/test_gecici.txt";
    private static final String SOGAN = "So\u011fan";
    private static int toplam = 0;
    private static int basarisiz = 0;

    private static void check(boolean kosul, String ad) {
        toplam++;
        if (!kosul) {
            basarisiz++;
        }
        System.out.println((kosul ? "OK    " : "HATA  ") + ad);
    }

    // Verilen islem GecersizGirdiException firlatiyor mu?
    private static boolean firlatir(String ad, double miktar) {
        try {
            new Malzeme(ad, miktar, "g", 1);
            return false;
        } catch (GecersizGirdiException e) {
            return true;
        }
    }

    public static void main(String[] args) throws Exception {
        birlestirmeTestleri();
        dosyaTestleri();
        dogrulamaTestleri();
        dolapTestleri();
        resimTestleri();
        yeniYemekTestleri();
        dolapRenkTestleri();
        oneriSiraTestleri();
        siparisTestleri();
        System.out.println("Toplam: " + toplam + "  Basarisiz: " + basarisiz);
    }

    private static void birlestirmeTestleri() throws GecersizGirdiException {
        AlisverisListesi liste = new AlisverisListesi();
        liste.malzemeEkle(new Malzeme(SOGAN, 2, "adet", 3), 1);
        liste.malzemeEkle(new Malzeme("so\u011fan ", 3, "adet", 3), 1);
        check(liste.satirSayisi() == 1, "ayni ad+birim tek satir");
        check(liste.getSatir(SOGAN, "adet").getMiktar() == 5, "ayni ad+birim toplanir (2+3=5)");
        check(liste.toplamMaliyet() == 15, "toplam maliyet = 5 adet x 3 TL");

        liste.malzemeEkle(new Malzeme(SOGAN, 100, "g", 0.01), 1);
        check(liste.satirSayisi() == 2, "farkli birim ayri satir kalir");
        check(liste.getSatir(SOGAN, "adet").getMiktar() == 5, "farkli birim eskisini bozmaz");

        AlisverisListesi liste2 = new AlisverisListesi();
        liste2.malzemeEkle(new Malzeme("ISIRGAN", 1, "demet", 2), 1);
        liste2.malzemeEkle(new Malzeme("\u0131s\u0131rgan", 1, "demet", 2), 2);
        check(liste2.satirSayisi() == 1, "Turkce: ISIRGAN = \u0131s\u0131rgan");
        check(liste2.getSatir("ISIRGAN", "demet").getMiktar() == 3, "carpan 2: 1 + 1x2 = 3");

        boolean carpanHata = false;
        try {
            liste2.malzemeEkle(new Malzeme("tuz", 1, "g", 0), 0);
        } catch (GecersizGirdiException e) {
            carpanHata = true;
        }
        check(carpanHata, "carpan 0 reddedilir");
    }

    private static void dosyaTestleri() throws Exception {
        DosyaIslemleri dosya = new DosyaIslemleri();
        Yemek corba = new Corba("Mercimek \u00e7orbas\u0131", "\u00e7orba", 4);
        corba.malzemeEkle(new Malzeme("Mercimek", 1.5, "su bardag\u0131", 2.25));
        corba.malzemeEkle(new Malzeme("Tuz", 1, "\u00e7ay ka\u015f\u0131\u011f\u0131", 0));
        Yemek ana = new AnaYemek("Menemen", "vegan", 2);
        ana.malzemeEkle(new Malzeme("Yumurta", 3, "adet", 5.5));
        ArrayList<Yemek> once = new ArrayList<Yemek>();
        once.add(corba);
        once.add(ana);
        dosya.yemekleriKaydet(GECICI, once);
        ArrayList<Yemek> sonra = dosya.yemekleriYukle(GECICI);
        check(sonra.size() == 2 && dosya.getHataliSatirSayisi() == 0, "kaydet-yukle: 2 yemek, 0 hata");
        check(sonra.equals(once), "kaydet-yukle: yukle(kaydet(x)) == x");
        check(sonra.get(0).tur().equals("Corba") && sonra.get(1).tur().equals("AnaYemek"), "tur korunur");

        boolean noktaliVirgul = false;
        try {
            new AnaYemek("Kofte;Pilav", "etli", 2);
        } catch (GecersizGirdiException e) {
            noktaliVirgul = true;
        }
        check(noktaliVirgul, "';' iceren yemek adi reddedilir");
        check(firlatir("Tu;z", 1), "';' iceren malzeme adi reddedilir");

        FileWriter yazici = new FileWriter(GECICI, StandardCharsets.UTF_8);
        yazici.write("AnaYemek;Iyi;etli;2;1;Tuz;1;g;0\n");      // dogru
        yazici.write("AnaYemek;Eksik;etli;2;3;Tuz;1;g;0\n");    // alan eksik
        yazici.write("AnaYemek;Harf;etli;iki;0\n");             // porsiyon harf
        yazici.write("Bilinmeyen;Tur;etli;2;0\n");              // tur yok
        yazici.write("AnaYemek;Eksi;etli;2;1;Tuz;-5;g;0\n");    // negatif miktar
        yazici.write("\n");                                     // bos satir hata sayilmaz
        yazici.close();
        ArrayList<Yemek> karisik = dosya.yemekleriYukle(GECICI);
        check(karisik.size() == 1, "bozuk satirlar atlanir, iyi satir okunur");
        check(dosya.getHataliSatirSayisi() == 4, "4 bozuk satir sayildi");
        check(dosya.yemekleriYukle("veri/yok_boyle_dosya.txt").isEmpty(), "dosya yoksa bos liste");
        new File(GECICI).delete();
    }

    private static void dogrulamaTestleri() throws GecersizGirdiException {
        check(firlatir("Tuz", -1), "negatif miktar hata verir");
        check(firlatir("Tuz", 0), "sifir miktar hata verir");
        check(firlatir("Tuz", Double.NaN), "NaN miktar hata verir");
        check(firlatir("  ", 1), "bos ad hata verir");
        check(!firlatir("Tuz", 1), "gecerli malzeme hata vermez");

        Yemek y = new AnaYemek("Deneme", "genel", 2);
        check(y.ortalamaPuan() == 0.0, "puan yokken ortalama 0");
        boolean sifir = false;
        boolean alti = false;
        try {
            y.puanVer(0);
        } catch (GecersizGirdiException e) {
            sifir = true;
        }
        try {
            y.puanVer(6);
        } catch (GecersizGirdiException e) {
            alti = true;
        }
        check(sifir && alti, "puan 0 ve 6 reddedilir");
        y.puanVer(1);
        y.puanVer(5);
        check(y.ortalamaPuan() == 3.0, "puan 1 ve 5 kabul, ortalama 3.0");
    }

    private static DolapUrunu urun(String ad, int gunSonra) throws GecersizGirdiException {
        return new DolapUrunu(ad, 1, "adet", LocalDate.now().plusDays(gunSonra));
    }

    private static void dolapTestleri() throws GecersizGirdiException {
        check(Dolap.durumBul(urun("a", -1).kalanGun()).equals("SON KULLANMA GECTI"), "durum -1 gun");
        check(Dolap.durumBul(urun("a", 0).kalanGun()).equals("BUGUN BITIYOR"), "durum 0 gun");
        check(Dolap.durumBul(urun("a", 1).kalanGun()).equals("YAKINDA"), "durum 1 gun");
        check(Dolap.durumBul(urun("a", 3).kalanGun()).equals("YAKINDA"), "durum 3 gun");
        check(Dolap.durumBul(urun("a", 4).kalanGun()).equals("TAZE"), "durum 4 gun");

        Yemek sucuklu = new AnaYemek("Sucuklu yumurta", "etli", 2);
        sucuklu.malzemeEkle(new Malzeme("Sucuk", 100, "g", 1));
        sucuklu.malzemeEkle(new Malzeme("Yumurta", 2, "adet", 5));
        Yemek menemen = new AnaYemek("Menemen", "vegan", 2);
        menemen.malzemeEkle(new Malzeme("Yumurta", 3, "adet", 5));
        menemen.malzemeEkle(new Malzeme("Domates", 2, "adet", 8));
        ArrayList<Yemek> hepsi = new ArrayList<Yemek>();
        hepsi.add(sucuklu);
        hepsi.add(menemen);

        Dolap dolap = new Dolap();
        dolap.ekle(urun("SUCUK", 2));
        dolap.ekle(urun("yumurta", 10));
        dolap.ekle(urun("Domates", -1));
        ArrayList<Yemek> pisirilebilir = dolap.pisirilebilirler(hepsi);
        check(pisirilebilir.size() == 1 && pisirilebilir.get(0) == sucuklu,
                "oneri: tam eslesen yemek bulunur, eksik malzemeli (suresi gecmis domates) bulunmaz");
        ArrayList<String> once = dolap.onceBunuPisir(hepsi);
        check(once.size() == 1 && once.get(0).startsWith("Sucuklu yumurta") && once.get(0).contains("SUCUK (2 gun)"),
                "once bunu pisir: 2 gun kalan sucuk -> sucuklu yumurta");
    }

    // Pencere icin mantik testleri (pencere acilmaz): her slug'in resmi var mi, 58 tarif yukleniyor mu
    private static void resimTestleri() throws Exception {
        java.util.HashMap<String, String> harita = new java.util.HashMap<String, String>();
        boolean hepsiVar = true;
        int satirSayisi = 0;
        try (BufferedReader okuyucu = new BufferedReader(new FileReader("veri/cizim_slug.txt", StandardCharsets.UTF_8))) {
            String satir = okuyucu.readLine();
            while (satir != null) {
                if (!satir.trim().isEmpty()) {
                    String slug = satir.substring(satir.lastIndexOf(';') + 1).trim();
                    harita.put(satir.substring(0, satir.lastIndexOf(';')).trim(), slug);
                    satirSayisi++;
                    if (!new File("resim", slug + "-cizim.jpg").exists()) {
                        hepsiVar = false;
                    }
                }
                satir = okuyucu.readLine();
            }
        }
        check(satirSayisi == 88, "cizim_slug.txt 88 satir");
        check(hepsiVar, "her slug icin resim klasorunde her slug icin cizim var");
        ArrayList<Yemek> tarifler = new DosyaIslemleri().yemekleriYukle("veri/tarifler.txt");
        check(tarifler.size() == 88, "tarifler.txt 88 tarif yukler");
        boolean hepsiEsli = true;
        for (int i = 0; i < tarifler.size(); i++) {
            if (!harita.containsKey(tarifler.get(i).getAd())) {
                hepsiEsli = false;
            }
        }
        check(hepsiEsli, "her tarifin adi cizim_slug.txt icinde var");
    }

    // ---------- Pencere paketi 2: yeni yemek, dolap rengi, oneri sirasi (pencere acilmaz) ----------

    private static ArrayList<String[]> satirlar(String... alanlar) {
        ArrayList<String[]> sonuc = new ArrayList<String[]>();
        for (int i = 0; i + 3 < alanlar.length; i += 4) {
            sonuc.add(new String[] {alanlar[i], alanlar[i + 1], alanlar[i + 2], alanlar[i + 3]});
        }
        return sonuc;
    }

    private static boolean kayitReddedilir(TarifDeposu depo, String ad, String porsiyon, String miktar) throws Exception {
        try {
            YeniYemekDialog.kaydet(depo, "AnaYemek", ad, "etli", porsiyon, satirlar("Tuz", miktar, "g", "1"),
                    "veri/test_yeni_yemek.txt");
            return false;
        } catch (GecersizGirdiException e) {
            return true;
        }
    }

    private static void yeniYemekTestleri() throws Exception {
        File gecici = new File("veri/test_yeni_yemek.txt");
        gecici.delete();
        TarifDeposu depo = new TarifDeposu();
        Yemek y = YeniYemekDialog.kaydet(depo, "Tatli", "Test sütlaç", "tatli", "4",
                satirlar("Süt", "1,5", "litre", "30", "Şeker", "100", "g", ""), "veri/test_yeni_yemek.txt");
        check(depo.getYemekler().size() == 1 && y.tur().equals("Tatli"), "yeni yemek: depoya eklendi");
        ArrayList<Yemek> geri = new DosyaIslemleri().yemekleriYukle("veri/test_yeni_yemek.txt");
        check(geri.size() == 1 && geri.get(0).getAd().equals("Test sütlaç") && geri.get(0).getPorsiyon() == 4
                && geri.get(0).getMalzemeler().size() == 2 && geri.get(0).getMalzemeler().get(0).getMiktar() == 1.5
                && geri.get(0).tur().equals("Tatli"), "yeni yemek: dosyadan geri okununca ayni");
        check(kayitReddedilir(depo, "Bozuk;ad", "4", "1"), "yeni yemek: ';' iceren ad reddedilir");
        check(kayitReddedilir(depo, "  ", "4", "1"), "yeni yemek: bos ad reddedilir");
        check(kayitReddedilir(depo, "Yeni 1", "abc", "1"), "yeni yemek: sayi olmayan porsiyon reddedilir");
        check(kayitReddedilir(depo, "Yeni 2", "4", "-3"), "yeni yemek: negatif miktar reddedilir");
        check(kayitReddedilir(depo, "Test sütlaç", "4", "1"), "yeni yemek: ayni ad ikinci kez reddedilir");
        check(new DosyaIslemleri().yemekleriYukle("veri/test_yeni_yemek.txt").size() == 1,
                "yeni yemek: reddedilenler dosyaya yazilmaz");
        gecici.delete();
    }

    private static void dolapRenkTestleri() {
        check(DolapPaneli.durumRengi(-1).equals(DolapPaneli.KIRMIZI), "dolap rengi: suresi gecen kirmizi");
        check(DolapPaneli.durumRengi(2).equals(DolapPaneli.TURUNCU_RENK), "dolap rengi: 2 gun turuncu");
        check(DolapPaneli.durumRengi(3).equals(DolapPaneli.TURUNCU_RENK), "dolap rengi: 3 gun turuncu");
        check(DolapPaneli.durumRengi(20).equals(DolapPaneli.YESIL_RENK), "dolap rengi: 20 gun yesil");
    }

    private static void oneriSiraTestleri() throws GecersizGirdiException {
        Yemek uzun = new AnaYemek("Uzun omurlu", "etli", 2);
        uzun.malzemeEkle(new Malzeme("Pirinc", 100, "g", 1));
        Yemek kisa = new AnaYemek("Kisa omurlu", "etli", 2);
        kisa.malzemeEkle(new Malzeme("Sucuk", 100, "g", 1));
        ArrayList<Yemek> hepsi = new ArrayList<Yemek>();
        hepsi.add(uzun); // listede once o var
        hepsi.add(kisa);
        Dolap dolap = new Dolap();
        dolap.ekle(urun("Pirinc", 20));
        dolap.ekle(urun("Sucuk", 2));
        ArrayList<Yemek> sirali = OneriDialog.sirala(dolap, hepsi);
        check(sirali.size() == 2 && sirali.get(0) == kisa && sirali.get(1) == uzun,
                "oneri sirasi: 2 gunluk urunun tarifi basta");
        check(OneriDialog.enYakinUrun(dolap, kisa).kalanGun() == 2, "oneri: en yakin urun 2 gun");
    }

    private static void siparisTestleri() throws Exception {
        File gecici = new File("veri/test_siparis.txt");
        gecici.delete();
        SiparisDeposu depo = new SiparisDeposu(gecici.getPath());
        ArrayList<String> satirlar = new ArrayList<String>();
        satirlar.add("Domates 3 adet - 9,00 TL");
        satirlar.add("Tuz 1 kg");
        Siparis s = Siparis.yeni(satirlar, 9);
        depo.ekle(s);
        ArrayList<Siparis> okunan = depo.oku();
        check(okunan.size() == 1 && okunan.get(0).getId().equals(s.getId()) && okunan.get(0).getSatirlar().equals(satirlar)
                && okunan.get(0).getToplam() == 9 && okunan.get(0).getTarih().equals(s.getTarih()),
                "siparis: kayit ve okuma ayni");
        satirlar.add("sonradan eklendi");
        check(s.getSatirlar().size() == 2, "siparis: sepet sonradan degisse de kopya ayni");
        boolean bosHata = false;
        try {
            Siparis.yeni(new ArrayList<String>(), 0);
        } catch (GecersizGirdiException e) {
            bosHata = true;
        }
        check(bosHata, "siparis: bos sepet GecersizGirdiException");
        java.util.HashSet<String> idler = new java.util.HashSet<String>();
        for (int i = 0; i < 200; i++) {
            idler.add(Siparis.yeni(satirlar, 1).getId());
        }
        check(idler.size() == 200, "siparis: 200 id benzersiz");
        gecici.delete();
    }
}
