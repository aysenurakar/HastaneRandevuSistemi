package ui;

import model.CalismaSaati;
import model.Doktor;
import model.Randevu;
import pattern.RandevuObserver;
import pattern.RandevuYoneticisi;
import service.RandevuFacade;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

public class DoktorPaneli extends JFrame implements RandevuObserver {
    private final Doktor aktifDoktor;
    private final RandevuFacade facade;

    private final JComboBox<String> cmbGorunum = new JComboBox<>(new String[]{"Günlük Takvim", "Haftalık Takvim", "Tüm Randevular"});
    private final JTextField txtTarih = new JTextField(10);

    private final DefaultTableModel randevuModel = new DefaultTableModel(
            new Object[]{"Randevu ID", "Tarih", "Saat", "Hasta", "Durum", "Muayene Notu"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblRandevular = new JTable(randevuModel);

    private final JComboBox<String> cmbDurum = new JComboBox<>(new String[]{"Planlandı", "Tamamlandı", "Gelmedi", "İptal"});
    private final JTextField txtMuayeneNotu = new JTextField(26);

    private final DefaultTableModel saatModel = new DefaultTableModel(
            new Object[]{"Saat ID", "Gün", "Başlangıç", "Bitiş"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblSaatler = new JTable(saatModel);

    private final JComboBox<String> cmbGun = new JComboBox<>(new String[]{
            "Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma"
    });
    private final JTextField txtBaslangic = new JTextField("09:00", 6);
    private final JTextField txtBitis = new JTextField("17:00", 6);
    private final JLabel lblBildirim = new JLabel("Son durum: Hazır");

    public DoktorPaneli(Doktor doktor, RandevuFacade facade) {
        this.aktifDoktor = doktor;
        this.facade = facade;

        setTitle("Doktor Paneli - Dr. " + doktor.getAd() + " " + doktor.getSoyad());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 660);
        setLocationRelativeTo(null);

        RandevuYoneticisi.getInstance().ekle(this);

        JPanel ustPanel = new JPanel(new BorderLayout());
        ustPanel.setBorder(new EmptyBorder(10, 14, 10, 14));
        ustPanel.setBackground(new Color(25, 65, 115));

        String bilgi = "Dr. " + doktor.getAd() + " " + doktor.getSoyad()
                + " | Branş: " + doktor.getBransAdi()
                + " | Poliklinik: " + doktor.getPoliklinik();
        JLabel lblBaslik = new JLabel(bilgi);
        lblBaslik.setForeground(Color.WHITE);
        lblBaslik.setFont(new Font("SansSerif", Font.BOLD, 13));
        ustPanel.add(lblBaslik, BorderLayout.WEST);

        JButton btnCikis = new JButton("Çıkış Yap");
        btnCikis.addActionListener(e -> cikisYap());
        ustPanel.add(btnCikis, BorderLayout.EAST);

        JTabbedPane sekmeler = new JTabbedPane();
        sekmeler.addTab("Randevu Takvimi & Muayene", takvimSekmesiOlustur());
        sekmeler.addTab("Çalışma Saatlerim", calismaSaatiSekmesiOlustur());

        JPanel altPanel = new JPanel(new BorderLayout());
        altPanel.setBorder(new EmptyBorder(6, 14, 6, 14));
        altPanel.add(lblBildirim, BorderLayout.WEST);

        setLayout(new BorderLayout());
        add(ustPanel, BorderLayout.NORTH);
        add(sekmeler, BorderLayout.CENTER);
        add(altPanel, BorderLayout.SOUTH);

        txtTarih.setText(LocalDate.now().toString());
        randevulariYukle();
        calismaSaatleriniYukle();
    }

    private JPanel takvimSekmesiOlustur() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel filtrePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        JButton btnFiltrele = new JButton("Listele");
        cmbGorunum.addActionListener(e -> randevulariYukle());
        btnFiltrele.addActionListener(e -> randevulariYukle());

        filtrePanel.add(new JLabel("Görünüm:"));
        filtrePanel.add(cmbGorunum);
        filtrePanel.add(new JLabel("Referans Tarih:"));
        filtrePanel.add(txtTarih);
        filtrePanel.add(btnFiltrele);

        JPanel islemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        islemPanel.setBorder(BorderFactory.createTitledBorder("Seçili Randevu Durumu ve Muayene Notu"));
        JButton btnGuncelle = new JButton("Durum ve Notu Kaydet");
        btnGuncelle.addActionListener(e -> durumVeNotKaydetAction());

        islemPanel.add(new JLabel("Yeni Durum:"));
        islemPanel.add(cmbDurum);
        islemPanel.add(new JLabel("Muayene Notu:"));
        islemPanel.add(txtMuayeneNotu);
        islemPanel.add(btnGuncelle);

        JPanel altBolum = new JPanel(new BorderLayout());
        altBolum.add(islemPanel, BorderLayout.CENTER);

        panel.add(filtrePanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblRandevular), BorderLayout.CENTER);
        panel.add(altBolum, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel calismaSaatiSekmesiOlustur() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel eklePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        eklePanel.setBorder(BorderFactory.createTitledBorder("Yeni Çalışma Aralığı Ekle"));
        JButton btnEkle = new JButton("Çalışma Saati Ekle");
        btnEkle.addActionListener(e -> calismaSaatiEkleAction());

        eklePanel.add(new JLabel("Gün:"));
        eklePanel.add(cmbGun);
        eklePanel.add(new JLabel("Başlangıç (SS:DD):"));
        eklePanel.add(txtBaslangic);
        eklePanel.add(new JLabel("Bitiş (SS:DD):"));
        eklePanel.add(txtBitis);
        eklePanel.add(btnEkle);

        JPanel altPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnSil = new JButton("Seçili Saati Sil");
        btnSil.addActionListener(e -> calismaSaatiSilAction());
        altPanel.add(btnSil);

        panel.add(eklePanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblSaatler), BorderLayout.CENTER);
        panel.add(altPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void randevulariYukle() {
        randevuModel.setRowCount(0);
        List<Randevu> tum = facade.kullanicininRandevulari(aktifDoktor);

        LocalDate referansTarih;
        try {
            referansTarih = LocalDate.parse(txtTarih.getText().trim());
        } catch (Exception e) {
            referansTarih = LocalDate.now();
        }

        String secim = (String) cmbGorunum.getSelectedItem();
        LocalDate haftaBasi = referansTarih.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate haftaSonu = haftaBasi.plusDays(6);

        for (Randevu r : tum) {
            boolean dahilEt = switch (secim) {
                case "Günlük Takvim" -> r.getTarih().equals(referansTarih);
                case "Haftalık Takvim" -> !r.getTarih().isBefore(haftaBasi) && !r.getTarih().isAfter(haftaSonu);
                default -> true;
            };

            if (dahilEt) {
                randevuModel.addRow(new Object[]{
                        r.getRandevuId(),
                        r.getTarih(),
                        r.getSaat(),
                        r.getHastaAdSoyad(),
                        r.getDurum(),
                        r.getMuayeneNotu() != null ? r.getMuayeneNotu() : ""
                });
            }
        }
    }

    private void durumVeNotKaydetAction() {
        int seciliSatir = tblRandevular.getSelectedRow();
        if (seciliSatir < 0) {
            JOptionPane.showMessageDialog(this, "Lütfen tablodan bir randevu seçin.");
            return;
        }
        int randevuId = (int) randevuModel.getValueAt(seciliSatir, 0);
        String yeniDurum = (String) cmbDurum.getSelectedItem();
        String not = txtMuayeneNotu.getText();

        try {
            if (facade.randevuDurumVeNotGuncelle(aktifDoktor, randevuId, yeniDurum, not)) {
                txtMuayeneNotu.setText("");
                JOptionPane.showMessageDialog(this, "Randevu durumu ve muayene notu kaydedildi.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "İşlem Başarısız", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void calismaSaatleriniYukle() {
        saatModel.setRowCount(0);
        List<CalismaSaati> saatler = facade.calismaSaatleriniGetir(aktifDoktor.getDoktorId());
        for (CalismaSaati cs : saatler) {
            saatModel.addRow(new Object[]{cs.getSaatId(), cs.getGun(), cs.getBaslangicSaati(), cs.getBitisSaati()});
        }
    }

    private void calismaSaatiEkleAction() {
        try {
            String gun = (String) cmbGun.getSelectedItem();
            LocalTime baslangic = LocalTime.parse(txtBaslangic.getText().trim());
            LocalTime bitis = LocalTime.parse(txtBitis.getText().trim());

            if (facade.calismaSaatiEkle(aktifDoktor, aktifDoktor.getDoktorId(), gun, baslangic, bitis)) {
                calismaSaatleriniYukle();
                JOptionPane.showMessageDialog(this, "Çalışma saati eklendi.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Hata", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void calismaSaatiSilAction() {
        int seciliSatir = tblSaatler.getSelectedRow();
        if (seciliSatir < 0) {
            JOptionPane.showMessageDialog(this, "Lütfen tablodan silinecek çalışma saatini seçin.");
            return;
        }

        int saatId = (int) saatModel.getValueAt(seciliSatir, 0);
        String gun = saatModel.getValueAt(seciliSatir, 1).toString();
        String aralik = saatModel.getValueAt(seciliSatir, 2).toString() + " - " +
                saatModel.getValueAt(seciliSatir, 3).toString();

        int onay = JOptionPane.showConfirmDialog(
                this,
                gun + " (" + aralik + ") çalışma saatini silmek istediğinize emin misiniz?",
                "Çalışma Saati Silme Onayı",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (onay != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (facade.calismaSaatiSil(aktifDoktor, saatId)) {
                calismaSaatleriniYukle();
                JOptionPane.showMessageDialog(this, "Çalışma saati silindi.");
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