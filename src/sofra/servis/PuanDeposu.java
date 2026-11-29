package sofra.servis;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import sofra.hata.GecersizGirdiException;
import sofra.model.Yemek;

// Puanlari yemek ADIYLA saklar (id'ler her calismada degisir). Satir: yemekAdi;puan1;puan2;...
public class PuanDeposu {

    private final String yol;
    private final LinkedHashMap<String, ArrayList<Integer>> puanlar = new LinkedHashMap<String, ArrayList<Integer>>();
    private final List<String> bilinmeyenSatirlar = new ArrayList<String>(); // yemegi yuklenmemis satirlar, ham
    private int hataliSatirSayisi = 0; // son yuklemede atlanan satirlar

    public PuanDeposu(String yol) {
        this.yol = yol;
    }

    public int getHataliSatirSayisi() {
        return hataliSatirSayisi;
    }

    // Dosya yoksa puan yok, hata degil. Puanlar Yemek.puanVer ile islenir: 1-5 kurali tek yerde kalir.
    // Bozuk satir (bilinmeyen yemek, sayi olmayan, 1-5 disi puan) atlanir ve sayilir.
    public void yukle(List<Yemek> yemekler) throws IOException {
        hataliSatirSayisi = 0;
        puanlar.clear();
        bilinmeyenSatirlar.clear();
        if (!new File(yol).exists()) {
            return;
        }
        List<String> satirlar = Files.readAllLines(Path.of(yol), StandardCharsets.UTF_8);
        for (String satir : satirlar) {
            if (!satir.trim().isEmpty() && !satirYukle(satir, yemekler)) {
                hataliSatirSayisi++;
            }
        }
    }

    private boolean satirYukle(String satir, List<Yemek> yemekler) {
        String[] p = satir.split(";");
        Yemek yemek = null;
        for (Yemek y : yemekler) {
            if (y.getAd().equals(p[0])) {
                yemek = y;
            }
        }
        if (yemek == null) {
            bilinmeyenSatirlar.add(satir); // yemek silinmis/adi degismis olabilir: veri kaybolmasin, aynen geri yazilir
            return true;
        }
        if (p.length < 2) {
            return false;
        }
        ArrayList<Integer> liste = new ArrayList<Integer>();
        try {
            for (int i = 1; i < p.length; i++) {
                int puan = Integer.parseInt(p[i].trim());
                if (puan < 1 || puan > 5) {
                    return false;
                }
                liste.add(puan);
            }
            for (int puan : liste) {
                yemek.puanVer(puan);
            }
        } catch (NumberFormatException | GecersizGirdiException e) {
            return false; // once hepsi dogrulanir: bozuk satir bellegi degistirmez
        }
        puanlar.computeIfAbsent(yemek.getAd(), k -> new ArrayList<Integer>()).addAll(liste);
        return true;
    }

    // Puani yemege verir ve dosyaya yazar. Puan bellekte kalir; dosya yazilamazsa IOException gelir.
    public void puanVer(Yemek yemek, int puan) throws GecersizGirdiException, IOException {
        if (hataliSatirSayisi > 0) { // yeniden yazmak bozuk satirlari kalici siler; bellek de degismez
            throw new IOException(yol + " dosyasinda " + hataliSatirSayisi
                    + " bozuk satir var; puan kaydedilmedi, dosya uzerine yazilmadi.");
        }
        yemek.puanVer(puan);
        puanlar.computeIfAbsent(yemek.getAd(), k -> new ArrayList<Integer>()).add(puan);
        Path gecici = Path.of(yol + ".tmp");
        try {
            yaz(gecici);
            Files.move(gecici, Path.of(yol), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            Files.deleteIfExists(gecici);
            throw e;
        }
    }

    private void yaz(Path gecici) throws IOException {
        BufferedWriter yazici = null;
        IOException yazmaHatasi = null;
        try {
            yazici = Files.newBufferedWriter(gecici, StandardCharsets.UTF_8);
            for (String ad : puanlar.keySet()) {
                StringBuilder satir = new StringBuilder(ad);
                for (int puan : puanlar.get(ad)) {
                    satir.append(';').append(puan);
                }
                yazici.write(satir.toString());
                yazici.newLine();
            }
            for (String satir : bilinmeyenSatirlar) {
                yazici.write(satir);
                yazici.newLine();
            }
        } catch (IOException e) {
            yazmaHatasi = new IOException("Puanlar yazilamadi: " + e.getMessage(), e);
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
}
