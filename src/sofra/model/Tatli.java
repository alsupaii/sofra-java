package sofra.model;

import sofra.hata.GecersizGirdiException;

public class Tatli extends Yemek {

    public Tatli(String ad, String kategori, int porsiyon) throws GecersizGirdiException {
        super(ad, kategori, porsiyon);
    }

    @Override
    public String tur() {
        return "Tatli";
    }

    @Override
    public void bilgiYazdir() {
        System.out.println("[TATLI] Yemekten sonra servis edilir.");
        ortakBilgiYazdir();
    }
}
