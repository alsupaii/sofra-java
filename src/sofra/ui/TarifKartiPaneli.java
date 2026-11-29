package sofra.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.time.format.DateTimeFormatter;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import sofra.model.Malzeme;
import sofra.model.MarketUrunu;
import sofra.model.Yemek;
import sofra.servis.Dolap;
import sofra.servis.FiyatKaynagi;

// Secili tarifin karti: resim, ad, puan, kisi sayisi, malzeme tablosu, "Sepete ekle".
public final class TarifKartiPaneli extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final String KAYNAK_ONEK = "Fiyat kaynağı: ";
    private static final DateTimeFormatter TARIH = DateTimeFormatter.ofPattern("dd.MM.uuuu");

    private final transient SepetPaneli sepet;
    private final HashMap<String, String> slugHaritasi;
    private PuanSatiri puanSatiri = new PuanSatiri();
    private MalzemeModeli malzemeModeli = new MalzemeModeli();
    private JTable malzemeTablosu = new JTable(malzemeModeli);
    private JLabel tabakResmi = new JLabel();
    private JLabel yemekAdi = new JLabel(" ");
    private JLabel yemekBilgi = new JLabel(" ");
    private JLabel yemekToplam = new JLabel(" ");
    private JSpinner porsiyonSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
    private JTextArea kaynakEtiketi = new JTextArea(2, 20); // etiket gibi, ama dar pencerede satir kirar
    private final HashMap<String, Integer> kisiHaritasi = new HashMap<String, Integer>(); // tarif adi -> son kisi sayisi (yalniz bu oturum)
    private transient Yemek secili;
    private transient FiyatKaynagi fiyatKaynagi;

    public void puanDeposuAyarla(sofra.servis.PuanDeposu puanDeposu) {
        puanSatiri.depoAyarla(puanDeposu);
    }

    public void fiyatKaynagiAyarla(FiyatKaynagi fiyatKaynagi) {
        this.fiyatKaynagi = fiyatKaynagi;
    }

    public TarifKartiPaneli(SepetPaneli sepet, HashMap<String, String> slugHaritasi) {
        super(new BorderLayout(0, 12));
        this.sepet = sepet;
        this.slugHaritasi = slugHaritasi;
        Tema.kart(this);

        yemekAdi.setFont(Tema.BASLIK.deriveFont(20f)); // 24 punto dar pencerede uzun adi keser
        yemekAdi.setForeground(Tema.YAZI);
        yemekBilgi.setFont(Tema.GOVDE);
        yemekBilgi.setForeground(Tema.SOLUK);
        yemekToplam.setFont(Tema.FIYAT);
        yemekToplam.setForeground(Tema.YESIL);
        tabakResmi.setPreferredSize(new Dimension(150, 150));

        JLabel porsiyonYazi = new JLabel("Kişi sayısı:");
        porsiyonYazi.setFont(Tema.KALIN);
        porsiyonYazi.setForeground(Tema.YAZI);
        porsiyonSpinner.setFont(Tema.GOVDE);
        porsiyonSpinner.setPreferredSize(new Dimension(70, 30));
        porsiyonSpinner.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                porsiyonDegisti();
            }
        });
        JPanel porsiyonSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        porsiyonSatiri.setOpaque(false);
        porsiyonSatiri.add(porsiyonYazi);
        porsiyonSatiri.add(porsiyonSpinner);

        JPanel yazilar = new JPanel();
        yazilar.setOpaque(false);
        yazilar.setLayout(new BoxLayout(yazilar, BoxLayout.Y_AXIS));
        for (Component c : new Component[] {yemekAdi, yemekBilgi, puanSatiri, porsiyonSatiri, yemekToplam}) {
            ((JComponent) c).setAlignmentX(LEFT_ALIGNMENT);
            yazilar.add(c);
            yazilar.add(Box.createVerticalStrut(10));
        }

        JPanel ust = new JPanel(new BorderLayout(12, 0));
        ust.setOpaque(false);
        ust.add(tabakResmi, BorderLayout.WEST);
        ust.add(yazilar, BorderLayout.CENTER);

        Tema.tablo(malzemeTablosu);
        int[] genislik = {105, 60, 80, 75, 40, 250}; // Malzeme, Miktar, Birim, Fiyat, Al, Dolapta
        for (int i = 0; i < genislik.length; i++) {
            malzemeTablosu.getColumnModel().getColumn(i).setPreferredWidth(genislik[i]);
        }
        malzemeTablosu.getColumnModel().getColumn(4).setMaxWidth(50);
        malzemeTablosu.getColumnModel().getColumn(1).setMinWidth(60);
        Tema.hizala(malzemeTablosu, 1, SwingConstants.RIGHT);
        Tema.hizala(malzemeTablosu, 3, SwingConstants.RIGHT);
        JScrollPane kaydirma = Tema.kaydirma(malzemeTablosu);
        kaynakEtiketi.setFont(Tema.GOVDE);
        kaynakEtiketi.setForeground(Tema.SOLUK);
        kaynakEtiketi.setEditable(false);
        kaynakEtiketi.setFocusable(false);
        kaynakEtiketi.setOpaque(false);
        kaynakEtiketi.setLineWrap(true);
        kaynakEtiketi.setWrapStyleWord(true);
        kaynakEtiketi.setText(KAYNAK_ONEK + "bir malzeme seçin");
        malzemeTablosu.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    kaynakGuncelle();
                }
            }
        });
        JPanel orta = new JPanel(new BorderLayout(0, 4));
        orta.setOpaque(false);
        orta.add(kaydirma, BorderLayout.CENTER);
        orta.add(kaynakEtiketi, BorderLayout.SOUTH);

        JButton ekle = Tema.dugme("Sepete ekle", Tema.YESIL, Color.WHITE);
        ekle.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sepeteEkleBildir();
            }
        });
        JButton hepsi = Tema.dugme("Hepsini seç / Hiçbirini seçme", Tema.CIZGI, Tema.YAZI);
        hepsi.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                malzemeModeli.hepsiniDegistir();
            }
        });
        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        alt.setOpaque(false);
        alt.add(hepsi);
        alt.add(ekle);

        add(ust, BorderLayout.NORTH);
        add(orta, BorderLayout.CENTER);
        add(alt, BorderLayout.SOUTH);
    }

    public void goster(Yemek yemek) {
        secili = yemek;
        puanSatiri.hedefAyarla(yemek); // Yemek, Puanlanabilir arayuzunu uygular
        malzemeModeli.yemekAyarla(yemek);
        malzemeTablosu.clearSelection();
        kaynakGuncelle();
        if (yemek == null) {
            tabakResmi.setIcon(null);
            yemekAdi.setText("Tarif bulunamadı");
            yemekBilgi.setText(" ");
            yemekToplam.setText(" ");
            return;
        }
        tabakResmi.setIcon(Tema.tabak(slugHaritasi.get(yemek.getAd()), 150));
        yemekAdi.setText(yemek.getAd());
        yemekAdi.setToolTipText(yemek.getAd());
        // Iki satir: dar pencerede kesilmesin
        yemekBilgi.setText("<html>" + kacis(yemek.tur()) + " · " + kacis(yemek.getKategori()) + "<br>"
                + yemek.getMalzemeler().size() + " malzeme · " + yemek.getPorsiyon() + " kişilik</html>");
        Integer hatirlanan = kisiHaritasi.get(yemek.getAd());
        porsiyonSpinner.setValue(hatirlanan != null ? hatirlanan : Integer.valueOf(yemek.getPorsiyon()));
        porsiyonDegisti(); // deger ayniysa olay gelmez, ama yemekAyarla carpani sifirladi
    }

    public int kisiSayisi() {
        return ((Integer) porsiyonSpinner.getValue()).intValue();
    }

    // Kisi sayisini koda gore degistirir (spinner'daki gibi: hatirlanir, miktarlar olceklenir).
    public void kisiAyarla(int kisi) {
        porsiyonSpinner.setValue(Integer.valueOf(kisi));
    }

    // Secili malzeme satirinin fiyat kaynagini yazar (en cok 3 market). Yalniz gosterim, hesap yok.
    private void kaynakGuncelle() {
        int satir = malzemeTablosu.getSelectedRow();
        if (secili == null || satir < 0 || satir >= secili.getMalzemeler().size()) {
            kaynakEtiketi.setText(KAYNAK_ONEK + "bir malzeme seçin");
            return;
        }
        ArrayList<MarketUrunu> bulunan = fiyatKaynagi == null ? new ArrayList<MarketUrunu>()
                : fiyatKaynagi.bul(secili.getMalzemeler().get(satir).getAd());
        if (bulunan.isEmpty()) {
            kaynakEtiketi.setText("Market verisi yok");
            return;
        }
        StringBuilder sb = new StringBuilder(KAYNAK_ONEK);
        for (int i = 0; i < bulunan.size() && i < 3; i++) {
            MarketUrunu u = bulunan.get(i);
            if (i > 0) {
                sb.append("  |  ");
            }
            sb.append(u.getMarket()).append(" · ").append(u.getUrunAdi()).append(" · ")
                    .append(Tema.para(u.getFiyat())).append(" (").append(u.getTarih().format(TARIH)).append(")");
        }
        kaynakEtiketi.setText(sb.toString());
    }

    // "<html>" etiketine konacak metinde < > & bozulmasin.
    private static String kacis(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void porsiyonDegisti() {
        if (secili != null) {
            int kisi = kisiSayisi();
            kisiHaritasi.put(secili.getAd(), Integer.valueOf(kisi));
            malzemeModeli.carpanAyarla((double) kisi / secili.getPorsiyon());
            yemekToplamYaz();
        }
    }

    private void yemekToplamYaz() {
        yemekToplam.setText("Tarif toplamı: " + Tema.para(malzemeModeli.toplamFiyat()));
    }

    // Sessiz: isaretli satirlari sepete koyar, kac satir koydugunu doner (Ekran bunu pencere acmadan cagirir).
    public int sepeteEkle() {
        if (secili == null) {
            return 0;
        }
        ArrayList<Malzeme> secilenler = malzemeModeli.isaretliler();
        if (!secilenler.isEmpty()) {
            sepet.ekle(secilenler, malzemeModeli.getCarpan());
        }
        return secilenler.size();
    }

    // "Sepete ekle" dugmesi: ekler ve kisa bildirim gosterir.
    private void sepeteEkleBildir() {
        if (secili != null) {
            int n = sepeteEkle();
            Bildirim.mesaj(this, "Sepete ekle", n == 0 ? "Hiçbir malzeme seçilmedi" : n + " kalem sepete eklendi");
        }
    }

    public void dolapAyarla(Dolap dolap) {
        malzemeModeli.dolapAyarla(dolap);
    }
}
