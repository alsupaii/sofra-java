package sofra.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.util.HashMap;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;
import sofra.model.Yemek;

// Arayuz (interface): ListCellRenderer'i gerceklestirir; JList her satiri bununla cizer.
// Kalitim: JPanel'den turer. Kompozisyon: icinde 3 JLabel var.
public final class TarifHucresi extends JPanel implements ListCellRenderer<Yemek> {

    private static final long serialVersionUID = 1L;

    private HashMap<String, String> slugHaritasi;
    private JLabel resim = new JLabel();
    private JLabel ad = new JLabel();
    private JLabel alt = new JLabel();

    public TarifHucresi(HashMap<String, String> slugHaritasi) {
        super(new BorderLayout(12, 0));
        this.slugHaritasi = slugHaritasi;
        setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        ad.setFont(Tema.KALIN);
        alt.setFont(Tema.GOVDE);
        alt.setForeground(Tema.SOLUK);
        JPanel yazilar = new JPanel(new BorderLayout());
        yazilar.setOpaque(false);
        yazilar.add(ad, BorderLayout.CENTER);
        yazilar.add(alt, BorderLayout.SOUTH);
        add(resim, BorderLayout.WEST);
        add(yazilar, BorderLayout.CENTER);
    }

    // Cok bicimlilik: JList bu metodu cagirir, her satir icin ayni nesne yeniden doldurulur.
    @Override
    public Component getListCellRendererComponent(JList<? extends Yemek> liste, Yemek yemek, int sira,
            boolean secili, boolean odakli) {
        resim.setIcon(Tema.tabak(slugHaritasi.get(yemek.getAd()), 56));
        ad.setText(yemek.getAd());
        alt.setText(yemek.tur() + " · " + yemek.getKategori());
        Color arka = secili ? Tema.VURGU : Color.WHITE;
        setBackground(arka);
        ad.setForeground(Tema.YAZI);
        return this;
    }
}
