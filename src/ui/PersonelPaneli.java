package ui;

import model.Brans;
import model.Doktor;
import model.Hasta;
import model.Personel;
import model.Randevu;
import pattern.RandevuObserver;
import pattern.RandevuYoneticisi;
import service.RandevuFacade;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalTime;
import java.util.List;

public class PersonelPaneli extends JFrame implements RandevuObserver {
    private final Personel aktifPersonel;
    private final RandevuFacade facade;

    private final JTextField txtHastaAd = new JTextField(10);
    private final JTextField txtHastaSoyad = new JTextField(10);
    private final JTextField txtHastaTc = new JTextField(11);
    private final JTextField txtHastaTel = new JTextField(11);
    private final JTextField txtHastaEmail = new JTextField(14);
    private final JTextField txtHastaSifre = new JTextField("1234", 8);

    private final DefaultTableModel hastaModel = new DefaultTableModel(
            new Object[]{"ID", "Ad Soyad", "TC No", "Telefon", "E-posta"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblHastalar = new JTable(hastaModel);

    private final JTextField txtDoktorAd = new JTextField(10);
    private final JTextField txtDoktorSoyad = new JTextField(10);
    private final JTextField txtDoktorTc = new JTextField(11);
    private final JTextField txtDoktorTel = new JTextField(11);
    private final JTextField txtDoktorEmail = new JTextField(14);
    private final JTextField txtDoktorSifre = new JTextField("1234", 8);
    private final JComboBox<Brans> cmbBrans = new JComboBox<>();
    private final JTextField txtPoliklinik = new JTextField(14);

    private final DefaultTableModel doktorModel = new DefaultTableModel(
            new Object[]{"Doktor ID", "Ad Soyad", "Branş", "Poliklinik"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblDoktorlar = new JTable(doktorModel);

    private final JComboBox<Doktor> cmbSaatDoktor = new JComboBox<>();
    private final JComboBox<String> cmbSaatGun = new JComboBox<>(new String[]{
            "Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi", "Pazar"
    });
    private final JTextField txtBaslangic = new JTextField("09:00", 6);
    private final JTextField txtBitis = new JTextField("17:00", 6);

    private final DefaultTableModel randevuModel = new DefaultTableModel(
            new Object[]{"Randevu ID", "Hasta", "Doktor", "Branş", "Tarih", "Saat", "Durum", "Not"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblRandevular = new JTable(randevuModel);
    private final JLabel lblYogunluk = new JLabel("Toplam Randevu: 0");
    private final JLabel lblBildirim = new JLabel("Son durum: Hazır");

    public PersonelPaneli(Personel personel, RandevuFacade facade) {
        this.aktifPersonel = personel;
        this.facade = facade;

        setTitle("Personel Paneli - " + personel.getAd() + " " + personel.getSoyad());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 700);
        setLocationRelativeTo(null);

        RandevuYoneticisi.getInstance().ekle(this);

        JPanel ustPanel = new JPanel(new BorderLayout());
        ustPanel.setBorder(new EmptyBorder(10, 14, 10, 14));
        ustPanel.setBackground(new Color(25, 65, 115));

        JLabel lblBaslik = new JLabel("Personel Yönetim Paneli - " + personel.getAd() + " " + personel.getSoyad() + " (Rol: PERSONEL)");
        lblBaslik.setForeground(Color.WHITE);
        lblBaslik.setFont(new Font("SansSerif", Font.BOLD, 14));
        ustPanel.add(lblBaslik, BorderLayout.WEST);

        JButton btnCikis = new JButton("Çıkış Yap");
        btnCikis.addActionListener(e -> cikisYap());
        ustPanel.add(btnCikis, BorderLayout.EAST);

        JTabbedPane sekmeler = new JTabbedPane();
        sekmeler.addTab("Hasta Yönetimi", hastaSekmesiOlustur());
        sekmeler.addTab("Doktor & Çalışma Takvimi", doktorSekmesiOlustur());
        sekmeler.addTab("Randevu & Yoğunluk İzleme", randevuSekmesiOlustur());

        JPanel altPanel = new JPanel(new BorderLayout());
        altPanel.setBorder(new EmptyBorder(6, 14, 6, 14));
        altPanel.add(lblBildirim, BorderLayout.WEST);

        setLayout(new BorderLayout());
        add(ustPanel, BorderLayout.NORTH);
        add(sekmeler, BorderLayout.CENTER);
        add(altPanel, BorderLayout.SOUTH);

        verileriYukle();
    }

    private JPanel hastaSekmesiOlustur() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        form.setBorder(BorderFactory.createTitledBorder("Yeni Hasta Kaydı"));
        JButton btnEkle = new JButton("Hasta Kaydet");
        btnEkle.addActionListener(e -> hastaKaydetAction());

        form.add(new JLabel("Ad:")); form.add(txtHastaAd);
        form.add(new JLabel("Soyad:")); form.add(txtHastaSoyad);
        form.add(new JLabel("TC:")); form.add(txtHastaTc);
        form.add(new JLabel("Tel:")); form.add(txtHastaTel);
        form.add(new JLabel("E-posta:")); form.add(txtHastaEmail);
        form.add(new JLabel("Şifre:")); form.add(txtHastaSifre);
        form.add(btnEkle);

        JPanel altAksiyon = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnSil = new JButton("Seçili Hastayı Sil");
        btnSil.addActionListener(e -> hastaSilAction());
        altAksiyon.add(btnSil);

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblHastalar), BorderLayout.CENTER);
        panel.add(altAksiyon, BorderLayout.SOUTH);
        return panel;
    }

    private void hastaSilAction() {
        int seciliSatir = tblHastalar.getSelectedRow();
        if (seciliSatir < 0) {
            JOptionPane.showMessageDialog(this, "Lütfen tablodan silinecek hastayı seçin.");
            return;
        }

        int hastaId = (int) hastaModel.getValueAt(seciliSatir, 0);
        String adSoyad = hastaModel.getValueAt(seciliSatir, 1).toString();

        int onay = JOptionPane.showConfirmDialog(
                this,
                adSoyad + " (ID: " + hastaId + ") adlı hasta kaydını silmek istediğinize emin misiniz?",
                "Hasta Silme Onayı",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (onay != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (facade.hastaSil(aktifPersonel, hastaId)) {
                hastalariYukle();
                JOptionPane.showMessageDialog(this, "Hasta kaydı silindi.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Silme Hatası", JOptionPane.WARNING_MESSAGE);
        }
    }

    private JPanel doktorSekmesiOlustur() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel ustKutu = new JPanel();
        ustKutu.setLayout(new BoxLayout(ustKutu, BoxLayout.Y_AXIS));

        JPanel doktorForm = new JPanel(new GridLayout(2, 1, 4, 6));
        doktorForm.setBorder(BorderFactory.createTitledBorder("Yeni Doktor Kaydı"));

        JPanel satir1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        satir1.add(new JLabel("Ad:"));
        satir1.add(txtDoktorAd);
        satir1.add(new JLabel("Soyad:"));
        satir1.add(txtDoktorSoyad);
        satir1.add(new JLabel("TC:"));
        satir1.add(txtDoktorTc);
        satir1.add(new JLabel("Tel:"));
        satir1.add(txtDoktorTel);
        satir1.add(new JLabel("E-posta:"));
        satir1.add(txtDoktorEmail);

        JPanel satir2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        satir2.add(new JLabel("Şifre:"));
        satir2.add(txtDoktorSifre);
        satir2.add(new JLabel("Branş:"));
        satir2.add(cmbBrans);
        satir2.add(new JLabel("Poliklinik:"));
        satir2.add(txtPoliklinik);

        JButton btnDoktorEkle = new JButton("Doktor Kaydet");
        btnDoktorEkle.addActionListener(e -> doktorKaydetAction());
        satir2.add(btnDoktorEkle);

        doktorForm.add(satir1);
        doktorForm.add(satir2);

        JPanel saatForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        saatForm.setBorder(BorderFactory.createTitledBorder("Doktor Çalışma Takvimi Tanımla"));
        JButton btnSaatEkle = new JButton("Takvim Ekle");
        btnSaatEkle.addActionListener(e -> personelCalismaSaatiEkleAction());

        saatForm.add(new JLabel("Doktor:"));
        saatForm.add(cmbSaatDoktor);
        saatForm.add(new JLabel("Gün:"));
        saatForm.add(cmbSaatGun);
        saatForm.add(new JLabel("Başlangıç:"));
        saatForm.add(txtBaslangic);
        saatForm.add(new JLabel("Bitiş:"));
        saatForm.add(txtBitis);
        saatForm.add(btnSaatEkle);

        ustKutu.add(doktorForm);
        ustKutu.add(Box.createVerticalStrut(6));
        ustKutu.add(saatForm);

        panel.add(ustKutu, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblDoktorlar), BorderLayout.CENTER);
        return panel;
    }

    private JPanel randevuSekmesiOlustur() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel ustBilgi = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        JButton btnYenile = new JButton("Randevuları Yenile");
        JButton btnSil = new JButton("Seçili Randevuyu Sil");
        btnYenile.addActionListener(e -> randevulariYukle());
        btnSil.addActionListener(e -> randevuSilAction());

        ustBilgi.add(lblYogunluk);
        ustBilgi.add(btnYenile);
        ustBilgi.add(btnSil);

        panel.add(ustBilgi, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblRandevular), BorderLayout.CENTER);
        return panel;
    }

    private void verileriYukle() {
        cmbBrans.removeAllItems();
        for (Brans b : facade.tumBranslariGetir()) {
            cmbBrans.addItem(b);
        }

        hastalariYukle();
        doktorlariYukle();
        randevulariYukle();
    }

    private void hastalariYukle() {
        hastaModel.setRowCount(0);
        for (Hasta h : facade.hastalariListele(aktifPersonel)) {
            hastaModel.addRow(new Object[]{
                    h.getId(), h.getAd() + " " + h.getSoyad(), h.getTcNo(), h.getTelefon(), h.getEmail()
            });
        }
    }

    private void doktorlariYukle() {
        doktorModel.setRowCount(0);
        cmbSaatDoktor.removeAllItems();
        for (Doktor d : facade.tumDoktorlariGetir()) {
            doktorModel.addRow(new Object[]{
                    d.getDoktorId(), d.getAd() + " " + d.getSoyad(), d.getBransAdi(), d.getPoliklinik()
            });
            cmbSaatDoktor.addItem(d);
        }
    }

    private void randevulariYukle() {
        randevuModel.setRowCount(0);
        List<Randevu> liste = facade.kullanicininRandevulari(aktifPersonel);
        int planlanan = 0;
        for (Randevu r : liste) {
            if ("Planlandı".equalsIgnoreCase(r.getDurum())) {
                planlanan++;
            }
            randevuModel.addRow(new Object[]{
                    r.getRandevuId(), r.getHastaAdSoyad(), r.getDoktorAdSoyad(),
                    r.getBransAdi(), r.getTarih(), r.getSaat(), r.getDurum(),
                    r.getMuayeneNotu() != null ? r.getMuayeneNotu() : ""
            });
        }
        lblYogunluk.setText("Toplam Randevu: " + liste.size() + " | Aktif (Planlandı): " + planlanan);
    }

    private void hastaKaydetAction() {
        try {
            boolean ok = facade.yeniHastaKaydet(
                    aktifPersonel, txtHastaAd.getText(), txtHastaSoyad.getText(),
                    txtHastaTc.getText(), txtHastaTel.getText(), txtHastaEmail.getText(), txtHastaSifre.getText()
            );
            if (ok) {
                txtHastaAd.setText("");
                txtHastaSoyad.setText("");
                txtHastaTc.setText("");
                txtHastaTel.setText("");
                txtHastaEmail.setText("");
                txtHastaSifre.setText("1234");
                hastalariYukle();
                JOptionPane.showMessageDialog(this, "Yeni hasta kaydı eklendi.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Kayıt Hatası", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void doktorKaydetAction() {
        Brans seciliBrans = (Brans) cmbBrans.getSelectedItem();
        if (seciliBrans == null) {
            JOptionPane.showMessageDialog(this, "Lütfen bir branş seçin.");
            return;
        }
        try {
            boolean ok = facade.yeniDoktorKaydet(
                    aktifPersonel, txtDoktorAd.getText(), txtDoktorSoyad.getText(),
                    txtDoktorTc.getText(), txtDoktorTel.getText(), txtDoktorEmail.getText(),
                    txtDoktorSifre.getText(), seciliBrans.getBransId(), txtPoliklinik.getText()
            );
            if (ok) {
                txtDoktorAd.setText("");
                txtDoktorSoyad.setText("");
                txtDoktorTc.setText("");
                txtDoktorTel.setText("");
                txtDoktorEmail.setText("");
                txtDoktorSifre.setText("1234");
                txtPoliklinik.setText("");
                doktorlariYukle();
                JOptionPane.showMessageDialog(this, "Yeni doktor kaydı eklendi.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Kayıt Hatası", JOptionPane.WARNING_MESSAGE);
        }
    }
    private void personelCalismaSaatiEkleAction() {
        Doktor seciliDoktor = (Doktor) cmbSaatDoktor.getSelectedItem();
        if (seciliDoktor == null) {
            JOptionPane.showMessageDialog(this, "Lütfen bir doktor seçin.");
            return;
        }
        try {
            String gun = (String) cmbSaatGun.getSelectedItem();
            LocalTime baslangic = LocalTime.parse(txtBaslangic.getText().trim());
            LocalTime bitis = LocalTime.parse(txtBitis.getText().trim());

            if (facade.calismaSaatiEkle(aktifPersonel, seciliDoktor.getDoktorId(), gun, baslangic, bitis)) {
                JOptionPane.showMessageDialog(this, "Çalışma saati tanımlandı.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Hata", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void randevuSilAction() {
        int seciliSatir = tblRandevular.getSelectedRow();
        if (seciliSatir < 0) {
            JOptionPane.showMessageDialog(this, "Lütfen silinecek randevuyu seçin.");
            return;
        }
        int randevuId = (int) randevuModel.getValueAt(seciliSatir, 0);
        try {
            if (facade.randevuSil(aktifPersonel, randevuId)) {
                randevulariYukle();
                JOptionPane.showMessageDialog(this, "Randevu kaydı silindi.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Silme Hatası", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void cikisYap() {
        RandevuYoneticisi.getInstance().cikar(this);
        new GirisEkrani().setVisible(true);
        dispose();
    }

    @Override
    public void guncelle(Randevu randevu) {
        SwingUtilities.invokeLater(() -> {
            randevulariYukle();
            lblBildirim.setText("Son güncelleme: Randevu #" + randevu.getRandevuId() + " (" + randevu.getDurum() + ")");
        });
    }
}
