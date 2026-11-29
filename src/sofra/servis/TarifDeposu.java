package sofra.servis;

import java.util.ArrayList;
import sofra.hata.Dogrulama;
import sofra.hata.GecersizGirdiException;
import sofra.model.Yemek;

// Butun yemeklerin tutuldugu liste.
public class TarifDeposu {

    private ArrayList<Yemek> yemekler = new ArrayList<Yemek>();

    public ArrayList<Yemek> getYemekler() {
        return yemekler;
    }

    // Ayni adli ikinci yemegi kabul etmez.
    public void ekle(Yemek yeni) throws GecersizGirdiException {
        for (int i = 0; i < yemekler.size(); i++) {
            if (Dogrulama.normalle(yemekler.get(i).getAd()).equals(Dogrulama.normalle(yeni.getAd()))) {
                throw new GecersizGirdiException("Bu adda bir yemek zaten var: " + yeni.getAd());
            }
        }
        yemekler.add(yeni);
    }

    public Yemek bul(int id) throws GecersizGirdiException {
        for (int i = 0; i < yemekler.size(); i++) {
            if (yemekler.get(i).getId() == id) {
                return yemekler.get(i);
            }
        }
        throw new GecersizGirdiException("Bu id ile yemek yok: " + id);
    }

    public void listele() {
        yazdir(yemekler);
    }

    // Verilen listeyi satir satir yazar (arama sonuclari icin de kullanilir).
    public static void yazdir(ArrayList<Yemek> liste) {
        if (liste.isEmpty()) {
            System.out.println("  (sonuc yok)");
        }
        for (int i = 0; i < liste.size(); i++) {
            Yemek y = liste.get(i);
            System.out.printf("%3d. %-32s %-9s %-9s %d kisilik%n",
                    y.getId(), y.getAd(), y.tur(), y.getKategori(), y.getPorsiyon());
        }
    }

    // Overload 1: adinda aranan metin geciyorsa.
    public ArrayList<Yemek> ara(String ad) {
        ArrayList<Yemek> bulunanlar = new ArrayList<Yemek>();
        String aranan = Dogrulama.normalle(ad);
        for (int i = 0; i < yemekler.size(); i++) {
            if (Dogrulama.normalle(yemekler.get(i).getAd()).contains(aranan)) {
                bulunanlar.add(yemekler.get(i));
            }
        }
        return bulunanlar;
    }

    // Overload 2: kategorisi esit ve ortalama puani en az istenen kadar ise. 0 yazarsan puan fark etmez.
    public ArrayList<Yemek> ara(String kategori, double enAzPuan) {
        ArrayList<Yemek> bulunanlar = new ArrayList<Yemek>();
        String aranan = Dogrulama.normalle(kategori);
        for (int i = 0; i < yemekler.size(); i++) {
            Yemek y = yemekler.get(i);
            if (Dogrulama.normalle(y.getKategori()).equals(aranan) && y.ortalamaPuan() >= enAzPuan) {
                bulunanlar.add(y);
            }
        }
        return bulunanlar;
    }
}
