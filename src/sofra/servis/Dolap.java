package sofra.servis;

import java.time.LocalDate;
import java.util.ArrayList;
import sofra.hata.Dogrulama;
import sofra.hata.GecersizGirdiException;
import sofra.model.DolapUrunu;
import sofra.model.Malzeme;
import sofra.model.Yemek;

// Evdeki urunler. Israfi azaltmak icin: son kullanma tarihi yaklasan urunden yemek onerir.
public class Dolap {

    public static final int VARSAYILAN_RAF_OMRU_GUN = 7; // siparisin tarihi yok; urun basina raf omru sonra

    private ArrayList<DolapUrunu> urunler = new ArrayList<DolapUrunu>();

    public ArrayList<DolapUrunu> getUrunler() {
        return urunler;
    }

    public void ekle(DolapUrunu urun) {
        urunler.add(urun);
    }

    // Kalan gune gore durum yazisi.
    public static String durumBul(int kalanGun) {
        if (kalanGun < 0) {
            return "SON KULLANMA GECTI";
        } else if (kalanGun == 0) {
            return "BUGUN BITIYOR";
        } else if (kalanGun <= 3) {
            return "YAKINDA";
        } else {
            return "TAZE";
        }
    }

    public void listele() {
        if (urunler.isEmpty()) {
            System.out.println("Dolap bos.");
        }
        for (int i = 0; i < urunler.size(); i++) {
            DolapUrunu u = urunler.get(i);
            System.out.printf("  %-14s %7.1f %-8s SKT: %s  (%d gun)  %s%n", u.getAd(), u.getMiktar(), u.getBirim(),
                    u.getSonKullanmaTarihi(), u.kalanGun(), durumBul(u.kalanGun()));
        }
    }

    // Dolapta, tarihi gecmemis ve adi ayni olan urun var mi? (Miktara bakmaz: bilinen sinir.)
    private DolapUrunu bul(String ad) {
        for (int i = 0; i < urunler.size(); i++) {
            DolapUrunu u = urunler.get(i);
            if (u.kalanGun() >= 0 && Dogrulama.normalle(u.getAd()).equals(Dogrulama.normalle(ad))) {
                return u;
            }
        }
        return null;
    }

    // Sepet ipucu icin: ayni adli, tarihi gecmemis urun (yoksa null).
    public DolapUrunu dolaptakiUrun(String ad) {
        return bul(ad);
    }

    // Urun ayni birimde ve gereken miktar kadar var mi? Birim cevirme yok (bilincli sinir).
    public static boolean yeterli(DolapUrunu urun, String birim, double gereken) {
        return urun != null && Dogrulama.normalle(urun.getBirim()).equals(Dogrulama.normalle(birim))
                && urun.getMiktar() + 1e-9 >= gereken;
    }

    // Butun malzemeleri dolapta olan yemekler: "simdi pisirilebilir".
    public ArrayList<Yemek> pisirilebilirler(ArrayList<Yemek> yemekler) {
        ArrayList<Yemek> sonuc = new ArrayList<Yemek>();
        for (int i = 0; i < yemekler.size(); i++) {
            boolean hepsiVar = true;
            ArrayList<Malzeme> malzemeler = yemekler.get(i).getMalzemeler();
            for (int j = 0; j < malzemeler.size(); j++) {
                if (bul(malzemeler.get(j).getAd()) == null) {
                    hepsiVar = false;
                }
            }
            if (hepsiVar && !malzemeler.isEmpty()) {
                sonuc.add(yemekler.get(i));
            }
        }
        return sonuc;
    }

    // Tarihi 0-3 gun icinde bitecek urun kullanan yemekler: "once bunu pisir".
    // Her satir: "Yemek adi  <-  Urun (N gun)".
    public ArrayList<String> onceBunuPisir(ArrayList<Yemek> yemekler) {
        ArrayList<String> sonuc = new ArrayList<String>();
        for (int i = 0; i < yemekler.size(); i++) {
            String bitenler = "";
            ArrayList<Malzeme> malzemeler = yemekler.get(i).getMalzemeler();
            for (int j = 0; j < malzemeler.size(); j++) {
                DolapUrunu u = bul(malzemeler.get(j).getAd());
                if (u != null && u.kalanGun() <= 3) {
                    bitenler += " " + u.getAd() + " (" + u.kalanGun() + " gun)";
                }
            }
            if (!bitenler.isEmpty()) {
                sonuc.add(yemekler.get(i).getAd() + "  <-" + bitenler);
            }
        }
        return sonuc;
    }

    // Siparis satirlarini dolaba katar. Ad+birim (normalle) ve tarih ayniysa miktar toplanir, degilse yeni satir.
    // Eski urunun tarihi hic degismez. Null satir atlanir. Hata olursa dolap ayni kalir (once kopyada calisilir).
    // Doner: eklenen/birlesen satir sayisi.
    public int siparistenEkle(ArrayList<Malzeme> satirlar, LocalDate bugun) throws GecersizGirdiException {
        LocalDate son = bugun.plusDays(VARSAYILAN_RAF_OMRU_GUN);
        ArrayList<DolapUrunu> kopya = new ArrayList<DolapUrunu>(urunler); // DolapUrunu degismez: yuzeysel kopya yeter
        int sayi = 0;
        for (int i = 0; i < satirlar.size(); i++) {
            Malzeme m = satirlar.get(i);
            if (m == null) {
                continue;
            }
            sayi++;
            int yer = -1;
            for (int j = 0; j < kopya.size() && yer < 0; j++) {
                DolapUrunu u = kopya.get(j);
                if (Dogrulama.normalle(u.getAd()).equals(Dogrulama.normalle(m.getAd()))
                        && Dogrulama.normalle(u.getBirim()).equals(Dogrulama.normalle(m.getBirim()))
                        && u.getSonKullanmaTarihi().equals(son)) {
                    yer = j;
                }
            }
            if (yer < 0) {
                kopya.add(new DolapUrunu(m.getAd(), m.getMiktar(), m.getBirim(), son));
            } else { // DolapUrunu'nda setter yok: yenisiyle degistirilir
                DolapUrunu u = kopya.get(yer);
                kopya.set(yer, new DolapUrunu(u.getAd(), u.getMiktar() + m.getMiktar(), u.getBirim(), son));
            }
        }
        urunler.clear();
        urunler.addAll(kopya);
        return sayi;
    }
}
