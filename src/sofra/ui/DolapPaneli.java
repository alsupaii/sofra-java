package sofra.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.TreeMap;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import sofra.hata.GecersizGirdiException;
import sofra.model.DolapUrunu;
import sofra.model.Malzeme;
import sofra.model.Yemek;
import sofra.servis.Dolap;
import sofra.servis.DosyaIslemleri;
import sofra.servis.TarifDeposu;

// Kalitim: JPanel'den turer. "Dolabim" sekmesi. Tarih hesabi DolapUrunu.kalanGun(), durum yazisi Dolap.durumBul() ile yapilir.
public final class DolapPaneli extends JPanel {

    private static final long serialVersionUID = 1L;
    public static final String BOS_YAZISI = "Dolap boş. Ürün ekle.";
    public static final Color KIRMIZI = new Color(0xC62828);
    public static final Color TURUNCU_RENK = new Color(0xE67E00);
    public static final Color YESIL_RENK = new Color(0x2E7D32);
    private static final int VARSAYILAN_GUN = 7;
    private static final int EN_COK_ONERI = 6;
    // Sutunlar: 0 urun, 1 eksi, 2 miktar, 3 arti, 4 birim, 5 SKT, 6 kalan gun, 7 durum
    private static final int EKSI = 1;
    private static final int ARTI = 3;
    private static final int MIKTAR = 2;
    private static final int DURUM = 7;

    private transient Dolap dolap = new Dolap();
    private transient DosyaIslemleri dosya = new DosyaIslemleri();
    private TreeMap<String, String> urunBirimleri = new TreeMap<String, String>(); // tarif malzemesi adi -> birim
    private String yol;
    private int bozukSatir = 0; // dolap dosyasinda yuklemede atlanan satir sayisi
    private LocalDate secilenTarih = LocalDate.now().plusDays(VARSAYILAN_GUN);

    private DefaultTableModel model = new DefaultTableModel(
            new Object[] {"Ürün", "", "Miktar", "", "Birim", "Son kullanma", "Kalan gün", "Durum"}, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int satir, int sutun) {
            return false;
        }
    };
    private JTable tablo = new JTable(model);
    private JTextField adAlani = Tema.alan(18);
    private JTextField miktarAlani = Tema.alan(3);
    private JTextField birimAlani = Tema.alan(6);
    private JLabel tarihEtiketi = new JLabel();
    private JLabel mesaj = new JLabel(" ");
    private JTextArea bosYazi = SepetPaneli.bosYazisi(BOS_YAZISI);
    private DefaultListModel<String> oneriModeli = new DefaultListModel<String>();
    private JList<String> oneriListesi = new JList<String>(oneriModeli);
    private JPopupMenu oneriMenusu = new JPopupMenu();
    private boolean doldururken = false;

    public DolapPaneli(String yol) {
        this(yol, Pencere.tarifleriYukle());
    }

    public DolapPaneli(String yol, TarifDeposu depo) {
        super(new BorderLayout(0, Tema.BOSLUK_O));
        this.yol = yol;
        setBackground(Tema.KREM);
        setBorder(BorderFactory.createEmptyBorder(Tema.BOSLUK_B, Tema.BOSLUK_B, Tema.BOSLUK_B, Tema.BOSLUK_B));
        dosyadanYukle();
        tarifAdlariniYukle(depo);

        Tema.tablo(tablo);
        // Polimorfizm: durum ve +/- sutunlari icin ozel hucre cizicileri (DefaultTableCellRenderer'i genisletir)
        tablo.getColumnModel().getColumn(DURUM).setCellRenderer(new DurumCizici());
        tablo.getColumnModel().getColumn(EKSI).setCellRenderer(new AdimCizici());
        tablo.getColumnModel().getColumn(ARTI).setCellRenderer(new AdimCizici());
        sutunGenisligi(EKSI, 40);
        sutunGenisligi(ARTI, 40);
        // Miktar dar ve ortada: - ve + sayinin hemen yaninda, sutun basligina yakin
        Tema.hizala(tablo, MIKTAR, SwingConstants.CENTER);
        sutunGenisligi(MIKTAR, 60);
        tablo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int satir = tablo.rowAtPoint(e.getPoint());
                int sutun = tablo.columnAtPoint(e.getPoint());
                if (satir >= 0 && (sutun == EKSI || sutun == ARTI)) {
                    miktarDegis(satir, sutun == ARTI ? 1 : -1);
                }
            }
        });
        JScrollPane kaydirma = Tema.kaydirma(tablo);

        oneriKur();
        tarihiGoster();
        miktarAlani.setText("1");
        add(altPanel(), BorderLayout.SOUTH);
        JPanel orta = new JPanel(new BorderLayout(0, 6));
        orta.setOpaque(false);
        orta.add(kaydirma, BorderLayout.CENTER);
        orta.add(bosYazi, BorderLayout.SOUTH);
        add(orta, BorderLayout.CENTER);
        tabloyuDoldur();
    }

    private void sutunGenisligi(int sutun, int genislik) {
        tablo.getColumnModel().getColumn(sutun).setMaxWidth(genislik);
        tablo.getColumnModel().getColumn(sutun).setPreferredWidth(genislik);
    }

    private JPanel altPanel() {
        JPanel urunSatiri = satir();
        urunSatiri.add(Tema.etiket("Ürün"));
        urunSatiri.add(adAlani);
        urunSatiri.add(Tema.etiket("Miktar"));
        urunSatiri.add(adim("−", 3));
        urunSatiri.add(miktarAlani);
        urunSatiri.add(adim("+", 4));
        urunSatiri.add(Tema.etiket("Birim"));
        urunSatiri.add(birimAlani);

        tarihEtiketi.setFont(Tema.KALIN);
        tarihEtiketi.setForeground(Tema.YAZI);
        JPanel tarihSatiri = satir();
        tarihSatiri.add(Tema.etiket("Son kullanma"));
        tarihSatiri.add(adim("−", 5));
        tarihSatiri.add(tarihEtiketi);
        tarihSatiri.add(adim("+", 6));
        tarihSatiri.add(dugme("Ürün ekle", Tema.YESIL, Color.WHITE, 0));

        JPanel dugmeSatiri = satir();
        dugmeSatiri.add(dugme("Seçileni sil", Tema.TURUNCU, Tema.YAZI, 1));
        dugmeSatiri.add(dugme("Dosyaya kaydet", Tema.YESIL, Color.WHITE, 2));
        mesaj.setFont(Tema.KALIN);
        dugmeSatiri.add(mesaj);

        JPanel alt = new JPanel(new GridLayout(0, 1, 0, Tema.BOSLUK_O));
        alt.setOpaque(false);
        alt.add(urunSatiri);
        alt.add(tarihSatiri);
        alt.add(dugmeSatiri);
        return alt;
    }

    private JPanel satir() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, Tema.BOSLUK_O, 0));
        p.setOpaque(false);
        return p;
    }

    private JButton dugme(String yazi, Color arka, Color on, final int tur) {
        JButton b = Tema.dugme(yazi, arka, on);
        b.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                islemYap(tur);
            }
        });
        return b;
    }

    // Kucuk - / + dugmesi (miktar ve gun adimlayicilari)
    private JButton adim(String yazi, int tur) {
        JButton b = dugme(yazi, Tema.CIZGI, Tema.YAZI, tur);
        b.setBorder(BorderFactory.createEmptyBorder(Tema.BOSLUK_K, Tema.BOSLUK_O + Tema.BOSLUK_K, Tema.BOSLUK_K,
                Tema.BOSLUK_O + Tema.BOSLUK_K));
        return b;
    }

    // Dugmeler: 0 ekle, 1 sil, 2 kaydet, 3/4 miktar -/+, 5/6 gun -/+. Hata mesaji kirmizi, basari yesil.
    private void islemYap(int tur) {
        try {
            if (tur == 0) {
                ekleVeTemizle();
            } else if (tur == 1) {
                int satir = tablo.getSelectedRow();
                if (satir < 0) {
                    throw new GecersizGirdiException("Önce tablodan bir ürün seçin.");
                }
                urunSil(satir);
                bildir("Ürün silindi (kaydetmeyi unutma).", false);
            } else if (tur == 2) {
                kaydet();
                bildir("dolap.txt kaydedildi.", false);
            } else if (tur == 3 || tur == 4) {
                formMiktariDegis(tur == 4 ? 1 : -1);
            } else {
                secilenTarih = secilenTarih.plusDays(tur == 6 ? 1 : -1);
                tarihiGoster();
            }
        } catch (GecersizGirdiException e) {
            bildir(e.getMessage(), true);
        } catch (IOException e) {
            bildir("Dosya hatası: " + e.getMessage(), true);
        }
    }

    private void bildir(String yazi, boolean hataMi) {
        mesaj.setForeground(hataMi ? KIRMIZI : YESIL_RENK);
        mesaj.setText(yazi);
    }

    private void tarihiGoster() {
        tarihEtiketi.setText(secilenTarih.format(DosyaIslemleri.TARIH));
    }

    private void ekleVeTemizle() throws GecersizGirdiException {
        urunEkle(adAlani.getText(), miktarAlani.getText(), birimAlani.getText(),
                secilenTarih.format(DosyaIslemleri.TARIH));
        formuSifirla();
        bildir("Ürün eklendi (kaydetmeyi unutma).", false);
        adAlani.requestFocusInWindow();
    }

    private void formuSifirla() {
        doldururken = true;
        adAlani.setText("");
        doldururken = false;
        oneriMenusu.setVisible(false);
        miktarAlani.setText("1");
        birimAlani.setText("");
        secilenTarih = LocalDate.now().plusDays(VARSAYILAN_GUN);
        tarihiGoster();
    }

    // Formdaki miktari adim kadar degistirir, en az 1.
    private void formMiktariDegis(int adim) {
        double simdiki = 1;
        try {
            simdiki = Double.parseDouble(miktarAlani.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            simdiki = 0; // gecersiz yazi: adimdan sonra 1 olur
        }
        miktarAlani.setText(Tema.sayi(Math.max(1, simdiki + adim)));
    }

    // ---------- otomatik tamamlama ----------

    // Tarif malzemelerinden "ad -> ilk gorulen birim" tablosu (verilen TarifDeposu uzerinden).
    private void tarifAdlariniYukle(TarifDeposu depo) {
        ArrayList<Yemek> yemekler = depo.getYemekler();
        for (int i = 0; i < yemekler.size(); i++) {
            ArrayList<Malzeme> m = yemekler.get(i).getMalzemeler();
            for (int j = 0; j < m.size(); j++) {
                if (!urunBirimleri.containsKey(m.get(j).getAd())) {
                    urunBirimleri.put(m.get(j).getAd(), m.get(j).getBirim());
                }
            }
        }
    }

    // Yazilan metinle baslayanlar once, icinde gecenler sonra; en cok 6 ad.
    public ArrayList<String> oneriler(String yazilan) {
        ArrayList<String> basta = new ArrayList<String>();
        ArrayList<String> icinde = new ArrayList<String>();
        String aranan = Tema.kucukHarf(yazilan.trim());
        if (aranan.isEmpty()) {
            return basta;
        }
        for (String ad : urunBirimleri.keySet()) {
            String kucuk = Tema.kucukHarf(ad);
            if (kucuk.startsWith(aranan)) {
                basta.add(ad);
            } else if (kucuk.contains(aranan)) {
                icinde.add(ad);
            }
        }
        basta.addAll(icinde);
        return new ArrayList<String>(basta.subList(0, Math.min(EN_COK_ONERI, basta.size())));
    }

    // Urun secilince birim ve tarih varsayilani dolar (bugun + 7 gun); miktar bossa 1 olur.
    public void urunSec(String ad) {
        doldururken = true;
        adAlani.setText(ad);
        doldururken = false;
        String birim = urunBirimleri.get(ad);
        if (birim != null) {
            birimAlani.setText(birim);
        }
        if (miktarAlani.getText().trim().isEmpty()) {
            miktarAlani.setText("1");
        }
        secilenTarih = LocalDate.now().plusDays(VARSAYILAN_GUN);
        tarihiGoster();
        oneriMenusu.setVisible(false);
    }

    // Enter: oneri listesinde secili ya da (birim bossa) ilk oneriyi al, sonra ekle.
    public void girisOnayla() {
        try {
            String secili = oneriListesi.getSelectedValue();
            if (oneriMenusu.isVisible() && secili != null) {
                urunSec(secili);
            } else if (birimAlani.getText().trim().isEmpty()) {
                ArrayList<String> bulunan = oneriler(adAlani.getText());
                if (!bulunan.isEmpty()) {
                    urunSec(bulunan.get(0));
                }
            }
            ekleVeTemizle();
        } catch (GecersizGirdiException e) {
            bildir(e.getMessage(), true);
        }
    }

    public JTextField getAdAlani() {
        return adAlani;
    }

    private void oneriKur() {
        oneriListesi.setFont(Tema.GOVDE);
        oneriListesi.setFocusable(false);
        oneriListesi.setSelectionBackground(Tema.VURGU);
        oneriListesi.setSelectionForeground(Tema.YAZI);
        oneriMenusu.setFocusable(false);
        oneriMenusu.setBorder(BorderFactory.createLineBorder(Tema.CIZGI, 1));
        oneriMenusu.add(oneriListesi);
        oneriListesi.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int i = oneriListesi.locationToIndex(e.getPoint());
                if (i >= 0) {
                    urunSec(oneriModeli.get(i));
                    adAlani.requestFocusInWindow();
                }
            }
        });
        adAlani.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                oneriGuncelle();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                oneriGuncelle();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                oneriGuncelle();
            }
        });
        adAlani.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                girisOnayla();
            }
        });
        adAlani.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int n = oneriModeli.size();
                if (e.getKeyCode() == KeyEvent.VK_DOWN && n > 0) {
                    oneriListesi.setSelectedIndex(Math.min(n - 1, oneriListesi.getSelectedIndex() + 1));
                } else if (e.getKeyCode() == KeyEvent.VK_UP && n > 0) {
                    oneriListesi.setSelectedIndex(Math.max(0, oneriListesi.getSelectedIndex() - 1));
                } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    oneriMenusu.setVisible(false);
                }
            }
        });
    }

    private void oneriGuncelle() {
        if (doldururken) {
            return;
        }
        oneriModeli.clear();
        ArrayList<String> bulunan = oneriler(adAlani.getText());
        for (int i = 0; i < bulunan.size(); i++) {
            oneriModeli.addElement(bulunan.get(i));
        }
        if (bulunan.isEmpty() || !adAlani.isShowing()) {
            oneriMenusu.setVisible(false);
            return;
        }
        oneriListesi.clearSelection();
        oneriMenusu.setPopupSize(Math.max(adAlani.getWidth(), 160), bulunan.size() * Tema.SATIR / 2 + Tema.BOSLUK_O);
        oneriMenusu.show(adAlani, 0, adAlani.getHeight());
    }

    // ---------- mantik (pencere olmadan da cagrilabilir) ----------

    public Dolap getDolap() {
        return dolap;
    }

    private void dosyadanYukle() {
        try {
            ArrayList<DolapUrunu> urunler = dosya.dolapYukle(yol);
            for (int i = 0; i < urunler.size(); i++) {
                dolap.ekle(urunler.get(i));
            }
            bozukSatir = dosya.getHataliSatirSayisi();
            if (bozukSatir > 0) {
                bildir(bozukMesaji(), true);
            }
        } catch (IOException e) {
            System.out.println("Dolap okunamadi: " + e.getMessage());
        }
    }

    public void urunEkle(String ad, String miktar, String birim, String tarih) throws GecersizGirdiException {
        double sayi;
        LocalDate gun;
        try {
            sayi = Double.parseDouble(miktar.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new GecersizGirdiException("Miktar sayı olmalı.");
        }
        try {
            gun = LocalDate.parse(tarih.trim(), DosyaIslemleri.TARIH);
        } catch (DateTimeParseException e) {
            throw new GecersizGirdiException("Tarih gg.AA.yyyy biçiminde olmalı (örnek 05.12.2026).");
        }
        dolap.ekle(new DolapUrunu(ad, sayi, birim, gun)); // ad/miktar/birim kontrolu DolapUrunu'nda
        tabloyuDoldur();
    }

    public void urunSil(int satir) {
        dolap.getUrunler().remove(satir);
        tabloyuDoldur();
    }

    // Satir miktarini 1 artirir/azaltir; 0'a inerse satir silinir. DolapUrunu'nda setter yok: yenisiyle degistirilir.
    public void miktarDegis(int satir, int adim) {
        DolapUrunu u = dolap.getUrunler().get(satir);
        double yeni = u.getMiktar() + adim;
        try {
            if (yeni <= 0) {
                dolap.getUrunler().remove(satir);
            } else {
                dolap.getUrunler().set(satir,
                        new DolapUrunu(u.getAd(), yeni, u.getBirim(), u.getSonKullanmaTarihi()));
            }
        } catch (GecersizGirdiException e) {
            bildir(e.getMessage(), true);
        }
        tabloyuDoldur();
        if (satir < model.getRowCount()) {
            tablo.setRowSelectionInterval(satir, satir);
        }
    }

    private String bozukMesaji() {
        return "dolap dosyasında " + bozukSatir + " bozuk satır var, kaydedilirse kaybolur. Önce dosyayı düzeltin.";
    }

    public void kaydet() throws IOException {
        if (bozukSatir > 0) { // yukleme bozuk satirlari atlamisti; uzerine yazmak onlari kalici siler
            throw new IOException(bozukMesaji());
        }
        dosya.dolapKaydet(yol, dolap.getUrunler());
    }

    // Siparis onaylaninca cagrilir: dolaba ekler, tabloyu yeniler, kaydeder. Doner: kullaniciya gosterilecek mesaj.
    public String siparistenEkle(ArrayList<Malzeme> satirlar) {
        try {
            if (bozukSatir > 0) { // kaydedilemeyecekse bellek de degismesin
                throw new IOException(bozukMesaji());
            }
            ArrayList<DolapUrunu> eski = new ArrayList<DolapUrunu>(dolap.getUrunler());
            try {
                int n = dolap.siparistenEkle(satirlar, LocalDate.now());
                tabloyuDoldur();
                kaydet();
                return n + " ürün dolaba eklendi.";
            } catch (IOException e) { // dosyaya yazilamadi: bellek ve tablo eski haline donsun
                dolap.getUrunler().clear();
                dolap.getUrunler().addAll(eski);
                tabloyuDoldur();
                throw e;
            }
        } catch (IOException | GecersizGirdiException e) {
            return "Sipariş kaydedildi, ama dolaba eklenemedi: " + e.getMessage();
        }
    }

    // Kalan gune gore renk: Dolap.durumBul() sonucuna bakilir, tarih hesabi tekrar yazilmaz.
    public static Color durumRengi(int kalanGun) {
        String durum = Dolap.durumBul(kalanGun);
        if (durum.equals("SON KULLANMA GECTI")) {
            return KIRMIZI;
        } else if (durum.equals("TAZE")) {
            return YESIL_RENK;
        }
        return TURUNCU_RENK; // BUGUN BITIYOR ve YAKINDA (0-3 gun)
    }

    public static String durumYazisi(int kalanGun) {
        String durum = Dolap.durumBul(kalanGun);
        if (durum.equals("SON KULLANMA GECTI")) {
            return "Süresi geçti";
        } else if (durum.equals("BUGUN BITIYOR")) {
            return "Bugün bitiyor";
        } else if (durum.equals("YAKINDA")) {
            return "Yakında";
        }
        return "Taze";
    }

    // Bos yazi yalniz dolap bosken gorunur; test pencere acmadan bakar.
    public String bosYazisiMetni() {
        return bosYazi.isVisible() ? bosYazi.getText() : "";
    }

    private void tabloyuDoldur() {
        model.setRowCount(0);
        ArrayList<DolapUrunu> urunler = dolap.getUrunler();
        for (int i = 0; i < urunler.size(); i++) {
            DolapUrunu u = urunler.get(i);
            model.addRow(new Object[] {u.getAd(), "−", Tema.sayi(u.getMiktar()), "+", u.getBirim(),
                    u.getSonKullanmaTarihi().format(DosyaIslemleri.TARIH), Integer.valueOf(u.kalanGun()),
                    durumYazisi(u.kalanGun())});
        }
        bosYazi.setVisible(urunler.isEmpty());
    }

    // - / + sutunlari: ortada, kalin, yesil yazi.
    private static class AdimCizici extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object deger, boolean secili, boolean odakta,
                int satir, int sutun) {
            super.getTableCellRendererComponent(t, deger, secili, odakta, satir, sutun);
            setFont(Tema.FIYAT);
            setForeground(Tema.YESIL);
            setHorizontalAlignment(CENTER);
            return this;
        }
    }

    // Durum hucresi: arka plan rengi kalan gune gore.
    private class DurumCizici extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object deger, boolean secili, boolean odakta,
                int satir, int sutun) {
            super.getTableCellRendererComponent(t, deger, secili, odakta, satir, sutun);
            int kalan = dolap.getUrunler().get(satir).kalanGun();
            setBackground(durumRengi(kalan));
            setForeground(Color.WHITE);
            setFont(Tema.KALIN);
            setHorizontalAlignment(CENTER);
            return this;
        }
    }
}
