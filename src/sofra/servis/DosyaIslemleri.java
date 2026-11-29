package sofra.servis;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import sofra.hata.GecersizGirdiException;
import sofra.model.AnaYemek;
import sofra.model.Corba;
import sofra.model.DolapUrunu;
import sofra.model.Malzeme;
import sofra.model.Tatli;
import sofra.model.Yemek;

// Dosya bicimi (her satir ';' ile ayrilir, ';' iceren ad kabul edilmez):
//   yemek : tur;ad;kategori;porsiyon;malzemeSayisi;(ad;miktar;birim;birimFiyat) x malzemeSayisi
//   dolap : ad;miktar;birim;gg.AA.yyyy
public class DosyaIslemleri {

    public static final DateTimeFormatter TARIH = DateTimeFormatter.ofPattern("dd.MM.uuuu")
            .withResolverStyle(ResolverStyle.STRICT); // 31.02.2026 gibi tarihleri reddeder

    private int hataliSatirSayisi = 0; // son yukleme cagrisinda atlanan satirlar

    public int getHataliSatirSayisi() {
        return hataliSatirSayisi;
    }

    // ---------- Yemekler ----------

    public void yemekleriKaydet(String yol, ArrayList<Yemek> yemekler) throws IOException {
        ArrayList<String> satirlar = new ArrayList<String>();
        for (int i = 0; i < yemekler.size(); i++) {
            satirlar.add(yemekSatiri(yemekler.get(i)));
        }
        guvenliYaz(yol, satirlar);
    }

    // Once yol.tmp'ye yazar, sonra yerine tasir: yazma yarida kalirsa eski dosya bozulmaz.
    private void guvenliYaz(String yol, ArrayList<String> satirlar) throws IOException {
        Path hedef = Path.of(yol);
        Path gecici = Path.of(yol + ".tmp");
        try {
            Files.write(gecici, satirlar, StandardCharsets.UTF_8);
            try {
                Files.move(gecici, hedef, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(gecici, hedef, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            Files.deleteIfExists(gecici);
            throw e;
        }
    }

    private String yemekSatiri(Yemek y) {
        String satir = y.tur() + ";" + y.getAd() + ";" + y.getKategori() + ";" + y.getPorsiyon()
                + ";" + y.getMalzemeler().size();
        for (int i = 0; i < y.getMalzemeler().size(); i++) {
            Malzeme m = y.getMalzemeler().get(i);
            satir += ";" + m.getAd() + ";" + m.getMiktar() + ";" + m.getBirim() + ";" + m.getBirimFiyat();
        }
        return satir;
    }

    // Dosya yoksa bos liste doner. Bozuk satir atlanir, sayisi hataliSatirSayisi'nda kalir.
    public ArrayList<Yemek> yemekleriYukle(String yol) throws IOException {
        ArrayList<Yemek> sonuc = new ArrayList<Yemek>();
        hataliSatirSayisi = 0;
        File dosya = new File(yol);
        if (!dosya.exists()) {
            return sonuc;
        }
        try (BufferedReader okuyucu = new BufferedReader(new FileReader(dosya, StandardCharsets.UTF_8))) {
            String satir = okuyucu.readLine();
            while (satir != null) {
                if (!satir.trim().isEmpty()) {
                    try {
                        sonuc.add(yemekOlustur(satir));
                    } catch (GecersizGirdiException | NumberFormatException e) {
                        hataliSatirSayisi++;
                    }
                }
                satir = okuyucu.readLine();
            }
        }
        return sonuc;
    }

    private Yemek yemekOlustur(String satir) throws GecersizGirdiException {
        String[] p = satir.split(";", -1); // -1: sondaki bos alanlari da say
        if (p.length < 5) {
            throw new GecersizGirdiException("Alan sayisi yanlis.");
        }
        int malzemeSayisi = Integer.parseInt(p[4]);
        // bolme: 4 * malzemeSayisi int tasmasin
        if (malzemeSayisi < 0 || malzemeSayisi > (p.length - 5) / 4 || p.length != 5 + 4 * malzemeSayisi) {
            throw new GecersizGirdiException("Alan sayisi yanlis.");
        }
        int porsiyon = Integer.parseInt(p[3]);
        Yemek yemek;
        if (p[0].equals("Corba")) {
            yemek = new Corba(p[1], p[2], porsiyon);
        } else if (p[0].equals("Tatli")) {
            yemek = new Tatli(p[1], p[2], porsiyon);
        } else if (p[0].equals("AnaYemek")) {
            yemek = new AnaYemek(p[1], p[2], porsiyon);
        } else {
            throw new GecersizGirdiException("Bilinmeyen tur: " + p[0]);
        }
        for (int i = 0; i < malzemeSayisi; i++) {
            int bas = 5 + 4 * i;
            yemek.malzemeEkle(new Malzeme(p[bas], Double.parseDouble(p[bas + 1]), p[bas + 2],
                    Double.parseDouble(p[bas + 3])));
        }
        return yemek;
    }

    // ---------- Dolap ----------

    public void dolapKaydet(String yol, ArrayList<DolapUrunu> urunler) throws IOException {
        ArrayList<String> satirlar = new ArrayList<String>();
        for (int i = 0; i < urunler.size(); i++) {
            DolapUrunu u = urunler.get(i);
            satirlar.add(u.getAd() + ";" + u.getMiktar() + ";" + u.getBirim() + ";"
                    + u.getSonKullanmaTarihi().format(TARIH));
        }
        guvenliYaz(yol, satirlar);
    }

    public ArrayList<DolapUrunu> dolapYukle(String yol) throws IOException {
        ArrayList<DolapUrunu> sonuc = new ArrayList<DolapUrunu>();
        hataliSatirSayisi = 0;
        File dosya = new File(yol);
        if (!dosya.exists()) {
            return sonuc;
        }
        try (BufferedReader okuyucu = new BufferedReader(new FileReader(dosya, StandardCharsets.UTF_8))) {
            String satir = okuyucu.readLine();
            while (satir != null) {
                if (!satir.trim().isEmpty()) {
                    try {
                        String[] p = satir.split(";", -1);
                        if (p.length != 4) {
                            throw new GecersizGirdiException("Alan sayisi yanlis.");
                        }
                        sonuc.add(new DolapUrunu(p[0], Double.parseDouble(p[1]), p[2],
                                LocalDate.parse(p[3], TARIH)));
                    } catch (GecersizGirdiException | NumberFormatException | DateTimeParseException e) {
                        hataliSatirSayisi++;
                    }
                }
                satir = okuyucu.readLine();
            }
        }
        return sonuc;
    }
}
