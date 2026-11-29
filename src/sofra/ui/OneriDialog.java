package sofra.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import sofra.hata.Dogrulama;
import sofra.model.DolapUrunu;
import sofra.model.Malzeme;
import sofra.model.Yemek;
import sofra.servis.Dolap;

// "Elimdekiyle ne pisirebilirim". Kalitim: JDialog. Liste Dolap.pisirilebilirler() ile bulunur,
// sonra tarihi en yakin urunu olan tarif one alinir (konsoldaki Main.oneriGoster ile ayni servis).
public final class OneriDialog extends JDialog {

    private static final long serialVersionUID = 1L;
    public static final String ONCE = "Önce bunu pişir";
    private static final int ESIK = 3; // Dolap.onceBunuPisir ile ayni: 0-3 gun

    private transient ArrayList<Yemek> sirali;
    private transient Dolap dolap;

    public OneriDialog(Frame sahip, Dolap dolap, ArrayList<Yemek> yemekler) {
        super(sahip, "Elimdekiyle ne pişirebilirim", true);
        this.dolap = dolap;
        this.sirali = sirala(dolap, yemekler);
        getContentPane().setBackground(Tema.KREM);
        setLayout(new BorderLayout(0, 10));

        DefaultTableModel model = new DefaultTableModel(new Object[] {"Tarif", "Dolaptaki ürün", "Not"}, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int satir, int sutun) {
                return false;
            }
        };
        for (int i = 0; i < sirali.size(); i++) {
            DolapUrunu u = enYakinUrun(dolap, sirali.get(i));
            model.addRow(new Object[] {sirali.get(i).getAd(), u.getAd() + " (" + u.kalanGun() + " gün)",
                    onceMi(u) ? ONCE : "Hazır"});
        }
        JTable tablo = new JTable(model);
        Tema.tablo(tablo);
        tablo.getColumnModel().getColumn(2).setCellRenderer(new NotCizici());
        tablo.getColumnModel().getColumn(0).setPreferredWidth(230);
        tablo.getColumnModel().getColumn(1).setPreferredWidth(190);
        tablo.getColumnModel().getColumn(2).setPreferredWidth(140);
        JScrollPane kaydirma = Tema.kaydirma(tablo);
        kaydirma.setPreferredSize(new Dimension(620, 300));

        JLabel ust = new JLabel(sirali.size() + " tarifin bütün malzemesi dolapta. Tarihi en yakın ürün başta.");
        ust.setFont(Tema.KALIN);
        ust.setForeground(Tema.YAZI);
        ust.setBorder(BorderFactory.createEmptyBorder(14, 16, 0, 16));

        JButton kapat = Tema.dugme("Kapat", Tema.YESIL, Color.WHITE);
        kapat.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        alt.setOpaque(false);
        alt.add(kapat);

        JPanel orta = new JPanel(new BorderLayout());
        orta.setOpaque(false);
        orta.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
        orta.add(kaydirma, BorderLayout.CENTER);

        add(ust, BorderLayout.NORTH);
        add(orta, BorderLayout.CENTER);
        add(alt, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(sahip);
    }

    private static boolean onceMi(DolapUrunu u) {
        return u != null && u.kalanGun() <= ESIK;
    }

    // Yemegin malzemelerinden dolapta bulunan ve tarihi gecmemis olanlarin en yakin bitenini verir.
    public static DolapUrunu enYakinUrun(Dolap dolap, Yemek yemek) {
        DolapUrunu en = null;
        ArrayList<Malzeme> malzemeler = yemek.getMalzemeler();
        ArrayList<DolapUrunu> urunler = dolap.getUrunler();
        for (int i = 0; i < malzemeler.size(); i++) {
            String aranan = Dogrulama.normalle(malzemeler.get(i).getAd());
            for (int j = 0; j < urunler.size(); j++) {
                DolapUrunu u = urunler.get(j);
                if (u.kalanGun() >= 0 && Dogrulama.normalle(u.getAd()).equals(aranan)
                        && (en == null || u.kalanGun() < en.kalanGun())) {
                    en = u;
                }
            }
        }
        return en;
    }

    // Tam eslesen tarifler (Dolap.pisirilebilirler), tarihi en yakin urunu olan basta.
    public static ArrayList<Yemek> sirala(final Dolap dolap, ArrayList<Yemek> yemekler) {
        ArrayList<Yemek> sonuc = dolap.pisirilebilirler(yemekler);
        // Anonim Comparator: kucuk kalan gun once. Collections.sort kararlidir, esitlikte sira bozulmaz.
        Collections.sort(sonuc, new Comparator<Yemek>() {
            @Override
            public int compare(Yemek a, Yemek b) {
                return Integer.compare(enYakinUrun(dolap, a).kalanGun(), enYakinUrun(dolap, b).kalanGun());
            }
        });
        return sonuc;
    }

    public ArrayList<Yemek> getSirali() {
        return sirali;
    }

    public Dolap getDolap() {
        return dolap;
    }

    // "Once bunu pisir" hucresi turuncu ve kalin.
    private static class NotCizici extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object deger, boolean secili, boolean odakta,
                int satir, int sutun) {
            super.getTableCellRendererComponent(t, deger, secili, odakta, satir, sutun);
            boolean once = ONCE.equals(deger);
            setForeground(once ? DolapPaneli.TURUNCU_RENK : DolapPaneli.YESIL_RENK);
            setFont(Tema.KALIN);
            return this;
        }
    }
}
