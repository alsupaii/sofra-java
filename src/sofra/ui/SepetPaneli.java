package sofra.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.util.ArrayList;
import java.util.function.Function;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import sofra.hata.GecersizGirdiException;
import sofra.model.Malzeme;
import sofra.servis.AlisverisListesi;
import sofra.servis.Siparis;
import sofra.servis.SiparisDeposu;

// Sag sutundaki sepet: baslik, tablo, buyuk toplam, "Siparis ver" ve "Siparislerim".
public final class SepetPaneli extends JPanel {

    private static final long serialVersionUID = 1L;
    public static final String BOS_YAZISI = "Sepet boş. Tarif seçip \"Sepete ekle\" de.";

    private transient AlisverisListesi sepet = new AlisverisListesi();
    private ArrayList<Malzeme> girdiler = new ArrayList<Malzeme>(); // sepete eklenenler (silinebilsin diye ayri tutulur)
    private ArrayList<String> sepetAnahtarlari = new ArrayList<String>(); // tablo satirina karsilik gelen anahtar
    private final transient SiparisDeposu siparisler;
    private transient Function<ArrayList<Malzeme>, String> dolabaEkle; // siparis kaydedilince cagrilir; mesaj doner
    private transient Siparis bekleyen; // onay kutusunda gosterilen, kabul edilirse kaydedilecek siparis

    private DefaultTableModel sepetModeli = new DefaultTableModel(new Object[] {"Malzeme", "Miktar", "Tutar"}, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int satir, int sutun) {
            return false; // sepet tablosu sadece gosterir
        }
    };
    private JTable sepetTablosu = new JTable(sepetModeli);
    private JLabel baslik = new JLabel("Sepet (0)");
    private JLabel sepetToplam = new JLabel("0,00 TL");
    private JTextArea bosYazi = bosYazisi(BOS_YAZISI);

    public SepetPaneli(String siparisDosyasi) {
        super(new BorderLayout(0, 10));
        siparisler = new SiparisDeposu(siparisDosyasi);
        Tema.kart(this);
        setPreferredSize(new Dimension(350, 100));

        baslik.setFont(Tema.BASLIK);
        baslik.setForeground(Tema.YESIL);

        Tema.tablo(sepetTablosu);
        Tema.hizala(sepetTablosu, 1, SwingConstants.RIGHT);
        Tema.hizala(sepetTablosu, 2, SwingConstants.RIGHT);
        // Malzeme esnek (kesilirse tooltip tam metni gosterir); Miktar yenile()'de icerige gore olculur.
        sepetTablosu.getColumnModel().getColumn(2).setMinWidth(88);
        sepetTablosu.getColumnModel().getColumn(2).setMaxWidth(88);
        JScrollPane kaydirma = Tema.kaydirma(sepetTablosu);

        sepetToplam.setFont(Tema.FIYAT.deriveFont(32f));
        sepetToplam.setForeground(Tema.YESIL);
        sepetToplam.setHorizontalAlignment(JLabel.RIGHT);

        JPanel kucukler = new JPanel(new GridLayout(1, 2, 8, 0));
        kucukler.setOpaque(false);
        kucukler.add(dugme("Seçileni çıkar", Tema.TURUNCU, Tema.YAZI, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                secileniCikar();
            }
        }));
        kucukler.add(dugme("Temizle", Tema.CIZGI, Tema.YAZI, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                temizleSor();
            }
        }));
        JButton ver = dugme("Sipariş ver", Tema.YESIL, Color.WHITE, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                siparisVer();
            }
        });
        ver.setFont(Tema.FIYAT);
        JButton gecmis = dugme("Siparişlerim", Tema.KREM, Tema.YESIL, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                gecmisiGoster();
            }
        });

        JPanel alt = new JPanel(new GridLayout(4, 1, 0, 8));
        alt.setOpaque(false);
        alt.add(sepetToplam);
        alt.add(kucukler);
        alt.add(ver);
        alt.add(gecmis);

        add(baslik, BorderLayout.NORTH);
        JPanel orta = new JPanel(new BorderLayout(0, 6));
        orta.setOpaque(false);
        orta.add(bosYazi, BorderLayout.NORTH);
        orta.add(kaydirma, BorderLayout.CENTER);
        add(orta, BorderLayout.CENTER);
        add(alt, BorderLayout.SOUTH);
    }

    // Bos durum yazisi (sepet ve dolap paneli ortak kullanir): etiket gibi, ama dar yerde satir kirar.
    static JTextArea bosYazisi(String metin) {
        JTextArea y = new JTextArea(metin, 2, 20);
        y.setFont(Tema.GOVDE);
        y.setForeground(Tema.SOLUK);
        y.setEditable(false);
        y.setFocusable(false);
        y.setOpaque(false);
        y.setLineWrap(true);
        y.setWrapStyleWord(true);
        return y;
    }

    private JButton dugme(String yazi, Color arka, Color on, ActionListener l) {
        JButton b = Tema.dugme(yazi, arka, on);
        b.addActionListener(l);
        return b;
    }

    // ---------- sepet islemleri ----------

    public void ekle(ArrayList<Malzeme> secilenler, double carpan) {
        try {
            for (int i = 0; i < secilenler.size(); i++) {
                Malzeme m = secilenler.get(i);
                sepet.malzemeEkle(m, carpan); // birlestirme mantigi AlisverisListesi'nde
                girdiler.add(new Malzeme(m.getAd(), m.getMiktar() * carpan, m.getBirim(), m.getBirimFiyat()));
            }
        } catch (GecersizGirdiException e) {
            System.out.println("Hata: " + e.getMessage());
        }
        yenile();
    }

    public int kalemSayisi() {
        return sepetModeli.getRowCount();
    }

    // Bos yazi yalniz sepet bosken gorunur; test pencere acmadan bakar.
    public String bosYazisiMetni() {
        return bosYazi.isVisible() ? bosYazi.getText() : "";
    }

    public String temizleSorusu() {
        return "Sepette " + kalemSayisi() + " kalem var. Temizlensin mi?";
    }

    // Sessiz temizleme: kac kalem silindigini doner (onay penceresi temizleSor()'da).
    public int temizle() {
        int n = kalemSayisi();
        sepetiKur(new ArrayList<Malzeme>());
        return n;
    }

    // "Temizle" dugmesi: bos sepette sessiz, doluysa Evet/Hayir sorar.
    private void temizleSor() {
        if (kalemSayisi() == 0) {
            return;
        }
        Object[] secenekler = {"Evet", "Hayır"};
        int cevap = JOptionPane.showOptionDialog(this, temizleSorusu(), "Sepeti temizle", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, secenekler, secenekler[1]);
        if (cevap == 0) {
            temizle();
        }
    }

    private void secileniCikar() {
        int[] satirlar = sepetTablosu.getSelectedRows();
        ArrayList<String> silinecek = new ArrayList<String>();
        for (int i = 0; i < satirlar.length; i++) {
            silinecek.add(sepetAnahtarlari.get(satirlar[i]));
        }
        // AlisverisListesi'nde silme yok: kalanlardan yeni liste kurulur.
        ArrayList<Malzeme> kalan = new ArrayList<Malzeme>();
        for (int i = 0; i < girdiler.size(); i++) {
            if (!silinecek.contains(AlisverisListesi.anahtar(girdiler.get(i)))) {
                kalan.add(girdiler.get(i));
            }
        }
        sepetiKur(kalan);
    }

    private void sepetiKur(ArrayList<Malzeme> yeniGirdiler) {
        sepet = new AlisverisListesi();
        girdiler = new ArrayList<Malzeme>();
        try {
            for (int i = 0; i < yeniGirdiler.size(); i++) {
                sepet.malzemeEkle(yeniGirdiler.get(i), 1);
                girdiler.add(yeniGirdiler.get(i));
            }
        } catch (GecersizGirdiException e) {
            System.out.println("Hata: " + e.getMessage());
        }
        yenile();
    }


    private void yenile() {
        sepetModeli.setRowCount(0);
        sepetAnahtarlari.clear();
        for (int i = 0; i < girdiler.size(); i++) {
            String key = AlisverisListesi.anahtar(girdiler.get(i));
            if (!sepetAnahtarlari.contains(key)) {
                sepetAnahtarlari.add(key);
                Malzeme satir = sepet.getSatir(girdiler.get(i).getAd(), girdiler.get(i).getBirim());
                sepetModeli.addRow(new Object[] {satir.getAd(), Tema.sayi(satir.getMiktar()) + " " + satir.getBirim(),
                    satir.getBirimFiyat() == 0 ? "-" : Tema.para(satir.toplamFiyat())});
            }
        }
        int miktarGenislik = 70; // miktar metni hic kesilmesin diye en genis satira gore
        for (int i = 0; i < sepetModeli.getRowCount(); i++) {
            miktarGenislik = Math.max(miktarGenislik,
                    sepetTablosu.getFontMetrics(Tema.GOVDE).stringWidth(sepetModeli.getValueAt(i, 1).toString()) + 20);
        }
        sepetTablosu.getColumnModel().getColumn(1).setMinWidth(miktarGenislik);
        sepetTablosu.getColumnModel().getColumn(1).setMaxWidth(miktarGenislik);
        bosYazi.setVisible(sepetModeli.getRowCount() == 0);
        baslik.setText("Sepet (" + sepetModeli.getRowCount() + ")");
        sepetToplam.setText(Tema.para(sepet.toplamMaliyet()));
    }

    // ---------- siparis ----------

    public void dolabaBagla(Function<ArrayList<Malzeme>, String> dolabaEkle) {
        this.dolabaEkle = dolabaEkle;
    }

    // Sepetteki birlesmis satirlar (olceklenmis miktar).
    private ArrayList<Malzeme> sepetSatirlari() {
        ArrayList<Malzeme> sonuc = new ArrayList<Malzeme>();
        for (int i = 0; i < girdiler.size(); i++) {
            Malzeme satir = sepet.getSatir(girdiler.get(i).getAd(), girdiler.get(i).getBirim());
            if (satir != null && !sonuc.contains(satir)) {
                sonuc.add(satir);
            }
        }
        return sonuc;
    }

    // Onay penceresi (gosterilmeden): sepetten Siparis kurar, "bekleyen"e koyar. Ekran kaniti da bunu kullanir.
    public JDialog onayPenceresi(boolean[] sonuc) throws GecersizGirdiException {
        ArrayList<String> satirlar = new ArrayList<String>();
        for (int i = 0; i < sepetModeli.getRowCount(); i++) {
            String tutar = sepetModeli.getValueAt(i, 2).toString();
            satirlar.add(sepetModeli.getValueAt(i, 0) + " " + sepetModeli.getValueAt(i, 1)
                    + ("-".equals(tutar) ? "" : " - " + tutar));
        }
        bekleyen = Siparis.yeni(satirlar, sepet.toplamMaliyet());
        return Bildirim.siparisOnayi(this, sepetModeli, Tema.para(bekleyen.getToplam()), sonuc);
    }

    private void siparisVer() {
        try {
            boolean[] sonuc = new boolean[1];
            JDialog d = onayPenceresi(sonuc);
            d.setLocationRelativeTo(this);
            d.setVisible(true);
            if (!sonuc[0]) {
                return;
            }
            siparisler.ekle(bekleyen);
            String dolapMesaji = "";
            if (dolabaEkle != null) {
                try {
                    dolapMesaji = "\n" + dolabaEkle.apply(sepetSatirlari());
                } catch (RuntimeException e) { // siparis zaten yazildi: sepet yine temizlenir
                    dolapMesaji = "\nSipariş kaydedildi, ama dolaba eklenemedi: " + e.getMessage();
                }
            }
            sepetiKur(new ArrayList<Malzeme>());
            Bildirim.mesaj(this, "Sipariş ver", "Sipariş listesi kaydedildi." + dolapMesaji);
        } catch (GecersizGirdiException e) {
            Bildirim.mesaj(this, "Sipariş ver", e.getMessage());
        } catch (IOException e) {
            Bildirim.mesaj(this, "Sipariş ver", e.getMessage());
        }
    }

    // Gecmis penceresi (gosterilmeden): yeni siparis en ustte; siparis satiri + girintili malzeme satirlari.
    public JDialog gecmisPenceresi() {
        DefaultTableModel model = new DefaultTableModel(new Object[] {"Sipariş", "Toplam"}, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int satir, int sutun) {
                return false;
            }
        };
        try {
            ArrayList<Siparis> hepsi = siparisler.oku();
            for (int i = hepsi.size() - 1; i >= 0; i--) { // yeni en ustte
                Siparis s = hepsi.get(i);
                model.addRow(new Object[] {"#" + s.getId() + "   " + s.getTarih().toString().replace('T', ' '),
                    Tema.para(s.getToplam())});
                for (int k = 0; k < s.getSatirlar().size(); k++) {
                    model.addRow(new Object[] {"      " + s.getSatirlar().get(k), ""});
                }
            }
        } catch (IOException e) {
            model.addRow(new Object[] {"Okunamadı: " + e.getMessage(), ""});
        }
        if (model.getRowCount() == 0) {
            model.addRow(new Object[] {"Henüz sipariş yok.", ""});
        }
        JDialog d = Bildirim.tabloPenceresi(this, "Siparişlerim", model);
        d.setLocationRelativeTo(this);
        return d;
    }

    private void gecmisiGoster() {
        gecmisPenceresi().setVisible(true);
    }
}
