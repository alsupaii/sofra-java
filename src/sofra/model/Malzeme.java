package sofra.model;

import sofra.hata.Dogrulama;
import sofra.hata.GecersizGirdiException;

// Bir tarifteki tek malzeme satiri. Alanlar private, degisiklik setter ile ve kontrollu.
public final class Malzeme {

    private String ad;
    private double miktar;
    private String birim;
    private double birimFiyat; // TL / 1 birim. 0 = fiyat yok.

    public Malzeme(String ad, double miktar, String birim, double birimFiyat) throws GecersizGirdiException {
        setAd(ad);
        setMiktar(miktar);
        setBirim(birim);
        setBirimFiyat(birimFiyat);
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) throws GecersizGirdiException {
        this.ad = Dogrulama.metinKontrol(ad, "Malzeme adi");
    }

    public double getMiktar() {
        return miktar;
    }

    public void setMiktar(double miktar) throws GecersizGirdiException {
        this.miktar = Dogrulama.pozitifKontrol(miktar, "Miktar");
    }

    public String getBirim() {
        return birim;
    }

    public void setBirim(String birim) throws GecersizGirdiException {
        this.birim = Dogrulama.metinKontrol(birim, "Birim");
    }

    public double getBirimFiyat() {
        return birimFiyat;
    }

    public void setBirimFiyat(double birimFiyat) throws GecersizGirdiException {
        this.birimFiyat = Dogrulama.negatifOlmayanKontrol(birimFiyat, "Birim fiyat");
    }

    public double toplamFiyat() {
        return miktar * birimFiyat;
    }

    @Override
    public boolean equals(Object diger) {
        if (!(diger instanceof Malzeme)) {
            return false;
        }
        Malzeme m = (Malzeme) diger;
        return ad.equals(m.ad) && birim.equals(m.birim)
                && miktar == m.miktar && birimFiyat == m.birimFiyat;
    }

    @Override
    public int hashCode() {
        return ad.hashCode() + birim.hashCode();
    }

    @Override
    public String toString() {
        return ad + " " + miktar + " " + birim;
    }
}
