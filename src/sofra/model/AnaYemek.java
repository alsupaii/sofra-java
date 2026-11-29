package sofra.model;

import sofra.hata.GecersizGirdiException;

public class AnaYemek extends Yemek {

    public AnaYemek(String ad, String kategori, int porsiyon) throws GecersizGirdiException {
        super(ad, kategori, porsiyon);
    }

    @Override
    public String tur() {
        return "AnaYemek";
    }

    @Override
    public void bilgiYazdir() {
        System.out.println("[ANA YEMEK] Ana yemek olarak servis edilir.");
        ortakBilgiYazdir();
    }
}
