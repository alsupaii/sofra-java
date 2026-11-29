package sofra.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

// Renkler, yazi tipleri ve yuvarlak tabak resimleri. Hepsi static: nesne uretilmez.
public final class Tema {

    public static final Color YESIL = new Color(0x1F6B43);
    public static final Color KOYU_YESIL = new Color(0x17533A);
    public static final Color KREM = new Color(0xF3F1EA);
    public static final Color TURUNCU = new Color(0xE9A23B);
    public static final Color VURGU = new Color(0xF6E7C6);
    public static final Color YAZI = new Color(0x1D2A20);
    public static final Color SOLUK = new Color(0x5C665E);
    public static final Color CIZGI = new Color(0xE3E1D8);

    // Tek aile, uc boyut: 14 / 18 / 24
    public static final String AILE = "Segoe UI";
    public static final Font BASLIK = new Font(AILE, Font.BOLD, 24);
    public static final Font GOVDE = new Font(AILE, Font.PLAIN, 14);
    public static final Font KALIN = new Font(AILE, Font.BOLD, 14);
    public static final Font FIYAT = new Font(AILE, Font.BOLD, 18);

    // Bosluk olcegi: 4 / 8 / 16
    public static final int BOSLUK_K = 4;
    public static final int BOSLUK_O = 8;
    public static final int BOSLUK_B = 16;
    public static final int SATIR = 32;

    private static final Locale TR = Locale.forLanguageTag("tr-TR");
    private static final HashMap<String, BufferedImage> RESIMLER = new HashMap<String, BufferedImage>();
    private static final HashMap<String, ImageIcon> SIMGELER = new HashMap<String, ImageIcon>();

    static {
        // Duz sekme gorunumu: JTabbedPane uretilmeden once Tema yuklenmis olmali (Pencere yukler).
        UIManager.put("TabbedPaneUI", DuzSekmeUI.class.getName());
    }

    private Tema() {
    }

    // Cizim dosyasinin yolu: resim\<slug>-cizim.jpg (calisma klasorune gore)
    public static File cizimDosyasi(String slug) {
        return new File("resim", slug + "-cizim.jpg");
    }

    // veri\cizim_slug.txt: "Yemek adi;slug" satirlari -> ad'dan slug'a harita
    public static HashMap<String, String> slugHaritasi() {
        HashMap<String, String> harita = new HashMap<String, String>();
        File dosya = new File("veri", "cizim_slug.txt");
        if (!dosya.exists()) {
            return harita;
        }
        try (BufferedReader okuyucu = new BufferedReader(new FileReader(dosya, StandardCharsets.UTF_8))) {
            String satir = okuyucu.readLine();
            while (satir != null) {
                int ayrac = satir.lastIndexOf(';');
                if (ayrac > 0) {
                    harita.put(satir.substring(0, ayrac).trim(), satir.substring(ayrac + 1).trim());
                }
                satir = okuyucu.readLine();
            }
        } catch (IOException e) {
            System.out.println("cizim_slug.txt okunamadi: " + e.getMessage());
        }
        return harita;
    }

    private static BufferedImage resimYukle(String slug) {
        if (RESIMLER.containsKey(slug)) {
            return RESIMLER.get(slug);
        }
        BufferedImage resim = null;
        try {
            File dosya = cizimDosyasi(slug);
            if (dosya.exists()) {
                resim = ImageIO.read(dosya);
            }
        } catch (IOException e) {
            resim = null;
        }
        RESIMLER.put(slug, resim);
        return resim;
    }

    // Resmi yariya indire indire kucultur: tek seferde cok kucultmek kirik gorunur.
    private static BufferedImage kucult(BufferedImage kaynak, int hedef) {
        BufferedImage simdiki = kaynak;
        while (simdiki.getWidth() / 2 >= hedef) {
            BufferedImage yari = new BufferedImage(simdiki.getWidth() / 2, simdiki.getHeight() / 2,
                    BufferedImage.TYPE_INT_RGB);
            Graphics2D g = yari.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(simdiki, 0, 0, yari.getWidth(), yari.getHeight(), null);
            g.dispose();
            simdiki = yari;
        }
        return simdiki;
    }

    // Cizimi ortadan kare kesip daire seklinde, golgeli simge yapar. Sonuc onbellekte tutulur.
    public static ImageIcon tabak(String slug, int boyut) {
        String anahtar = slug + "#" + boyut;
        if (SIMGELER.containsKey(anahtar)) {
            return SIMGELER.get(anahtar);
        }
        BufferedImage kaynak = slug == null ? null : resimYukle(slug);
        BufferedImage cikis = new BufferedImage(boyut, boyut, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = cikis.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        int d = boyut - 4;
        g.setColor(new Color(0, 0, 0, 30));
        g.fill(new Ellipse2D.Double(2, 4, d, d));
        if (kaynak != null) {
            int kenar = Math.min(kaynak.getWidth(), kaynak.getHeight());
            BufferedImage kare = kaynak.getSubimage((kaynak.getWidth() - kenar) / 2,
                    (kaynak.getHeight() - kenar) / 2, kenar, kenar);
            BufferedImage kucuk = kucult(kare, d);
            g.setClip(new Ellipse2D.Double(0, 0, d, d));
            g.drawImage(kucuk, 0, 0, d, d, null);
        } else {
            g.setColor(CIZGI);
            g.fill(new Ellipse2D.Double(0, 0, d, d));
        }
        g.dispose();
        ImageIcon simge = new ImageIcon(cikis);
        SIMGELER.put(anahtar, simge);
        return simge;
    }

    public static JButton dugme(String yazi, Color arka, Color on) {
        JButton b = new JButton(yazi);
        b.setFont(KALIN);
        b.setBackground(arka);
        b.setForeground(on);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(BOSLUK_O, BOSLUK_B, BOSLUK_O, BOSLUK_B));
        return b;
    }

    // Beyaz, ince cizgili duz kart
    public static JPanel kart(JPanel p) {
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(CIZGI, 1),
                BorderFactory.createEmptyBorder(BOSLUK_B, BOSLUK_B, BOSLUK_B, BOSLUK_B)));
        return p;
    }

    // Duz tablo: izgara yok, 32 px satir, altcizgili duz baslik.
    public static void tablo(JTable t) {
        t.setFont(GOVDE);
        t.setRowHeight(SATIR);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(VURGU);
        t.setSelectionForeground(YAZI);
        t.setFillsViewportHeight(true);
        t.setDefaultRenderer(Object.class, new HucreCizici(false));
        JTableHeader baslik = t.getTableHeader();
        baslik.setReorderingAllowed(false);
        baslik.setPreferredSize(new Dimension(0, SATIR));
        baslik.setDefaultRenderer(new HucreCizici(true));
    }

    // Sutunun yazisini hizalar (SwingConstants.RIGHT / CENTER); Tema govde hucre ciziciyi korur.
    public static void hizala(JTable t, int sutun, int hiza) {
        HucreCizici c = new HucreCizici(false);
        c.setHorizontalAlignment(hiza);
        t.getColumnModel().getColumn(sutun).setCellRenderer(c);
    }

    // Ince, duz kaydirma cubuklu, cizgili kaydirma alani.
    public static JScrollPane kaydirma(Component icerik) {
        JScrollPane k = new JScrollPane(icerik);
        k.setBorder(BorderFactory.createLineBorder(CIZGI, 1));
        k.getViewport().setBackground(Color.WHITE);
        k.getVerticalScrollBar().setUI(new InceKaydirmaUI());
        k.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        k.getHorizontalScrollBar().setUI(new InceKaydirmaUI());
        k.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 10));
        return k;
    }

    // Duz yazi alani: ince cizgi, 4/8 ic bosluk, Tema fontu.
    public static JTextField alan(int sutun) {
        JTextField a = new JTextField(sutun);
        a.setFont(GOVDE);
        a.setForeground(YAZI);
        a.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(CIZGI, 1),
                BorderFactory.createEmptyBorder(BOSLUK_K, BOSLUK_O, BOSLUK_K, BOSLUK_O)));
        return a;
    }

    public static JLabel etiket(String yazi) {
        JLabel e = new JLabel(yazi);
        e.setFont(GOVDE);
        e.setForeground(SOLUK);
        return e;
    }

    // 12 -> "12", 2.5 -> "2,5" (Turkce ondalik virgulu)
    public static String sayi(double d) {
        if (Math.abs(d - Math.rint(d)) < 0.005) {
            return String.valueOf((long) Math.rint(d));
        }
        return String.format(TR, "%.2f", d);
    }

    public static String para(double d) {
        return String.format(TR, "%.2f TL", d);
    }

    public static String kucukHarf(String metin) {
        return metin.toLowerCase(TR);
    }

    // Kalitim: DefaultTableCellRenderer'dan turer. Baslik hucresi altcizgili, govde hucresi bosluklu.
    private static final class HucreCizici extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;
        private final boolean baslikMi;

        HucreCizici(boolean baslikMi) {
            this.baslikMi = baslikMi;
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object deger, boolean secili, boolean odakta,
                int satir, int sutun) {
            super.getTableCellRendererComponent(t, deger, secili, odakta, satir, sutun);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, baslikMi ? 1 : 0, 0, CIZGI),
                    BorderFactory.createEmptyBorder(0, BOSLUK_O, 0, BOSLUK_O)));
            if (baslikMi) {
                setFont(KALIN);
                setBackground(KREM);
                setForeground(YESIL);
            } else {
                setToolTipText(deger == null ? null : deger.toString()); // kesilen metin tooltipte tam gorunur
                if (!secili) {
                    setBackground(Color.WHITE);
                    setForeground(YAZI);
                }
            }
            return this;
        }
    }

    // Kalitim: BasicScrollBarUI'den turer. Oklar yok; ince, yuvarlak, soluk gri tutamac.
    private static final class InceKaydirmaUI extends BasicScrollBarUI {

        @Override
        protected JButton createDecreaseButton(int yon) {
            return sifirDugme();
        }

        @Override
        protected JButton createIncreaseButton(int yon) {
            return sifirDugme();
        }

        private static JButton sifirDugme() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(Color.WHITE);
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0xC9C6BA));
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 6, 6);
            g2.dispose();
        }
    }

    // Kalitim: BasicTabbedPaneUI'den turer. Cerceve ve golge yok; secili sekmenin altinda yesil cizgi.
    public static final class DuzSekmeUI extends BasicTabbedPaneUI {

        public static javax.swing.plaf.ComponentUI createUI(JComponent c) {
            return new DuzSekmeUI();
        }

        @Override
        protected void installDefaults() {
            super.installDefaults();
            tabInsets = new Insets(BOSLUK_O, BOSLUK_B, BOSLUK_O, BOSLUK_B);
            selectedTabPadInsets = new Insets(0, 0, 0, 0);
            tabAreaInsets = new Insets(0, 0, 0, 0);
            contentBorderInsets = new Insets(1, 0, 0, 0);
        }

        @Override
        protected void paintTabBackground(Graphics g, int placement, int index, int x, int y, int w, int h,
                boolean secili) {
            g.setColor(KREM);
            g.fillRect(x, y, w, h);
        }

        @Override
        protected void paintTabBorder(Graphics g, int placement, int index, int x, int y, int w, int h,
                boolean secili) {
            if (secili) {
                g.setColor(YESIL);
                g.fillRect(x, y + h - 3, w, 3);
            }
        }

        @Override
        protected void paintContentBorder(Graphics g, int placement, int secilen) {
            if (secilen >= 0) {
                Rectangle r = rects[secilen];
                g.setColor(CIZGI);
                g.fillRect(0, r.y + r.height, tabPane.getWidth(), 1);
            }
        }

        @Override
        protected void paintFocusIndicator(Graphics g, int placement, Rectangle[] r, int index, Rectangle icon,
                Rectangle text, boolean secili) {
            // odak cercevesi cizilmez
        }

        @Override
        protected void paintText(Graphics g, int placement, Font font, FontMetrics fm, int index, String yazi,
                Rectangle r, boolean secili) {
            g.setFont(secili ? KALIN : GOVDE);
            g.setColor(secili ? YESIL : SOLUK);
            g.drawString(yazi, r.x, r.y + fm.getAscent());
        }

        @Override
        protected int getTabLabelShiftX(int placement, int index, boolean secili) {
            return 0;
        }

        @Override
        protected int getTabLabelShiftY(int placement, int index, boolean secili) {
            return 0;
        }
    }

    // Kalitim: JPanel'den turer. Duz, ince baslik cubugu: yesil zemin, solda ad, yaninda alt yazi.
    public static final class Baslik extends JPanel {

        private static final long serialVersionUID = 1L;

        public Baslik(String ad, String altYazi) {
            super(new BorderLayout(BOSLUK_B, 0));
            setBackground(YESIL);
            setBorder(BorderFactory.createEmptyBorder(BOSLUK_O, BOSLUK_B, BOSLUK_O, BOSLUK_B));
            JLabel logo = new JLabel(ad);
            logo.setFont(FIYAT);
            logo.setForeground(Color.WHITE);
            JLabel alt = new JLabel(altYazi);
            alt.setFont(GOVDE);
            alt.setForeground(VURGU);
            add(logo, BorderLayout.WEST);
            add(alt, BorderLayout.CENTER);
        }
    }
}
