package sofra.ui;

import java.util.ArrayList;
import javax.swing.table.AbstractTableModel;
import sofra.model.DolapUrunu;
import sofra.model.Malzeme;
import sofra.model.Yemek;
import sofra.servis.Dolap;

// Kalitim: AbstractTableModel'den turer. JTable veriyi bu siniftan ister (model-gorunum ayrimi).
public final class MalzemeModeli extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private static final String[] SUTUNLAR = {"Malzeme", "Miktar", "Birim", "Fiyat", "Al", "Dolapta"};

    private transient Yemek yemek;
    private transient Dolap dolap; // null ise eski davranis: hepsi isaretli, ipucu yok
    private double carpan = 1;
    private ArrayList<Boolean> al = new ArrayList<Boolean>(); // her satirin "Al" kutusu

    public void dolapAyarla(Dolap yeni) {
        dolap = yeni;
        varsayilanAl();
        fireTableDataChanged();
    }

    public void yemekAyarla(Yemek yeni) {
        yemek = yeni;
        carpan = 1;
        varsayilanAl();
        fireTableDataChanged();
    }

    // Porsiyon degisince miktar ve fiyatlar bu carpanla olceklenir; "Al" kutulari yeniden hesaplanir.
    public void carpanAyarla(double yeni) {
        carpan = yeni;
        varsayilanAl();
        fireTableDataChanged();
    }

    // Kutu yalniz dolapta ayni birimde ve yeterli miktarda urun varsa bos baslar.
    private void varsayilanAl() {
        al.clear();
        if (yemek != null) {
            for (int i = 0; i < yemek.getMalzemeler().size(); i++) {
                Malzeme m = yemek.getMalzemeler().get(i);
                al.add(Boolean.valueOf(!Dolap.yeterli(dolaptaki(m), m.getBirim(), m.getMiktar() * carpan)));
            }
        }
    }

    private DolapUrunu dolaptaki(Malzeme m) {
        return dolap == null ? null : dolap.dolaptakiUrun(m.getAd());
    }

    // Tek dugme: hepsi isaretliyse hicbirini isaretleme, degilse hepsini isaretle.
    public void hepsiniDegistir() {
        Boolean yeni = Boolean.valueOf(isaretliler().size() < al.size());
        for (int i = 0; i < al.size(); i++) {
            al.set(i, yeni);
        }
        fireTableDataChanged();
    }

    public double getCarpan() {
        return carpan;
    }

    public double toplamFiyat() {
        return yemek == null ? 0 : yemek.toplamMaliyet() * carpan;
    }

    // Isaretli satirlarin kopyalari (miktar henuz olceklenmemis)
    public ArrayList<Malzeme> isaretliler() {
        ArrayList<Malzeme> sonuc = new ArrayList<Malzeme>();
        for (int i = 0; i < al.size(); i++) {
            if (al.get(i).booleanValue()) {
                sonuc.add(yemek.getMalzemeler().get(i));
            }
        }
        return sonuc;
    }

    @Override
    public int getRowCount() {
        return yemek == null ? 0 : yemek.getMalzemeler().size();
    }

    @Override
    public int getColumnCount() {
        return SUTUNLAR.length;
    }

    @Override
    public String getColumnName(int sutun) {
        return SUTUNLAR[sutun];
    }

    @Override
    public Class<?> getColumnClass(int sutun) {
        return sutun == 4 ? Boolean.class : String.class; // Boolean -> JTable onay kutusu cizer
    }

    @Override
    public boolean isCellEditable(int satir, int sutun) {
        return sutun == 4;
    }

    @Override
    public Object getValueAt(int satir, int sutun) {
        Malzeme m = yemek.getMalzemeler().get(satir);
        if (sutun == 0) {
            return m.getAd();
        } else if (sutun == 1) {
            return Tema.sayi(m.getMiktar() * carpan);
        } else if (sutun == 2) {
            return m.getBirim();
        } else if (sutun == 3) {
            return m.getBirimFiyat() == 0 ? "-" : Tema.para(m.toplamFiyat() * carpan);
        }
        if (sutun == 5) {
            DolapUrunu u = dolaptaki(m);
            return u == null ? "" : "Dolapta: " + Tema.sayi(u.getMiktar()) + " " + u.getBirim() + ", "
                    + Tema.sayi(m.getMiktar() * carpan) + " gerekli";
        }
        return al.get(satir);
    }

    @Override
    public void setValueAt(Object deger, int satir, int sutun) {
        if (sutun == 4) {
            al.set(satir, (Boolean) deger);
            fireTableCellUpdated(satir, sutun);
        }
    }
}
