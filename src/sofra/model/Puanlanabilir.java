package sofra.model;

import sofra.hata.GecersizGirdiException;

// Puan alabilen her sinif bu arayuzu uygular.
public interface Puanlanabilir {

    // puan 1 ile 5 arasinda olmali.
    void puanVer(int puan) throws GecersizGirdiException;

    // Hic puan yoksa 0.0 doner.
    double ortalamaPuan();
}
