package sofra.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import sofra.hata.Dogrulama;
import sofra.hata.GecersizGirdiException;
import sofra.model.AnaYemek;
import sofra.model.Corba;
import sofra.model.Malzeme;
import sofra.model.Tatli;
import sofra.model.Yemek;
import sofra.servis.DosyaIslemleri;
import sofra.servis.TarifDeposu;

// Kalitim: JDialog'dan turer. Konsoldaki "yeni yemek ekle" (Main.yeniYemekEkle) ile ayni servis cagrilari kullanilir.
public final class YeniYemekDialog extends JDialog {

    private static final long serialVersionUID = 1L;
    public static final String[] TURLER = {"AnaYemek", "Corba", "Tatli"};

    private transient TarifDeposu depo;
    private String yol;
    private transient Yemek kaydedilen; // basarili kayittan sonra dolar

    private JTextField ad = new JTextField(22);
    private JComboBox<String> tur = new JComboBox<String>(TURLER);
    private JTextField kategori = new JTextField(22);
    private JTextField porsiyon = new JTextField("4", 6);
    private JPanel satirlar = new JPanel(new GridLayout(0, 4, 6, 6));
    private ArrayList<JTextField[]> malzemeAlanlari = new ArrayList<JTextField[]>();
    private JLabel hata = new JLabel(" ");

    public YeniYemekDialog(Frame sahip, TarifDeposu depo, String yol) {
        super(sahip, "Yeni yemek ekle", true);
        this.depo = depo;
        this.yol = yol;
        getContentPane().setBackground(Tema.KREM);
        setLayout(new BorderLayout(0, 10));

        JPanel ust = new JPanel(new GridLayout(0, 2, 8, 8));
        ust.setOpaque(false);
        ust.add(etiket("Yemek adı"));
        ust.add(ad);
        ust.add(etiket("Tür"));
        ust.add(tur);
        ust.add(etiket("Kategori (etli, vegan...)"));
        ust.add(kategori);
        ust.add(etiket("Kaç kişilik"));
        ust.add(porsiyon);

        satirlar.setOpaque(false);
        satirlar.add(etiket("Malzeme"));
        satirlar.add(etiket("Miktar"));
        satirlar.add(etiket("Birim"));
        satirlar.add(etiket("Birim fiyat (TL)"));
        for (int i = 0; i < 3; i++) {
            malzemeSatiriEkle();
        }
        JScrollPane kaydirma = Tema.kaydirma(satirlar);
        kaydirma.setPreferredSize(new Dimension(520, 170));

        JPanel orta = new JPanel(new BorderLayout(0, 8));
        orta.setOpaque(false);
        orta.add(ust, BorderLayout.NORTH);
        orta.add(kaydirma, BorderLayout.CENTER);
        orta.setBorder(BorderFactory.createEmptyBorder(14, 16, 0, 16));

        JButton malzemeEkle = Tema.dugme("Malzeme ekle", Tema.CIZGI, Tema.YAZI);
        malzemeEkle.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                malzemeSatiriEkle();
                satirlar.revalidate();
            }
        });
        JButton kaydet = Tema.dugme("Kaydet", Tema.YESIL, Color.WHITE);
        kaydet.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                kaydetTiklandi();
            }
        });
        JButton vazgec = Tema.dugme("Vazgeç", Tema.TURUNCU, Tema.YAZI);
        vazgec.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        JPanel dugmeler = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        dugmeler.setOpaque(false);
        dugmeler.add(malzemeEkle);
        dugmeler.add(vazgec);
        dugmeler.add(kaydet);

        hata.setForeground(Color.RED);
        hata.setFont(Tema.KALIN);
        JPanel alt = new JPanel(new BorderLayout(0, 8));
        alt.setOpaque(false);
        alt.setBorder(BorderFactory.createEmptyBorder(0, 16, 14, 16));
        alt.add(hata, BorderLayout.NORTH);
        alt.add(dugmeler, BorderLayout.SOUTH);

        add(orta, BorderLayout.CENTER);
        add(alt, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(sahip);
    }

    private JLabel etiket(String yazi) {
        JLabel l = new JLabel(yazi);
        l.setFont(Tema.KALIN);
        l.setForeground(Tema.YAZI);
        return l;
    }

    private void malzemeSatiriEkle() {
        JTextField[] alanlar = new JTextField[4];
        for (int i = 0; i < alanlar.length; i++) {
            alanlar[i] = new JTextField(8);
            satirlar.add(alanlar[i]);
        }
        malzemeAlanlari.add(alanlar);
    }

    private void kaydetTiklandi() {
        ArrayList<String[]> girilenler = new ArrayList<String[]>();
        for (int i = 0; i < malzemeAlanlari.size(); i++) {
            JTextField[] a = malzemeAlanlari.get(i);
            girilenler.add(new String[] {a[0].getText(), a[1].getText(), a[2].getText(), a[3].getText()});
        }
        try {
            kaydedilen = kaydet(depo, (String) tur.getSelectedItem(), ad.getText(), kategori.getText(),
                    porsiyon.getText(), girilenler, yol);
            dispose();
        } catch (GecersizGirdiException e) {
            hata.setText(e.getMessage()); // Istisna mesaji kirmizi etikette gosterilir, program cokmez
            pack();
        } catch (IOException e) {
            hata.setText("Dosyaya yazılamadı: " + e.getMessage());
            pack();
        }
    }

    public Yemek getKaydedilen() {
        return kaydedilen;
    }

    // Pencere olmadan da cagrilabilen kayit mantigi (testler bunu cagirir).
    // Sira: yemegi kur ve dogrula -> depoya ekle (ayni ad reddedilir) -> kullanici dosyasina yaz.
    // malzemeler: her satir {ad, miktar, birim, fiyat}; tamamen bos satir atlanir.
    public static Yemek kaydet(TarifDeposu depo, String tur, String ad, String kategori, String porsiyon,
            ArrayList<String[]> malzemeler, String yol) throws GecersizGirdiException, IOException {
        Yemek yemek = yemekKur(tur, ad, kategori, sayiOku(porsiyon, "Porsiyon", true));
        for (int i = 0; i < malzemeler.size(); i++) {
            String[] s = malzemeler.get(i);
            if (s[0].trim().isEmpty() && s[1].trim().isEmpty() && s[2].trim().isEmpty() && s[3].trim().isEmpty()) {
                continue;
            }
            double miktar = sayiOku(s[1], "Miktar", false);
            double fiyat = s[3].trim().isEmpty() ? 0 : sayiOku(s[3], "Birim fiyat", false);
            yemek.malzemeEkle(new Malzeme(s[0], miktar, s[2], fiyat));
        }
        if (yemek.getMalzemeler().isEmpty()) {
            throw new GecersizGirdiException("En az bir malzeme girin.");
        }
        DosyaIslemleri dosya = new DosyaIslemleri();
        ArrayList<Yemek> kullanici = dosya.yemekleriYukle(yol);
        if (dosya.getHataliSatirSayisi() > 0) { // yeniden yazmak bozuk satirlari kalici siler
            throw new GecersizGirdiException("Dosyada " + dosya.getHataliSatirSayisi()
                    + " bozuk satır var, kaydedilirse kaybolur. Önce dosyayı düzeltin.");
        }
        depo.ekle(yemek);
        kullanici.add(yemek);
        try {
            dosya.yemekleriKaydet(yol, kullanici);
        } catch (IOException e) {
            depo.getYemekler().remove(yemek); // yazilamadiysa bellekte de kalmasin, tekrar denenebilsin
            throw e;
        }
        return yemek;
    }

    private static Yemek yemekKur(String tur, String ad, String kategori, double porsiyon)
            throws GecersizGirdiException {
        int kisi = (int) porsiyon;
        if (kisi != porsiyon) {
            throw new GecersizGirdiException("Porsiyon tam sayı olmalı.");
        }
        Dogrulama.metinKontrol(ad, "Yemek adi");
        if ("Corba".equals(tur)) {
            return new Corba(ad, kategori, kisi);
        } else if ("Tatli".equals(tur)) {
            return new Tatli(ad, kategori, kisi);
        } else if ("AnaYemek".equals(tur)) {
            return new AnaYemek(ad, kategori, kisi);
        }
        throw new GecersizGirdiException("Tur AnaYemek, Corba ya da Tatli olmali.");
    }

    // Virgullu yazimi da kabul eder (4,5). Sayi degilse istisna.
    private static double sayiOku(String metin, String alan, boolean pozitif) throws GecersizGirdiException {
        try {
            double d = Double.parseDouble(metin.trim().replace(',', '.'));
            return pozitif ? Dogrulama.pozitifKontrol(d, alan) : d;
        } catch (NumberFormatException e) {
            throw new GecersizGirdiException(alan + " sayı olmalı.");
        }
    }
}
