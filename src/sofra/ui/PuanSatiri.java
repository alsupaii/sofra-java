package sofra.ui;

import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import sofra.hata.GecersizGirdiException;
import sofra.model.Puanlanabilir;
import sofra.model.Yemek;
import sofra.servis.PuanDeposu;

// Kalitim: JPanel. Arayuz: hedef Puanlanabilir; Yemek ise ve depo varsa puan veri/puanlar.txt'ye de yazilir.
public final class PuanSatiri extends JPanel {

    private static final long serialVersionUID = 1L;

    private transient Puanlanabilir hedef;
    private transient PuanDeposu depo; // varsa puanlar dosyaya da yazilir
    private JLabel ortalama = new JLabel(" ");

    public PuanSatiri() {
        super(new FlowLayout(FlowLayout.LEFT, 6, 0));
        setOpaque(false);
        JLabel yazi = new JLabel("Puan ver:");
        yazi.setFont(Tema.KALIN);
        yazi.setForeground(Tema.YAZI);
        add(yazi);
        for (int i = 1; i <= 5; i++) {
            final int puan = i;
            JButton b = Tema.dugme(String.valueOf(i), Tema.VURGU, Tema.YAZI);
            b.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 11, 4, 11));
            b.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    puanVer(puan);
                }
            });
            add(b);
        }
        ortalama.setFont(Tema.KALIN);
        ortalama.setForeground(Tema.YESIL);
        add(ortalama);
    }

    public void hedefAyarla(Puanlanabilir yeni) {
        hedef = yeni;
        yaz();
    }

    private void puanVer(int puan) {
        if (hedef == null) {
            return;
        }
        try {
            if (depo != null && hedef instanceof Yemek) {
                depo.puanVer((Yemek) hedef, puan); // bellege verir + dosyaya yazar
            } else {
                hedef.puanVer(puan);
            }
            yaz();
        } catch (GecersizGirdiException e) {
            ortalama.setText(e.getMessage());
        } catch (IOException e) {
            yaz(); // puan bellekte duruyor, sadece dosya yazilamadi
            Bildirim.mesaj(this, "Puan ver", e.getMessage());
        }
    }

    public void depoAyarla(PuanDeposu yeni) {
        depo = yeni;
    }

    private void yaz() {
        if (hedef == null || hedef.ortalamaPuan() == 0.0) {
            ortalama.setText("Henüz puan yok");
        } else {
            ortalama.setText("Ortalama: " + Tema.sayi(hedef.ortalamaPuan()) + " / 5");
        }
    }
}
