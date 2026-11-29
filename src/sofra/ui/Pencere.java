package sofra.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import sofra.hata.GecersizGirdiException;
import sofra.model.Yemek;
import sofra.servis.DosyaIslemleri;
import sofra.servis.FiyatKaynagi;
import sofra.servis.PuanDeposu;
import sofra.servis.TarifDeposu;

// Ana pencere. Kalitim: JFrame'den turer. Kompozisyon: depo, paneller bu sinifin parcasi.
// Sol: arama + liste. Orta: tarif karti. Sag (hep gorunur): sepet.
public final class Pencere extends JFrame {

    private static final long serialVersionUID = 1L;

    private transient TarifDeposu depo = tarifleriYukle();
    private HashMap<String, String> slugHaritasi = Tema.slugHaritasi();

    private DefaultListModel<Yemek> listeModeli = new DefaultListModel<Yemek>();
    private JList<Yemek> liste = new JList<Yemek>(listeModeli);
    // Bos ve odakta degilken gri "Tarif ara..." ipucunu cizen anonim alt sinif (kalitim + ezme)
    private JTextField arama = new JTextField() {
        private static final long serialVersionUID = 1L;

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && !isFocusOwner()) {
                g.setColor(new Color(0x9AA39C));
                g.setFont(getFont());
                g.drawString("Tarif ara...", getInsets().left, (getHeight() + g.getFontMetrics().getAscent()
                        - g.getFontMetrics().getDescent()) / 2);
            }
        }
    };
    private DolapPaneli dolapPaneli = new DolapPaneli("veri/dolap.txt", depo);
    private JTabbedPane sekmeler = new JTabbedPane();
    private SepetPaneli sepetPaneli = new SepetPaneli("veri/siparisler.txt");
    private transient PuanDeposu puanDeposu = new PuanDeposu("veri/puanlar.txt");
    private TarifKartiPaneli tarifKarti =new TarifKartiPaneli(sepetPaneli, slugHaritasi);

    public Pencere() {
        super("Sofra");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        puanlariYukle();
        getContentPane().setBackground(Tema.KREM);
        setLayout(new BorderLayout());
        add(new Tema.Baslik("Sofra", "Ne pişirsek? Tarifini seç, malzemeni sepete at."), BorderLayout.NORTH);

        JPanel orta = new JPanel(new BorderLayout(14, 0));
        orta.setBackground(Tema.KREM);
        orta.setBorder(BorderFactory.createEmptyBorder(0, 16, 16, 0));
        orta.add(solPanel(), BorderLayout.WEST);
        orta.add(tarifKarti, BorderLayout.CENTER);
        sekmeler.setFont(Tema.KALIN);
        sekmeler.setBackground(Tema.KREM);
        sekmeler.addTab("Tarifler", orta);
        sekmeler.addTab("Dolabım", dolapPaneli);
        add(sekmeler, BorderLayout.CENTER);

        // Sepet sekmelerin disinda: hangi sekme acik olursa olsun hep gorunur.
        JPanel sag = new JPanel(new BorderLayout());
        sag.setOpaque(false);
        sag.setBorder(BorderFactory.createEmptyBorder(8, 0, 16, 16));
        sag.add(sepetPaneli, BorderLayout.CENTER);
        add(sag, BorderLayout.EAST);

        tarifKarti.dolapAyarla(dolapPaneli.getDolap());
        tarifKarti.fiyatKaynagiAyarla(fiyatKaynagiYukle());
        sepetPaneli.dolabaBagla(dolapPaneli::siparistenEkle);
        listeyiSuz();
        setSize(1280, 800);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);
    }

    // ---------- veri ----------

    // Tarifler yuklendikten sonra bir kez: kayitli puanlari yemeklere isler, PuanSatiri'na depoyu verir.
    private void puanlariYukle() {
        try {
            puanDeposu.yukle(depo.getYemekler());
            if (puanDeposu.getHataliSatirSayisi() > 0) {
                System.out.println("Uyari: veri/puanlar.txt dosyasinda " + puanDeposu.getHataliSatirSayisi()
                        + " bozuk satir atlandi; puanlar dosyaya yazilmayacak.");
            }
        } catch (IOException e) {
            System.out.println("Puanlar okunamadi: " + e.getMessage());
        }
        tarifKarti.puanDeposuAyarla(puanDeposu);
    }

    // Yalniz gosterim icin: veri/fiyat-magaza.txt. Okunamazsa bos kalir ("Market verisi yok").
    private static FiyatKaynagi fiyatKaynagiYukle() {
        FiyatKaynagi k = new FiyatKaynagi();
        try {
            k.yukle("veri/fiyat-magaza.txt");
        } catch (IOException e) {
            System.out.println("Market verisi okunamadi: " + e.getMessage());
        }
        return k;
    }

    static TarifDeposu tarifleriYukle() {
        TarifDeposu depo = new TarifDeposu();
        DosyaIslemleri dosya = new DosyaIslemleri();
        String[] yollar = {"veri/tarifler.txt", "veri/kullanici_tarifleri.txt"};
        for (int k = 0; k < yollar.length; k++) {
            try {
                ArrayList<Yemek> yemekler = dosya.yemekleriYukle(yollar[k]);
                for (int i = 0; i < yemekler.size(); i++) {
                    try {
                        depo.ekle(yemekler.get(i));
                    } catch (GecersizGirdiException e) {
                        System.out.println("Atlandi: " + e.getMessage());
                    }
                }
            } catch (IOException e) {
                System.out.println("Dosya okunamadi: " + e.getMessage());
            }
        }
        return depo;
    }

    // ---------- sol: arama + liste ----------

    private JPanel solPanel() {
        JPanel sol = new JPanel(new BorderLayout(0, 10));
        sol.setOpaque(false);
        sol.setPreferredSize(new Dimension(250, 100));

        arama.setFont(Tema.GOVDE);
        arama.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Tema.CIZGI, 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        arama.setToolTipText("Tarif ara");
        // Odak gelince/gidince ipucu yeniden boyansin (FocusListener arayuzu, anonim sinif)
        arama.addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                arama.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                arama.repaint();
            }
        });
        // Yazdikca suz: DocumentListener (arayuz) anonim sinifla gerceklestirilir
        arama.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                listeyiSuz();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                listeyiSuz();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                listeyiSuz();
            }
        });

        liste.setCellRenderer(new TarifHucresi(slugHaritasi));
        liste.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        liste.addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    tarifKarti.goster(liste.getSelectedValue());
                }
            }
        });
        JScrollPane kaydirma = Tema.kaydirma(liste);
        kaydirma.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        sol.add(arama, BorderLayout.NORTH);
        sol.add(kaydirma, BorderLayout.CENTER);

        JPanel ekDugmeler = new JPanel(new GridLayout(2, 1, 0, 8));
        ekDugmeler.setOpaque(false);
        JButton yeniYemek = Tema.dugme("Yeni yemek ekle", Tema.YESIL, Color.WHITE);
        yeniYemek.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                yeniYemekAc();
            }
        });
        JButton oneri = Tema.dugme("Elimdekiyle ne pişirebilirim", Tema.TURUNCU, Tema.YAZI);
        oneri.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                oneriAc();
            }
        });
        ekDugmeler.add(yeniYemek);
        ekDugmeler.add(oneri);
        sol.add(ekDugmeler, BorderLayout.SOUTH);
        return sol;
    }

    private void listeyiSuz() {
        String aranan = Tema.kucukHarf(arama.getText().trim());
        Yemek onceki = liste.getSelectedValue();
        listeModeli.clear();
        ArrayList<Yemek> hepsi = depo.getYemekler();
        for (int i = 0; i < hepsi.size(); i++) {
            if (Tema.kucukHarf(hepsi.get(i).getAd()).contains(aranan)) {
                listeModeli.addElement(hepsi.get(i));
            }
        }
        if (listeModeli.getSize() == 0) {
            tarifKarti.goster(null);
        } else if (onceki != null && listeModeli.contains(onceki)) {
            liste.setSelectedValue(onceki, true);
        } else {
            liste.setSelectedIndex(0);
        }
    }

    // ---------- islemler ----------

    // Yeni yemek penceresi: kayit basarili olursa liste yenilenir ve yeni yemek secilir.
    private void yeniYemekAc() {
        YeniYemekDialog d = new YeniYemekDialog(this, depo, "veri/kullanici_tarifleri.txt");
        d.setVisible(true);
        Yemek yeni = d.getKaydedilen();
        if (yeni != null) {
            arama.setText("");
            listeyiSuz();
            liste.setSelectedValue(yeni, true);
        }
    }

    private void oneriAc() {
        new OneriDialog(this, dolapPaneli.getDolap(), depo.getYemekler()).setVisible(true);
    }

    public void sekmeSec(int sira) {
        sekmeler.setSelectedIndex(sira);
    }

    // Public: pencere disindan da (ornegin ekran goruntusu programindan) cagrilabilir.
    public void tarifSec(int sira) {
        if (sira >= 0 && sira < listeModeli.getSize()) {
            liste.setSelectedIndex(sira);
        }
    }

    public void sepeteEkle() {
        tarifKarti.sepeteEkle();
    }
}
