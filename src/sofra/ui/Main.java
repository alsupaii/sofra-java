package sofra.ui;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Scanner;
import sofra.hata.GecersizGirdiException;
import sofra.model.AnaYemek;
import sofra.model.Corba;
import sofra.model.DolapUrunu;
import sofra.model.Malzeme;
import sofra.model.Tatli;
import sofra.model.Yemek;
import sofra.servis.AlisverisListesi;
import sofra.servis.Dolap;
import sofra.servis.DosyaIslemleri;
import sofra.servis.PuanDeposu;
import sofra.servis.TarifDeposu;

// Konsol menusu. Her secenek hata firlatabilir; hepsi dongude tek yerde yakalanir.
public class Main {

    private static final String TARIFLER = "veri/tarifler.txt";
    private static final String KULLANICI = "veri/kullanici_tarifleri.txt";
    private static final String DOLAP = "veri/dolap.txt";
    private static final String PUANLAR = "veri/puanlar.txt";

    private Scanner girdi = new Scanner(System.in, "UTF-8");
    private TarifDeposu depo = new TarifDeposu();
    private ArrayList<Yemek> kullaniciYemekleri = new ArrayList<Yemek>(); // dosyaya yazilacak olanlar
    private int kullaniciBozukSatir = 0; // kullanici dosyasinda yuklemede atlanan satir sayisi
    private PuanDeposu puanlar = new PuanDeposu(PUANLAR);
    private Dolap dolap = new Dolap();
    private DosyaIslemleri dosya = new DosyaIslemleri();

    public static void main(String[] args) {
        new Main().calistir();
    }

    private void calistir() {
        baslangicYukle();
        boolean devam = true;
        while (devam) {
            menuYazdir();
            try {
                int secim = Integer.parseInt(oku("Seciminiz: "));
                switch (secim) {
                    case 1: tarifleriListele(); break;
                    case 2: tarifAra(); break;
                    case 3: yeniYemekEkle(); break;
                    case 4: puanVer(); break;
                    case 5: alisverisListesiOlustur(); break;
                    case 6: dolabim(); break;
                    case 7: oneriGoster(); break;
                    case 0: devam = false; break;
                    default: System.out.println("Hata: 0 ile 7 arasinda bir sayi girin.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Hata: sayi girmelisiniz.");
            } catch (DateTimeParseException e) {
                System.out.println("Hata: tarih gg.AA.yyyy bicimde ve gecerli olmali (ornek 05.12.2026).");
            } catch (GecersizGirdiException e) {
                System.out.println("Hata: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("Dosya hatasi: " + e.getMessage());
            } catch (NoSuchElementException e) {
                System.out.println("Girdi bitti.");
                devam = false;
            }
        }
        System.out.println("Gule gule!");
    }

    // ---------- Girdi yardimcilari ----------

    private String oku(String soru) {
        System.out.print(soru);
        return girdi.nextLine().trim();
    }

    private int tamSayiOku(String soru) {
        return Integer.parseInt(oku(soru));
    }

    private double ondalikOku(String soru) {
        return Double.parseDouble(oku(soru).replace(',', '.'));
    }

    // ---------- Baslangic ----------

    private void baslangicYukle() {
        try {
            ArrayList<Yemek> hazirlar = dosya.yemekleriYukle(TARIFLER);
            yemekleriDepoyaKoy(hazirlar, false);
            ArrayList<Yemek> kendi = dosya.yemekleriYukle(KULLANICI);
            int atlanan = dosya.getHataliSatirSayisi();
            kullaniciBozukSatir = atlanan;
            yemekleriDepoyaKoy(kendi, true);
            if (atlanan > 0) {
                System.out.println("Uyari: " + KULLANICI + " dosyasinda " + atlanan + " bozuk satir atlandi.");
            }
            ArrayList<DolapUrunu> urunler = dosya.dolapYukle(DOLAP);
            for (int i = 0; i < urunler.size(); i++) {
                dolap.ekle(urunler.get(i));
            }
            if (dosya.getHataliSatirSayisi() > 0) {
                System.out.println("Uyari: " + DOLAP + " dosyasinda " + dosya.getHataliSatirSayisi()
                        + " bozuk satir atlandi.");
            }
            puanlar.yukle(depo.getYemekler());
            if (puanlar.getHataliSatirSayisi() > 0) {
                System.out.println("Uyari: " + PUANLAR + " dosyasinda " + puanlar.getHataliSatirSayisi()
                        + " bozuk satir atlandi; puanlar dosyaya yazilmayacak.");
            }
        } catch (IOException e) {
            System.out.println("Dosya okunamadi: " + e.getMessage());
        }
        System.out.println(depo.getYemekler().size() + " tarif, " + dolap.getUrunler().size() + " dolap urunu yuklendi.");
    }

    private void yemekleriDepoyaKoy(ArrayList<Yemek> liste, boolean kullaniciMi) {
        for (int i = 0; i < liste.size(); i++) {
            try {
                depo.ekle(liste.get(i));
                if (kullaniciMi) {
                    kullaniciYemekleri.add(liste.get(i));
                }
            } catch (GecersizGirdiException e) {
                System.out.println("Atlandi: " + e.getMessage());
            }
        }
    }

    private void menuYazdir() {
        System.out.println();
        System.out.println("=== SOFRA: israfi azaltan mutfak asistani ===");
        System.out.println("1) Tarifleri listele");
        System.out.println("2) Tarif ara");
        System.out.println("3) Yeni yemek ekle");
        System.out.println("4) Yemege puan ver");
        System.out.println("5) Alisveris listesi olustur");
        System.out.println("6) Dolabim");
        System.out.println("7) Elimdekiyle ne pisirebilirim / once bunu pisir");
        System.out.println("0) Cikis");
    }

    // ---------- Secenekler ----------

    private void tarifleriListele() throws GecersizGirdiException {
        depo.listele();
        String id = oku("Detay icin yemek id'si (bos = geri): ");
        if (!id.isEmpty()) {
            depo.bul(Integer.parseInt(id)).bilgiYazdir();
        }
    }

    private void tarifAra() {
        String tur = oku("1) Ada gore  2) Kategoriye gore: ");
        if (tur.equals("1")) {
            TarifDeposu.yazdir(depo.ara(oku("Adda gecen metin: ")));
        } else if (tur.equals("2")) {
            String kategori = oku("Kategori (etli, tavuklu, balik, vegan, tatli, ...): ");
            double enAzPuan = ondalikOku("En az ortalama puan (0 = fark etmez): ");
            TarifDeposu.yazdir(depo.ara(kategori, enAzPuan));
        } else {
            System.out.println("Hata: 1 ya da 2 girin.");
        }
    }

    private void yeniYemekEkle() throws GecersizGirdiException, IOException {
        String ad = oku("Yemek adi: ");
        int tur = tamSayiOku("Tur (1 Corba, 2 Ana yemek, 3 Tatli): ");
        String kategori = oku("Kategori (ornek: etli, vegan): ");
        int porsiyon = tamSayiOku("Kac kisilik: ");
        Yemek yemek;
        if (tur == 1) {
            yemek = new Corba(ad, kategori, porsiyon);
        } else if (tur == 2) {
            yemek = new AnaYemek(ad, kategori, porsiyon);
        } else if (tur == 3) {
            yemek = new Tatli(ad, kategori, porsiyon);
        } else {
            throw new GecersizGirdiException("Tur 1, 2 ya da 3 olmali.");
        }
        malzemeleriAl(yemek);
        if (kullaniciBozukSatir > 0) { // dosya yeniden yazilirsa bozuk satirlar kalici silinir
            throw new GecersizGirdiException(KULLANICI + " dosyasinda " + kullaniciBozukSatir
                    + " bozuk satir var, kaydedilirse kaybolur. Once dosyayi duzeltin.");
        }
        depo.ekle(yemek);
        ArrayList<Yemek> kopya = new ArrayList<Yemek>(kullaniciYemekleri);
        kopya.add(yemek);
        try {
            dosya.yemekleriKaydet(KULLANICI, kopya);
        } catch (IOException e) {
            depo.getYemekler().remove(yemek); // yazilamadiysa bellekte de kalmasin
            throw e;
        }
        kullaniciYemekleri.add(yemek);
        System.out.println("Eklendi ve kaydedildi: " + yemek.getAd() + " (id " + yemek.getId() + ")");
    }

    // Malzemeler tek tek sorulur. Hatali malzeme icin yalniz o malzeme tekrar sorulur.
    private void malzemeleriAl(Yemek yemek) {
        boolean bitti = false;
        while (!bitti) {
            String ad = oku("Malzeme adi (bos = bitir): ");
            if (ad.isEmpty()) {
                bitti = true;
            } else {
                try {
                    double miktar = ondalikOku("  Miktar: ");
                    String birim = oku("  Birim (g, adet, yemek kasigi...): ");
                    double fiyat = ondalikOku("  Birim fiyat TL (fiyat yoksa 0): ");
                    yemek.malzemeEkle(new Malzeme(ad, miktar, birim, fiyat));
                } catch (NumberFormatException e) {
                    System.out.println("  Hata: sayi girmelisiniz. Malzeme eklenmedi.");
                } catch (GecersizGirdiException e) {
                    System.out.println("  Hata: " + e.getMessage() + " Malzeme eklenmedi.");
                }
            }
        }
        if (yemek.getMalzemeler().isEmpty()) {
            System.out.println("  Uyari: hic malzeme eklenmedi.");
        }
    }

    private void puanVer() throws GecersizGirdiException {
        Yemek yemek = depo.bul(tamSayiOku("Yemek id: "));
        try {
            puanlar.puanVer(yemek, tamSayiOku("Puan (1-5): ")); // bellege verir + dosyaya yazar
        } catch (IOException e) {
            System.out.println("Dosya hatasi: " + e.getMessage()); // puan bellekte duruyor
        }
        System.out.printf("%s yeni ortalama puan: %.1f%n", yemek.getAd(), yemek.ortalamaPuan());
    }

    private void alisverisListesiOlustur() throws GecersizGirdiException {
        String[] idler = oku("Yemek id'leri, bosluk ile (ornek: 1 5): ").split("\\s+");
        ArrayList<Yemek> secilenler = new ArrayList<Yemek>();
        for (int i = 0; i < idler.length; i++) {
            secilenler.add(depo.bul(Integer.parseInt(idler[i])));
        }
        String kisi = oku("Kac kisilik pisecek? (bos = tarifteki porsiyon): ");
        AlisverisListesi liste = new AlisverisListesi();
        for (int i = 0; i < secilenler.size(); i++) {
            double carpan = 1;
            if (!kisi.isEmpty()) {
                carpan = (double) Integer.parseInt(kisi) / secilenler.get(i).getPorsiyon();
            }
            liste.yemekEkle(secilenler.get(i), carpan);
        }
        System.out.println("--- Alisveris listesi ---");
        liste.yazdir();
    }

    private void dolabim() throws GecersizGirdiException, IOException {
        dolap.listele();
        String ad = oku("Yeni urun adi (bos = geri): ");
        if (ad.isEmpty()) {
            return;
        }
        double miktar = ondalikOku("  Miktar: ");
        String birim = oku("  Birim: ");
        LocalDate tarih = LocalDate.parse(oku("  Son kullanma tarihi (gg.AA.yyyy): "), DosyaIslemleri.TARIH);
        dolap.ekle(new DolapUrunu(ad, miktar, birim, tarih));
        dosya.dolapKaydet(DOLAP, dolap.getUrunler());
        System.out.println("Dolaba eklendi ve kaydedildi.");
    }

    private void oneriGoster() {
        System.out.println("--- Simdi pisirilebilir (butun malzemeler dolapta) ---");
        TarifDeposu.yazdir(dolap.pisirilebilirler(depo.getYemekler()));
        System.out.println("--- Once bunu pisir (son kullanma tarihi 3 gun icinde) ---");
        ArrayList<String> oneriler = dolap.onceBunuPisir(depo.getYemekler());
        if (oneriler.isEmpty()) {
            System.out.println("  (sonuc yok)");
        }
        for (int i = 0; i < oneriler.size(); i++) {
            System.out.println("  " + oneriler.get(i));
        }
    }
}
