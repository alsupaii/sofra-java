package sofra.hata;

import java.util.Locale;

// Tum siniflarin kullandigi kucuk kontrol metotlari.
public class Dogrulama {

    // Turkce kurallari: buyuk I noktasiz kucuk i olur, buyuk noktali I de i olur.
    private static final Locale TURKCE = Locale.forLanguageTag("tr");

    // Bosluklari kirp, Turkce kucuk harfe cevir. Karsilastirma icin kullanilir.
    public static String normalle(String metin) {
        return metin.trim().toLowerCase(TURKCE);
    }

    // Ad, kategori, birim gibi metinler: bos olamaz, ';' icermemeli (dosya ayiraci).
    public static String metinKontrol(String deger, String alanAdi) throws GecersizGirdiException {
        if (deger == null || deger.trim().isEmpty()) {
            throw new GecersizGirdiException(alanAdi + " bos olamaz.");
        }
        if (deger.indexOf(';') >= 0) {
            throw new GecersizGirdiException(alanAdi + " ';' karakterini icermemeli.");
        }
        return deger.trim();
    }

    // Miktar gibi sayilar: sifirdan buyuk olmali.
    public static double pozitifKontrol(double sayi, String alanAdi) throws GecersizGirdiException {
        if (Double.isNaN(sayi) || Double.isInfinite(sayi) || sayi <= 0) {
            throw new GecersizGirdiException(alanAdi + " sifirdan buyuk bir sayi olmali.");
        }
        return sayi;
    }

    // Fiyat gibi sayilar: sifir olabilir, negatif olamaz.
    public static double negatifOlmayanKontrol(double sayi, String alanAdi) throws GecersizGirdiException {
        if (Double.isNaN(sayi) || Double.isInfinite(sayi) || sayi < 0) {
            throw new GecersizGirdiException(alanAdi + " negatif olamaz.");
        }
        return sayi;
    }
}
