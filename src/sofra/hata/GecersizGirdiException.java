package sofra.hata;

// Kullanici hatali veri girince firlatilir. "Checked" oldugu icin yakalamak zorunludur.
public class GecersizGirdiException extends Exception {

    private static final long serialVersionUID = 1L; // derleyici uyarisini onler

    public GecersizGirdiException(String mesaj) {
        super(mesaj);
    }
}
