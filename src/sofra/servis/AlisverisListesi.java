package sofra.servis;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import sofra.hata.Dogrulama;
import sofra.hata.GecersizGirdiException;
import sofra.model.Malzeme;
import sofra.model.Yemek;

// Secilen yemeklerin malzemelerini tek listede toplar.
// Anahtar = ad + "|" + birim. Ayni ad ve ayni birim -> miktar toplanir.
// Birim farkliysa ayri satir olur. Birim cevirme YOK (bilinen sinir).
public class AlisverisListesi {

    private HashMap<String, Malzeme> satirlar = new HashMap<String, Malzeme>();

    public static String anahtar(Malzeme m) {
        return Dogrulama.normalle(m.getAd()) + "|" + Dogrulama.normalle(m.getBirim());
    }

    // carpan: 1 = tarifteki porsiyon, 2 = iki kati.
    public void malzemeEkle(Malzeme m, double carpan) throws GecersizGirdiException {
        Dogrulama.pozitifKontrol(carpan, "Carpan");
        String key = anahtar(m);
        Malzeme mevcut = satirlar.get(key);
        if (mevcut == null) {
            // Kopya al: tarifin kendi malzemesi degismesin.
            satirlar.put(key, new Malzeme(m.getAd(), m.getMiktar() * carpan, m.getBirim(), m.getBirimFiyat()));
        } else {
            mevcut.setMiktar(mevcut.getMiktar() + m.getMiktar() * carpan);
        }
    }

    public void yemekEkle(Yemek yemek, double carpan) throws GecersizGirdiException {
        for (int i = 0; i < yemek.getMalzemeler().size(); i++) {
            malzemeEkle(yemek.getMalzemeler().get(i), carpan);
        }
    }

    public int satirSayisi() {
        return satirlar.size();
    }

    public Malzeme getSatir(String ad, String birim) {
        return satirlar.get(Dogrulama.normalle(ad) + "|" + Dogrulama.normalle(birim));
    }

    public double toplamMaliyet() {
        double toplam = 0;
        for (Malzeme m : satirlar.values()) {
            toplam += m.toplamFiyat();
        }
        return toplam;
    }

    public int fiyatsizSatirSayisi() {
        int sayi = 0;
        for (Malzeme m : satirlar.values()) {
            if (m.getBirimFiyat() == 0) {
                sayi++;
            }
        }
        return sayi;
    }

    public void yazdir() {
        ArrayList<String> anahtarlar = new ArrayList<String>(satirlar.keySet());
        Collections.sort(anahtarlar); // HashMap sirasizdir, ekranda duzgun gorunsun diye siralariz
        for (int i = 0; i < anahtarlar.size(); i++) {
            Malzeme m = satirlar.get(anahtarlar.get(i));
            System.out.printf("  %-22s %8.2f %-14s %8.2f TL%n",
                    m.getAd(), m.getMiktar(), m.getBirim(), m.toplamFiyat());
        }
        System.out.printf("TOPLAM: %.2f TL  (fiyati olmayan %d satir sayilmadi)%n",
                toplamMaliyet(), fiyatsizSatirSayisi());
    }
}
