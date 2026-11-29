package sofra.servis;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;
import sofra.hata.GecersizGirdiException;

// Sepetin o anki kopyasi: satir metinleri + toplam. Degistirilemez. Gercek satin alma degil, sadece liste kaydi.
public final class Siparis {

    private final String id;
    private final LocalDateTime tarih;
    private final ArrayList<String> satirlar;
    private final double toplam;

    public Siparis(String id, LocalDateTime tarih, ArrayList<String> satirlar, double toplam) {
        this.id = id;
        this.tarih = tarih;
        this.satirlar = new ArrayList<String>(satirlar); // kopya: sepet sonra degisse de siparis ayni kalir
        this.toplam = toplam;
    }

    // Yeni siparis: bos sepet gecersizdir.
    public static Siparis yeni(ArrayList<String> satirlar, double toplam) throws GecersizGirdiException {
        if (satirlar == null || satirlar.isEmpty()) {
            throw new GecersizGirdiException("Sepet bos, siparis verilemez.");
        }
        return new Siparis(UUID.randomUUID().toString().substring(0, 8), LocalDateTime.now().withNano(0), satirlar, toplam);
    }

    public String getId() {
        return id;
    }

    public LocalDateTime getTarih() {
        return tarih;
    }

    public ArrayList<String> getSatirlar() {
        return new ArrayList<String>(satirlar);
    }

    public double getToplam() {
        return toplam;
    }
}
