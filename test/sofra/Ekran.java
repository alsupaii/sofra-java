package sofra;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import sofra.model.DolapUrunu;
import sofra.model.Malzeme;
import sofra.model.Yemek;
import sofra.servis.Dolap;
import sofra.servis.DosyaIslemleri;
import sofra.servis.Siparis;
import sofra.servis.SiparisDeposu;
import sofra.servis.TarifDeposu;
import sofra.ui.OneriDialog;
import sofra.ui.SepetPaneli;
import sofra.ui.Tema;
import sofra.ui.Pencere;
import sofra.ui.YeniYemekDialog;

// Kanit: pencere ve diyaloglari gostermeden BufferedImage'a cizer, docs\ekran-*.png olarak kaydeder.
public class Ekran {

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                try {
                    anaEkran();
                    bosSepetEkrani();
                    dolapEkrani();
                    yeniYemekEkrani();
                    oneriEkrani();
                    siparisEkrani();
                } catch (Exception e) {
                    throw new IllegalStateException(e);
                }
            }
        });
    }

    private static void anaEkran() throws Exception {
        int[][] boyutlar = {{1000, 650}, {1280, 800}, {1600, 900}};
        for (int i = 0; i < boyutlar.length; i++) {
            Pencere p = new Pencere();
            p.pack();
            p.setSize(boyutlar[i][0], boyutlar[i][1]);
            p.tarifSec(0);
            p.sepeteEkle();
            p.tarifSec(2);
            p.sepeteEkle();
            p.tarifSec(1);
            p.pack();
            p.setSize(boyutlar[i][0], boyutlar[i][1]);
            malzemeSatiriSec(p.getContentPane(), 3); // fiyat kaynagi etiketi gorunsun (pencere acmaz)
            yaz(p, "docs/ekran-ana-" + boyutlar[i][0] + ".png");
        }
    }

    // Bos sepet: "Sepet bos..." yazisi gorunur.
    private static void bosSepetEkrani() throws Exception {
        Pencere p = new Pencere();
        p.pack();
        p.setSize(1280, 800);
        yaz(p, "docs/ekran-bos-sepet.png");
    }

    private static void dolapEkrani() throws Exception {
        Pencere p = new Pencere();
        p.pack();
        p.setSize(1120, 560);
        p.sekmeSec(1);
        yaz(p, "docs/ekran-dolap.png");
    }

    // Alanlari doldurur, ';' iceren ad ile Kaydet'e basar: kirmizi hata etiketi gorunur.
    private static void yeniYemekEkrani() throws Exception {
        YeniYemekDialog d = new YeniYemekDialog(null, new TarifDeposu(), "veri/ekran_gecici.txt");
        ArrayList<JTextField> alanlar = new ArrayList<JTextField>();
        alanBul(d.getContentPane(), alanlar);
        String[] degerler = {"S\u00fctla\u00e7;", "tatl\u0131", "6", "S\u00fct", "1", "litre", "30", "Pirin\u00e7", "100",
            "g", "12", "\u015eeker", "150", "g", "0,5"};
        for (int i = 0; i < degerler.length && i < alanlar.size(); i++) {
            alanlar.get(i).setText(degerler[i]);
        }
        butonBul(d.getContentPane(), "Kaydet").doClick();
        yaz(d, "docs/ekran-yeni-yemek.png");
    }

    // Dolap: her tarifin ilk malzemesi farkli gun sayisiyla. Menemen (2 gun) en basta cikmali.
    private static void oneriEkrani() throws Exception {
        ArrayList<Yemek> yemekler = new DosyaIslemleri().yemekleriYukle("veri/tarifler.txt");
        int[] sira = {3, 2, 4};
        int[] gun = {2, 9, 25};
        Dolap dolap = new Dolap();
        HashSet<String> eklenen = new HashSet<String>();
        for (int k = 0; k < sira.length; k++) {
            ArrayList<Malzeme> m = yemekler.get(sira[k]).getMalzemeler();
            for (int i = 0; i < m.size(); i++) {
                if (eklenen.add(m.get(i).getAd())) {
                    int g = (i == 0) ? gun[k] : 30;
                    dolap.ekle(new DolapUrunu(m.get(i).getAd(), 1, "adet", LocalDate.now().plusDays(g)));
                }
            }
        }
        OneriDialog d = new OneriDialog(null, dolap, yemekler);
        yaz(d, "docs/ekran-oneri.png");
    }

    // Siparis onay kutusu ve gecmis penceresi: siparisler gecici dosyaya yazilir, veri\siparisler.txt'ye dokunulmaz.
    private static void siparisEkrani() throws Exception {
        File gecici = File.createTempFile("sofra_siparis", ".txt");
        gecici.delete();
        try {
            ArrayList<Yemek> yemekler = new DosyaIslemleri().yemekleriYukle("veri/tarifler.txt");
            SepetPaneli sepet = new SepetPaneli(gecici.getPath());
            sepet.ekle(yemekler.get(0).getMalzemeler(), 1);
            sepet.ekle(yemekler.get(3).getMalzemeler(), 1);
            yaz(sepet.onayPenceresi(new boolean[1]), "docs/ekran-siparis.png");

            SiparisDeposu depo = new SiparisDeposu(gecici.getPath());
            for (int k = 1; k <= 2; k++) {
                ArrayList<String> satirlar = new ArrayList<String>();
                ArrayList<Malzeme> m = yemekler.get(k).getMalzemeler();
                double toplam = 0;
                for (int i = 0; i < m.size(); i++) {
                    satirlar.add(m.get(i).getAd() + " " + Tema.sayi(m.get(i).getMiktar()) + " " + m.get(i).getBirim());
                    toplam += m.get(i).toplamFiyat();
                }
                depo.ekle(Siparis.yeni(satirlar, toplam));
            }
            yaz(sepet.gecmisPenceresi(), "docs/ekran-siparis-gecmis.png");
        } finally {
            gecici.delete();
        }
    }

    private static void alanBul(Container kap, ArrayList<JTextField> sonuc) {
        Component[] c = kap.getComponents();
        for (int i = 0; i < c.length; i++) {
            if (c[i] instanceof JTextField) {
                sonuc.add((JTextField) c[i]);
            } else if (c[i] instanceof Container) {
                alanBul((Container) c[i], sonuc);
            }
        }
    }

    // Ilk JTable'da satiri secer: tarif kartindaki fiyat kaynagi etiketini doldurur.
    private static boolean malzemeSatiriSec(Container kap, int satir) {
        Component[] c = kap.getComponents();
        for (int i = 0; i < c.length; i++) {
            if (c[i] instanceof JTable) {
                ((JTable) c[i]).setRowSelectionInterval(satir, satir);
                return true;
            }
            if (c[i] instanceof Container && malzemeSatiriSec((Container) c[i], satir)) {
                return true;
            }
        }
        return false;
    }

    private static AbstractButton butonBul(Container kap, String yazi) {
        Component[] c = kap.getComponents();
        for (int i = 0; i < c.length; i++) {
            if (c[i] instanceof AbstractButton && yazi.equals(((AbstractButton) c[i]).getText())) {
                return (AbstractButton) c[i];
            }
            if (c[i] instanceof Container) {
                AbstractButton b = butonBul((Container) c[i], yazi);
                if (b != null) {
                    return b;
                }
            }
        }
        return null;
    }

    // Pencere gosterilmedigi icin once pack() ile boyut, sonra yerlesim, sonra cizim; en son dispose().
    private static void yaz(Window w, String yol) throws Exception {
        BufferedImage resim = new BufferedImage(w.getWidth(), w.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = resim.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, resim.getWidth(), resim.getHeight());
        javax.swing.JRootPane kok = ((javax.swing.RootPaneContainer) w).getRootPane();
        kok.setSize(resim.getWidth(), resim.getHeight());
        yerlestir(kok);
        kok.paint(g);
        g.dispose();
        w.dispose();
        ImageIO.write(resim, "png", new File(yol));
        System.out.println("Yazildi: " + yol);
    }

    private static void yerlestir(Container kap) {
        kap.doLayout();
        Component[] cocuklar = kap.getComponents();
        for (int i = 0; i < cocuklar.length; i++) {
            if (cocuklar[i] instanceof Container) {
                yerlestir((Container) cocuklar[i]);
            }
        }
    }
}
