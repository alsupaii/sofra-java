package sofra.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import sofra.hata.Dogrulama;
import sofra.hata.GecersizGirdiException;

// Dolaptaki (evdeki) bir urun ve son kullanma tarihi.
public class DolapUrunu {

    private String ad;
    private double miktar;
    private String birim;
    private LocalDate sonKullanmaTarihi;

    public DolapUrunu(String ad, double miktar, String birim, LocalDate sonKullanmaTarihi)
            throws GecersizGirdiException {
        this.ad = Dogrulama.metinKontrol(ad, "Urun adi");
        this.miktar = Dogrulama.pozitifKontrol(miktar, "Miktar");
        this.birim = Dogrulama.metinKontrol(birim, "Birim");
        if (sonKullanmaTarihi == null) {
            throw new GecersizGirdiException("Son kullanma tarihi bos olamaz.");
        }
        this.sonKullanmaTarihi = sonKullanmaTarihi;
    }

    public String getAd() {
        return ad;
    }

    public double getMiktar() {
        return miktar;
    }

    public String getBirim() {
        return birim;
    }

    public LocalDate getSonKullanmaTarihi() {
        return sonKullanmaTarihi;
    }

    // Bugunden son kullanma tarihine kac gun var? Gecmisse eksi sayi doner.
    public int kalanGun() {
        return (int) ChronoUnit.DAYS.between(LocalDate.now(), sonKullanmaTarihi);
    }
}
