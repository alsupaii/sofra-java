package sofra.ui;

import javax.swing.SwingUtilities;

// Swing penceresini baslatir. Pencere olay dagitim is parcacliginda (EDT) olusturulur.
public class PencereMain {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new Pencere().setVisible(true);
            }
        });
    }
}
