package sofra.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.TableModel;

// JOptionPane yerine Tema'ya uygun duz, Turkce pencereler: bilgi/hata, siparis onayi, tablo listesi.
public final class Bildirim {

    private Bildirim() {
    }

    // Tek mesaj + "Tamam".
    public static void mesaj(Component sahip, String baslik, String metin) {
        JTextArea yazi = new JTextArea(metin, 3, 28);
        yazi.setEditable(false);
        yazi.setOpaque(false);
        yazi.setLineWrap(true);
        yazi.setWrapStyleWord(true);
        yazi.setFont(Tema.GOVDE);
        yazi.setForeground(Tema.YAZI);
        JDialog d = kabuk(sahip, baslik, yazi);
        d.add(satir(d, null, "Tamam", Tema.YESIL, Color.WHITE), BorderLayout.SOUTH);
        d.pack();
        d.setLocationRelativeTo(d.getOwner());
        d.setVisible(true);
    }

    // Siparis onayi (gosterilmeden): "Onayla" sonuc[0]'i true yapar, "Vazgec" ve X false birakir.
    public static JDialog siparisOnayi(Component sahip, TableModel model, String toplam, boolean[] sonuc) {
        JTable tablo = new JTable(model);
        tablo.getColumnModel().getColumn(1).setPreferredWidth(120);
        JDialog d = kabuk(sahip, "Siparişi onayla", liste(tablo));

        JLabel buyuk = new JLabel(toplam, SwingConstants.RIGHT);
        buyuk.setFont(Tema.FIYAT.deriveFont(32f));
        buyuk.setForeground(Tema.YESIL);
        JLabel not = Tema.etiket("Gerçek satın alma yapılmaz, yalnız liste kaydedilir.");
        not.setFont(Tema.GOVDE.deriveFont(12f));

        JPanel alt = new JPanel(new BorderLayout(0, 8));
        alt.setOpaque(false);
        alt.add(buyuk, BorderLayout.NORTH);
        alt.add(satir(d, sonuc, "Onayla", Tema.YESIL, Color.WHITE, "Vazgeç", Tema.CIZGI, Tema.YAZI),
                BorderLayout.CENTER);
        alt.add(not, BorderLayout.SOUTH);
        d.add(alt, BorderLayout.SOUTH);
        d.pack();
        return d;
    }

    // Salt okunur tablo + "Kapat" (gosterilmeden).
    public static JDialog tabloPenceresi(Component sahip, String baslik, TableModel model) {
        JDialog d = kabuk(sahip, baslik, liste(new JTable(model)));
        d.add(satir(d, null, "Kapat", Tema.YESIL, Color.WHITE), BorderLayout.SOUTH);
        d.pack();
        return d;
    }

    private static Component liste(JTable tablo) {
        Tema.tablo(tablo);
        for (int i = 1; i < tablo.getColumnCount(); i++) {
            Tema.hizala(tablo, i, SwingConstants.RIGHT);
        }
        int son = tablo.getColumnCount() - 1;
        tablo.getColumnModel().getColumn(son).setMinWidth(90);
        tablo.getColumnModel().getColumn(son).setMaxWidth(90);
        JComponent k = Tema.kaydirma(tablo);
        k.setPreferredSize(new Dimension(440, 260));
        return k;
    }

    // Baslik (Tema.BASLIK) ustte, icerik ortada; dugme/alt kisim cagiran ekler.
    private static JDialog kabuk(Component sahip, String baslik, Component orta) {
        Window ust = sahip == null ? null : SwingUtilities.getWindowAncestor(sahip);
        JDialog d = new JDialog(ust, baslik, java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        JPanel kok = new JPanel(new BorderLayout(0, 12));
        kok.setBackground(Tema.KREM);
        kok.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        JLabel b = new JLabel(baslik);
        b.setFont(Tema.BASLIK);
        b.setForeground(Tema.YESIL);
        kok.add(b, BorderLayout.NORTH);
        kok.add(orta, BorderLayout.CENTER);
        d.setContentPane(kok);
        return d;
    }

    // Sagda duran dugmeler: [yazi, arka, on] ucluleri. sonuc verilmisse ilk dugme onu true yapar.
    private static JPanel satir(final JDialog d, final boolean[] sonuc, Object... dugmeler) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        p.setOpaque(false);
        for (int i = 0; i < dugmeler.length; i += 3) {
            JButton b = Tema.dugme((String) dugmeler[i], (Color) dugmeler[i + 1], (Color) dugmeler[i + 2]);
            final boolean evet = i == 0;
            b.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (sonuc != null) {
                        sonuc[0] = evet;
                    }
                    d.dispose();
                }
            });
            p.add(b);
        }
        return p;
    }
}
