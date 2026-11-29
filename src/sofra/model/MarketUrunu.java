package sofra.model;

import java.time.LocalDate;
import sofra.hata.Dogrulama;
import sofra.hata.GecersizGirdiException;

// Bir malzemenin bir marketteki urunu (fiyat-magaza.txt satiri). Degismez: alanlar private final.
public final class MarketUrunu {

    private final String malzemeAdi;
    private final String market; // gorunur ad: "BİM", "Migros"
    private final String urunAdi; // marka urun adinin icinde
    private final String paket;
    private final double fiyat;
    private final LocalDate tarih;

    public MarketUrunu(String malzemeAdi, String market, String urunAdi, String paket, double fiyat, LocalDate tarih)
            throws GecersizGirdiException {
        this.malzemeAdi = Dogrulama.metinKontrol(malzemeAdi, "Malzeme adi");
        this.market = Dogrulama.metinKontrol(market, "Market");
        this.urunAdi = Dogrulama.metinKontrol(urunAdi, "Urun adi");
        this.paket = Dogrulama.metinKontrol(paket, "Paket");
        this.fiyat = Dogrulama.pozitifKontrol(fiyat, "Fiyat");
        if (tarih == null) {
            throw new GecersizGirdiException("Tarih bos olamaz.");
        }
        this.tarih = tarih;
    }

    public String getMalzemeAdi() {
        return malzemeAdi;
    }

    public String getMarket() {
        return market;
    }

    public String getUrunAdi() {
        return urunAdi;
    }

    public String getPaket() {
        return paket;
    }

    public double getFiyat() {
        return fiyat;
    }

    public LocalDate getTarih() {
        return tarih;
    }

    @Override
    public String toString() {
        return market + " " + urunAdi + " " + fiyat;
    }
}
