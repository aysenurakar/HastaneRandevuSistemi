package ui;

import model.Brans;
import model.Doktor;
import model.Hasta;
import model.Randevu;
import pattern.AramaStratejisi;
import pattern.BransaGoreArama;
import pattern.IsmeGoreArama;
import pattern.RandevuObserver;
import pattern.RandevuYoneticisi;
import service.RandevuFacade;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class HastaPaneli extends JFrame implements RandevuObserver {
    private final Hasta aktifHasta;
    private final RandevuFacade facade;

    private final JComboBox<Brans> cmbBrans = new JComboBox<>();
    private final JComboBox<Doktor> cmbDoktor = new JComboBox<>();
    private final JTextField txtTarih = new JTextField(10);
    private final JComboBox<LocalTime> cmbSaat = new JComboBox<>();

    private final JComboBox<String> cmbAramaTipi = new JComboBox<>(new String[]{"Branşa Göre", "İsme Göre"});
    private final JTextField txtAramaKriter = new JTextField(14);
    private final DefaultTableModel doktorTabloModel = new DefaultTableModel(
            new Object[]{"Doktor ID", "Ad Soyad", "Branş", "Poliklinik"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblDoktorlar = new JTable(doktorTabloModel);

    private final DefaultTableModel mevcutRandevuTabloModel = new DefaultTableModel(
            new Object[]{"Randevu ID", "Branş", "Doktor", "Tarih", "Saat", "Durum", "Muayene Notu"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblMevcutRandevular = new JTable(mevcutRandevuTabloModel);

    private final DefaultTableModel gecmisRandevuTabloModel = new DefaultTableModel(
            new Object[]{"Randevu ID", "Branş", "Doktor", "Tarih", "Saat", "Durum", "Muayene Notu"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblGecmisRandevular = new JTable(gecmisRandevuTabloModel);

    private final JTextField txtAd = new JTextField(14);
    private final JTextField txtSoyad = new JTextField(14);
    private final JTextField txtTelefon = new JTextField(14);
    private final JTextField txtEmail = new JTextField(18);
    private final JTextField txtYas = new JTextField(6);
    private final JTextField txtKilo = new JTextField(8);
    private final JComboBox<String> cmbKanGrubu = new JComboBox<>(new String[]{
            "A+", "A-", "B+", "B-", "AB+", "AB-", "0+", "0-"
    });
    private final JLabel lblBildirim = new JLabel("Son durum: Hazır");

    public HastaPaneli(Hasta hasta, RandevuFacade facade) {
        this.aktifHasta = hasta;
        this.facade = facade;

        setTitle("Hasta Paneli - " + hasta.getAd() + " " + hasta.getSoyad());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 680);
        setLocationRelativeTo(null);

        RandevuYoneticisi.getInstance().ekle(this);

        JPanel ustPanel = new JPanel(new BorderLayout());
        ustPanel.setBorder(new EmptyBorder(10, 14, 10, 14));
        ustPanel.setBackground(new Color(25, 65, 115));

        JLabel lblHosgeldin = new JLabel("Hoş geldiniz, " + hasta.getAd() + " " + hasta.getSoyad() + " (Rol: HASTA)");
        lblHosgeldin.setForeground(Color.WHITE);
        lblHosgeldin.setFont(new Font("SansSerif", Font.BOLD, 14));
        ustPanel.add(lblHosgeldin, BorderLayout.WEST);

        JButton btnCikis = new JButton("Çıkış Yap");
        btnCikis.addActionListener(e -> cikisYap());
        ustPanel.add(btnCikis, BorderLayout.EAST);

        JTabbedPane sekmeler = new JTabbedPane();
        sekmeler.addTab("Randevu Al & Randevularım", randevuSekmesiOlustur());
        sekmeler.addTab("Doktor Arama", doktorAramaSekmesiOlustur());
        sekmeler.addTab("Profil Bilgilerim", profilSekmesiOlustur());

        JPanel altPanel = new JPanel(new BorderLayout());
        altPanel.setBorder(new EmptyBorder(6, 14, 6, 14));
        altPanel.add(lblBildirim, BorderLayout.WEST);

        setLayout(new BorderLayout());
        add(ustPanel, BorderLayout.NORTH);
        add(sekmeler, BorderLayout.CENTER);
        add(altPanel, BorderLayout.SOUTH);

        verileriYukle();
    }

    private JPanel randevuSekmesiOlustur() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel formPanel = new JPanel(new GridLayout(2, 1, 4, 6));
        formPanel.setBorder(BorderFactory.createTitledBorder("Yeni Randevu Oluştur (20 dk Dilimler)"));

        txtTarih.setText(LocalDate.now().toString());

        JButton btnSaatGetir = new JButton("Uygun Saatleri Getir");
        JButton btnRandevuAl = new JButton("Randevu Oluştur");

        cmbBrans.addActionListener(e -> bransSecilinceDoktorlariYukle());
        btnSaatGetir.addActionListener(e -> musaitSaatleriYukle());
        btnRandevuAl.addActionListener(e -> randevuOlusturAction());

        JPanel satir1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        satir1.add(new JLabel("Branş:"));
        satir1.add(cmbBrans);
        satir1.add(new JLabel("Doktor:"));
        satir1.add(cmbDoktor);
        satir1.add(new JLabel("Tarih (YYYY-AA-GG):"));
        satir1.add(txtTarih);
        satir1.add(btnSaatGetir);

        JPanel satir2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        satir2.add(new JLabel("Uygun Saat:"));
        satir2.add(cmbSaat);
        satir2.add(btnRandevuAl);

        formPanel.add(satir1);
        formPanel.add(satir2);

        JPanel mevcutPanel = new JPanel(new BorderLayout(6, 6));
        mevcutPanel.setBorder(BorderFactory.createTitledBorder("Mevcut Randevularım"));
        mevcutPanel.add(new JScrollPane(tblMevcutRandevular), BorderLayout.CENTER);

        JPanel aksiyonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnYenile = new JButton("Listeleri Yenile");
        JButton btnSaatGuncelle = new JButton("Seçili Randevu Saatini Güncelle");
        JButton btnIptal = new JButton("Seçili Randevuyu İptal Et");

        btnYenile.addActionListener(e -> randevularimiYukle());
        btnSaatGuncelle.addActionListener(e -> randevuSaatGuncelleAction());
        btnIptal.addActionListener(e -> randevuIptalAction());

        aksiyonPanel.add(btnYenile);
        aksiyonPanel.add(btnSaatGuncelle);
        aksiyonPanel.add(btnIptal);
        mevcutPanel.add(aksiyonPanel, BorderLayout.SOUTH);

        JPanel gecmisPanel = new JPanel(new BorderLayout(6, 6));
        gecmisPanel.setBorder(BorderFactory.createTitledBorder("Geçmiş Randevularım"));
        gecmisPanel.add(new JScrollPane(tblGecmisRandevular), BorderLayout.CENTER);

        JSplitPane tablolarBolumu = new JSplitPane(JSplitPane.VERTICAL_SPLIT, mevcutPanel, gecmisPanel);
        tablolarBolumu.setResizeWeight(0.55);

        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(tablolarBolumu, BorderLayout.CENTER);
        return panel;
    }

    private JPanel doktorAramaSekmesiOlustur() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel ustArama = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        JButton btnAra = new JButton("Ara");
        JButton btnTumunuGoster = new JButton("Tüm Doktorları Listele");

        btnAra.addActionListener(e -> doktorAraAction());
        btnTumunuGoster.addActionListener(e -> doktorTablosunuDoldur(facade.tumDoktorlariGetir()));

        ustArama.add(new JLabel("Arama Kriteri:"));
        ustArama.add(cmbAramaTipi);
        ustArama.add(txtAramaKriter);
        ustArama.add(btnAra);
        ustArama.add(btnTumunuGoster);

        panel.add(ustArama, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblDoktorlar), BorderLayout.CENTER);
        return panel;
    }

    private JPanel profilSekmesiOlustur() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        profilAlanlariniDoldur();

        JButton btnKaydet = new JButton("Profili Güncelle");
        btnKaydet.addActionListener(e -> profilGuncelleAction());

        int satir = 0;
        gbc.gridx = 0; gbc.gridy = satir; panel.add(new JLabel("Ad:"), gbc);
        gbc.gridx = 1; panel.add(txtAd, gbc); satir++;

        gbc.gridx = 0; gbc.gridy = satir; panel.add(new JLabel("Soyad:"), gbc);
        gbc.gridx = 1; panel.add(txtSoyad, gbc); satir++;

        gbc.gridx = 0; gbc.gridy = satir; panel.add(new JLabel("Telefon:"), gbc);
        gbc.gridx = 1; panel.add(txtTelefon, gbc); satir++;

        gbc.gridx = 0; gbc.gridy = satir; panel.add(new JLabel("E-posta:"), gbc);
        gbc.gridx = 1; panel.add(txtEmail, gbc); satir++;

        gbc.gridx = 0; gbc.gridy = satir; panel.add(new JLabel("Yaş:"), gbc);
        gbc.gridx = 1; panel.add(txtYas, gbc); satir++;

        gbc.gridx = 0; gbc.gridy = satir; panel.add(new JLabel("Kilo (kg):"), gbc);
        gbc.gridx = 1; panel.add(txtKilo, gbc); satir++;

        gbc.gridx = 0; gbc.gridy = satir; panel.add(new JLabel("Kan Grubu:"), gbc);
        gbc.gridx = 1; panel.add(cmbKanGrubu, gbc); satir++;

        gbc.gridx = 1; gbc.gridy = satir; panel.add(btnKaydet, gbc);
        return panel;
    }

    private void profilAlanlariniDoldur() {
        txtAd.setText(aktifHasta.getAd());
        txtSoyad.setText(aktifHasta.getSoyad());
        txtTelefon.setText(aktifHasta.getTelefon());
        txtEmail.setText(aktifHasta.getEmail());
        txtYas.setText(aktifHasta.getYas() > 0 ? String.valueOf(aktifHasta.getYas()) : "");
        txtKilo.setText(aktifHasta.getKilo() > 0 ? String.valueOf(aktifHasta.getKilo()) : "");
        if (aktifHasta.getKanGrubu() != null && !aktifHasta.getKanGrubu().isBlank()) {
            cmbKanGrubu.setSelectedItem(aktifHasta.getKanGrubu());
        } else {
            cmbKanGrubu.setSelectedIndex(0);
        }
    }

    private void verileriYukle() {
        cmbBrans.removeAllItems();
        for (Brans b : facade.tumBranslariGetir()) {
            cmbBrans.addItem(b);
        }
        bransSecilinceDoktorlariYukle();
        randevularimiYukle();
    }

    private void bransSecilinceDoktorlariYukle() {
        cmbDoktor.removeAllItems();
        cmbSaat.removeAllItems();
        Brans seciliBrans = (Brans) cmbBrans.getSelectedItem();
        if (seciliBrans == null) {
            return;
        }
        for (Doktor d : facade.tumDoktorlariGetir()) {
            if (d.getBransId() == seciliBrans.getBransId()) {
                cmbDoktor.addItem(d);
            }
        }
    }

    private void musaitSaatleriYukle() {
        cmbSaat.removeAllItems();
        Doktor seciliDoktor = (Doktor) cmbDoktor.getSelectedItem();
        if (seciliDoktor == null) {
            JOptionPane.showMessageDialog(this, "Lütfen önce bir doktor seçin.");
            return;
        }
        try {
            LocalDate tarih = LocalDate.parse(txtTarih.getText().trim());
            LocalDate bugun = LocalDate.now();
            LocalDate sonTarih = bugun.plusMonths(1);

            if (tarih.isAfter(sonTarih)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Randevular en fazla 1 ay sonrasına kadar alınabilir (" + bugun + " - " + sonTarih + ").",
                        "Tarih Sınırı",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            List<LocalTime> saatler = facade.musaitSaatleriGetir(seciliDoktor.getDoktorId(), tarih);
            for (LocalTime saat : saatler) {
                cmbSaat.addItem(saat);
            }
            if (saatler.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Seçilen tarih ve doktor için uygun randevu saati bulunamadı.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Geçerli bir tarih girin (Örn: 2026-12-10).", "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void randevuOlusturAction() {
        Doktor seciliDoktor = (Doktor) cmbDoktor.getSelectedItem();
        LocalTime seciliSaat = (LocalTime) cmbSaat.getSelectedItem();
        if (seciliDoktor == null || seciliSaat == null) {
            JOptionPane.showMessageDialog(this, "Lütfen doktor, tarih ve uygun bir saat seçin.");
            return;
        }
        try {
            LocalDate tarih = LocalDate.parse(txtTarih.getText().trim());
            boolean basarili = facade.randevuOlustur(aktifHasta, aktifHasta.getId(), seciliDoktor.getDoktorId(), tarih, seciliSaat);
            if (basarili) {
                JOptionPane.showMessageDialog(this, "Randevunuz başarıyla oluşturuldu.");
                musaitSaatleriYukle();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Randevu Oluşturulamadı", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void randevuSaatGuncelleAction() {
        int seciliSatir = tblMevcutRandevular.getSelectedRow();
        if (seciliSatir < 0) {
            JOptionPane.showMessageDialog(this, "Lütfen 'Mevcut Randevularım' tablosundan güncellenecek randevuyu seçin.");
            return;
        }

        int randevuId = (int) mevcutRandevuTabloModel.getValueAt(seciliSatir, 0);
        String mevcutTarihStr = mevcutRandevuTabloModel.getValueAt(seciliSatir, 3).toString();
        String mevcutSaatStr = mevcutRandevuTabloModel.getValueAt(seciliSatir, 4).toString();
        String mevcutDurum = mevcutRandevuTabloModel.getValueAt(seciliSatir, 5).toString();

        if (!"Planlandı".equalsIgnoreCase(mevcutDurum)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Yalnızca 'Planlandı' durumundaki randevuların saati güncellenebilir.",
                    "Uyarı",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Randevu seciliRandevu = null;
        for (Randevu r : facade.kullanicininRandevulari(aktifHasta)) {
            if (r.getRandevuId() == randevuId) {
                seciliRandevu = r;
                break;
            }
        }
        if (seciliRandevu == null) {
            JOptionPane.showMessageDialog(this, "Seçili randevu bilgisi bulunamadı.");
            return;
        }

        JDialog dialog = new JDialog(this, "Randevu Saatini Güncelle (#" + randevuId + ")", true);
        dialog.setSize(420, 210);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtYeniTarih = new JTextField(mevcutTarihStr, 12);
        JButton btnSaatleriYukle = new JButton("Uygun Saatleri Getir");
        JComboBox<LocalTime> cmbYeniSaat = new JComboBox<>();
        JButton btnKaydet = new JButton("Yeni Saati Kaydet");
        JButton btnVazgec = new JButton("Vazgeç");

        final int doktorId = seciliRandevu.getDoktorId();
        final LocalDate ilkTarih = seciliRandevu.getTarih();
        final LocalTime ilkSaat = seciliRandevu.getSaat();

        Runnable saatleriDoldur = () -> {
            cmbYeniSaat.removeAllItems();
            try {
                LocalDate tarih = LocalDate.parse(txtYeniTarih.getText().trim());
                List<LocalTime> musaitler = facade.musaitSaatleriGetir(doktorId, tarih);
                if (tarih.equals(ilkTarih) && !musaitler.contains(ilkSaat)) {
                    musaitler.add(0, ilkSaat);
                }
                for (LocalTime s : musaitler) {
                    cmbYeniSaat.addItem(s);
                }
                if (musaitler.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Bu tarih için uygun saat bulunamadı.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Geçerli tarih girin (YYYY-AA-GG).", "Hata", JOptionPane.ERROR_MESSAGE);
            }
        };

        saatleriDoldur.run();
        btnSaatleriYukle.addActionListener(e -> saatleriDoldur.run());

        btnKaydet.addActionListener(e -> {
            LocalTime secilenSaat = (LocalTime) cmbYeniSaat.getSelectedItem();
            if (secilenSaat == null) {
                JOptionPane.showMessageDialog(dialog, "Lütfen listeden yeni bir saat seçin.");
                return;
            }
            try {
                LocalDate yeniTarih = LocalDate.parse(txtYeniTarih.getText().trim());
                if (facade.randevuSaatGuncelle(aktifHasta, randevuId, yeniTarih, secilenSaat)) {
                    JOptionPane.showMessageDialog(this, "Randevu saati " + secilenSaat + " olarak güncellendi.");
                    dialog.dispose();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Güncelleme Başarısız", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnVazgec.addActionListener(e -> dialog.dispose());

        gbc.gridx = 0; gbc.gridy = 0;
        dialog.add(new JLabel("Mevcut Saat: " + mevcutSaatStr), gbc);
        gbc.gridx = 1;
        dialog.add(new JLabel("Yeni Tarih:"), gbc);
        gbc.gridx = 2;
        dialog.add(txtYeniTarih, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 3;
        dialog.add(btnSaatleriYukle, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1;
        dialog.add(new JLabel("Uygun Saat Seç:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.gridwidth = 2;
        dialog.add(cmbYeniSaat, gbc);

        JPanel butonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        butonPanel.add(btnVazgec);
        butonPanel.add(btnKaydet);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 3;
        dialog.add(butonPanel, gbc);

        dialog.setVisible(true);
    }

    private void randevuIptalAction() {
        int seciliSatir = tblMevcutRandevular.getSelectedRow();
        if (seciliSatir < 0) {
            JOptionPane.showMessageDialog(this, "Lütfen 'Mevcut Randevularım' tablosundan iptal edilecek randevuyu seçin.");
            return;
        }
        int randevuId = (int) mevcutRandevuTabloModel.getValueAt(seciliSatir, 0);
        try {
            if (facade.randevuIptalEt(aktifHasta, randevuId)) {
                JOptionPane.showMessageDialog(this, "Randevu iptal edildi.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "İptal Edilemedi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void doktorAraAction() {
        String kriter = txtAramaKriter.getText().trim();
        boolean bransaGoreMi = "Branşa Göre".equals(cmbAramaTipi.getSelectedItem());
        AramaStratejisi strateji = bransaGoreMi ? new BransaGoreArama() : new IsmeGoreArama();

        List<Doktor> bulunanlar = facade.doktorAra(kriter, strateji);
        doktorTablosunuDoldur(bulunanlar);

        if (bulunanlar.isEmpty()) {
            String mesaj = bransaGoreMi
                    ? "Girilen branş hastanemizde yer almamaktadır."
                    : "Aradığınız kriterlere uygun doktor kaydı bulunamamıştır.";
            JOptionPane.showMessageDialog(this, mesaj, "Bilgilendirme", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void doktorTablosunuDoldur(List<Doktor> doktorlar) {
        doktorTabloModel.setRowCount(0);
        for (Doktor d : doktorlar) {
            doktorTabloModel.addRow(new Object[]{
                    d.getDoktorId(),
                    d.getAd() + " " + d.getSoyad(),
                    d.getBransAdi(),
                    d.getPoliklinik()
            });
        }
    }

    private boolean mevcutRandevuMu(Randevu r) {
        if (!"Planlandı".equalsIgnoreCase(r.getDurum())) {
            return false;
        }
        LocalDate bugun = LocalDate.now();
        if (r.getTarih().isAfter(bugun)) {
            return true;
        }
        if (r.getTarih().isEqual(bugun) && r.getSaat() != null) {
            return !r.getSaat().isBefore(LocalTime.now());
        }
        return false;
    }

    private void randevularimiYukle() {
        mevcutRandevuTabloModel.setRowCount(0);
        gecmisRandevuTabloModel.setRowCount(0);

        for (Randevu r : facade.kullanicininRandevulari(aktifHasta)) {
            Object[] satir = new Object[]{
                    r.getRandevuId(),
                    r.getBransAdi(),
                    r.getDoktorAdSoyad(),
                    r.getTarih(),
                    r.getSaat(),
                    r.getDurum(),
                    r.getMuayeneNotu() != null ? r.getMuayeneNotu() : ""
            };

            if (mevcutRandevuMu(r)) {
                mevcutRandevuTabloModel.addRow(satir);
            } else {
                gecmisRandevuTabloModel.addRow(satir);
            }
        }
    }

    private void profilGuncelleAction() {
        try {
            int yas = Integer.parseInt(txtYas.getText().trim());
            double kilo = Double.parseDouble(txtKilo.getText().trim().replace(',', '.'));
            String kanGrubu = (String) cmbKanGrubu.getSelectedItem();

            if (facade.hastaProfilGuncelle(
                    aktifHasta,
                    txtAd.getText(),
                    txtSoyad.getText(),
                    txtTelefon.getText(),
                    txtEmail.getText(),
                    yas,
                    kilo,
                    kanGrubu
            )) {
                setTitle("Hasta Paneli - " + aktifHasta.getAd() + " " + aktifHasta.getSoyad());
                profilAlanlariniDoldur();
                JOptionPane.showMessageDialog(this, "Profil bilgileriniz güncellendi.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Lütfen yaş ve kilo alanlarına geçerli sayısal değerler girin.",
                    "Geçersiz Değer",
                    JOptionPane.WARNING_MESSAGE
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Güncelleme Hatası", JOptionPane.WARNING_MESSAGE);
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
            randevularimiYukle();
            lblBildirim.setText("Son güncelleme: Randevu #" + randevu.getRandevuId() + " (" + randevu.getDurum() + ")");
        });
    }
}