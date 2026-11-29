package sofra.model;

import java.util.ArrayList;
import sofra.hata.Dogrulama;
import sofra.hata.GecersizGirdiException;

// Butun yemeklerin atasi. Soyut sinif: "sadece Yemek" nesnesi uretilemez, Corba/AnaYemek/Tatli uretilir.
public abstract class Yemek implements Puanlanabilir {

    private static int sayac = 0; // her yeni yemekte 1 artar, id buradan gelir

    private final int id;
    private String ad;
    private String kategori;
    private int porsiyon;
    private ArrayList<Malzeme> malzemeler = new ArrayList<Malzeme>();
    private ArrayList<Integer> puanlar = new ArrayList<Integer>();

    public Yemek(String ad, String kategori, int porsiyon) throws GecersizGirdiException {
        this.ad = Dogrulama.metinKontrol(ad, "Yemek adi");
        this.kategori = Dogrulama.metinKontrol(kategori, "Kategori");
        if (porsiyon < 1) {
            throw new GecersizGirdiException("Porsiyon en az 1 olmali.");
        }
        this.porsiyon = porsiyon;
        sayac++;
        this.id = sayac;
    }

    // Alt siniflar bunu kendine gore yazar (override). Dosyaya yazarken de bu ad kullanilir.
    public abstract String tur();

    // Alt siniflar bunu kendine gore yazar (override).
    public abstract void bilgiYazdir();

    public int getId() {
        return id;
    }

    public String getAd() {
        return ad;
    }

    public String getKategori() {
        return kategori;
    }

    public int getPorsiyon() {
        return porsiyon;
    }

    public ArrayList<Malzeme> getMalzemeler() {
        return malzemeler;
    }

    public void malzemeEkle(Malzeme malzeme) {
        malzemeler.add(malzeme);
    }

    public double toplamMaliyet() {
        double toplam = 0;
        for (int i = 0; i < malzemeler.size(); i++) {
            toplam += malzemeler.get(i).toplamFiyat();
        }
        return toplam;
    }

    @Override
    public void puanVer(int puan) throws GecersizGirdiException {
        if (puan < 1 || puan > 5) {
            throw new GecersizGirdiException("Puan 1 ile 5 arasinda olmali.");
        }
        puanlar.add(puan);
    }

    @Override
    public double ortalamaPuan() {
        if (puanlar.isEmpty()) {
            return 0.0;
        }
        int toplam = 0;
        for (int i = 0; i < puanlar.size(); i++) {
            toplam += puanlar.get(i);
        }
        return (double) toplam / puanlar.size();
    }

    // Alt siniflarin ortak kullandigi yazdirma kismi.
    protected void ortakBilgiYazdir() {
        System.out.println(id + ". " + ad + "  (" + kategori + ", " + porsiyon + " kisilik)");
        if (puanlar.isEmpty()) {
            System.out.println("   Puan: henuz yok");
        } else {
            System.out.printf("   Puan: %.1f (%d oy)%n", ortalamaPuan(), puanlar.size());
        }
        for (int i = 0; i < malzemeler.size(); i++) {
            Malzeme m = malzemeler.get(i);
            System.out.println("   - " + m.getMiktar() + " " + m.getBirim() + " " + m.getAd());
        }
        System.out.printf("   Tahmini maliyet: %.2f TL (fiyati olmayan malzemeler sayilmaz)%n", toplamMaliyet());
    }

    @Override
    public boolean equals(Object diger) {
        if (!(diger instanceof Yemek)) {
            return false;
        }
        Yemek y = (Yemek) diger;
        return tur().equals(y.tur()) && ad.equals(y.ad) && kategori.equals(y.kategori)
                && porsiyon == y.porsiyon && malzemeler.equals(y.malzemeler);
    }

    @Override
    public int hashCode() {
        return ad.hashCode();
    }
}
