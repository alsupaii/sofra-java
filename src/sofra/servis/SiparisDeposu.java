package sofra.servis;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import sofra.hata.GecersizGirdiException;

// Siparisleri dosyaya ekler, gecmisi okur. Satir: id;tarih;toplam;satir1|satir2|...
public class SiparisDeposu {

    private final String yol;

    public SiparisDeposu(String yol) {
        this.yol = yol;
    }

    public void ekle(Siparis s) throws GecersizGirdiException, IOException {
        if (s == null || s.getSatirlar().isEmpty()) {
            throw new GecersizGirdiException("Sepet bos, siparis kaydedilemez.");
        }
        BufferedWriter yazici = null;
        IOException yazmaHatasi = null;
        try {
            yazici = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(yol, true), StandardCharsets.UTF_8));
            yazici.write(s.getId() + ";" + s.getTarih() + ";" + String.format(Locale.ROOT, "%.2f", s.getToplam()) + ";"
                    + String.join("|", s.getSatirlar()));
            yazici.newLine();
        } catch (IOException e) {
            yazmaHatasi = new IOException("Siparis yazilamadi: " + e.getMessage(), e);
            throw yazmaHatasi;
        } finally {
            if (yazici != null) {
                try {
                    yazici.close();
                } catch (IOException e) {
                    // close() son tamponu yazar; hatasi yutulmaz. Onceki hata varsa ona eklenir.
                    if (yazmaHatasi == null) {
                        throw new IOException("Dosya kapatilamadi: " + e.getMessage(), e);
                    }
                    yazmaHatasi.addSuppressed(e);
                }
            }
        }
    }

    // Dosya yoksa bos liste. Bozuk satirlar atlanir.
    public ArrayList<Siparis> oku() throws IOException {
        ArrayList<Siparis> sonuc = new ArrayList<Siparis>();
        if (!new File(yol).exists()) {
            return sonuc;
        }
        List<String> satirlar = Files.readAllLines(new File(yol).toPath(), StandardCharsets.UTF_8);
        for (int i = 0; i < satirlar.size(); i++) {
            String[] p = satirlar.get(i).split(";", 4);
            if (p.length < 4) {
                continue;
            }
            try {
                sonuc.add(new Siparis(p[0], LocalDateTime.parse(p[1]), new ArrayList<String>(Arrays.asList(p[3].split("\\|"))),
                        Double.parseDouble(p[2])));
            } catch (RuntimeException e) {
                System.out.println("Bozuk siparis satiri atlandi: " + (i + 1));
            }
        }
        return sonuc;
    }
}
