package sofra.model;

import sofra.hata.GecersizGirdiException;

public class Corba extends Yemek {

    public Corba(String ad, String kategori, int porsiyon) throws GecersizGirdiException {
        super(ad, kategori, porsiyon);
    }

    @Override
    public String tur() {
        return "Corba";
    }

    @Override
    public void bilgiYazdir() {
        System.out.println("[CORBA] Sicak servis edilir, yaninda ekmek iyi gider.");
        ortakBilgiYazdir();
    }
}
