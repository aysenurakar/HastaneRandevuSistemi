package ui;

import model.Doktor;
import model.Hasta;
import model.Kullanici;
import model.Personel;
import service.RandevuFacade;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class GirisEkrani extends JFrame {
    private final RandevuFacade facade = new RandevuFacade();
    private final JTextField txtEmail = new JTextField(20);
    private final JPasswordField txtSifre = new JPasswordField(20);

    public GirisEkrani() {
        setTitle("Hastane Randevu Yönetim Sistemi - Giriş");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(440, 310);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel anaPanel = new JPanel(new BorderLayout(10, 10));
        anaPanel.setBorder(new EmptyBorder(20, 24, 20, 24));
        anaPanel.setBackground(new Color(245, 248, 252));

        JLabel lblBaslik = new JLabel("Hastane Randevu Sistemi", SwingConstants.CENTER);
        lblBaslik.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblBaslik.setForeground(new Color(25, 65, 115));
        anaPanel.add(lblBaslik, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 224, 235)),
                new EmptyBorder(16, 16, 16, 16)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.2;
        formPanel.add(new JLabel("E-posta:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.8;
        txtEmail.setText("hasta@test.com");
        formPanel.add(txtEmail, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.2;
        formPanel.add(new JLabel("Şifre:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.8;
        txtSifre.setText("1234");
        formPanel.add(txtSifre, gbc);

        JButton btnGiris = new JButton("Giriş Yap");
        btnGiris.setBackground(new Color(33, 102, 172));
        btnGiris.setForeground(Color.WHITE);
        btnGiris.setFocusPainted(false);
        btnGiris.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnGiris.addActionListener(e -> girisIslemi());

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(12, 6, 4, 6);
        formPanel.add(btnGiris, gbc);

        anaPanel.add(formPanel, BorderLayout.CENTER);

        JLabel lblBilgi = new JLabel(
                "<html><center><small>Test: hasta@test.com | doktor1@test.com | personel@test.com (Şifre: 1234)</small></center></html>",
                SwingConstants.CENTER
        );
        lblBilgi.setForeground(new Color(90, 100, 115));
        anaPanel.add(lblBilgi, BorderLayout.SOUTH);

        setContentPane(anaPanel);
        getRootPane().setDefaultButton(btnGiris);
    }

    private void girisIslemi() {
        String email = txtEmail.getText();
        String sifre = new String(txtSifre.getPassword());

        try {
            Kullanici kullanici = facade.girisYap(email, sifre);
            if (kullanici == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "E-posta veya şifre hatalı!",
                        "Giriş Başarısız",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            JFrame sonrakiEkran;
            if (kullanici instanceof Hasta hasta) {
                sonrakiEkran = new HastaPaneli(hasta, facade);
            } else if (kullanici instanceof Doktor doktor) {
                sonrakiEkran = new DoktorPaneli(doktor, facade);
            } else if (kullanici instanceof Personel personel) {
                sonrakiEkran = new PersonelPaneli(personel, facade);
            } else {
                JOptionPane.showMessageDialog(this, "Tanımsız kullanıcı rolü: " + kullanici.getRol());
                return;
            }

            sonrakiEkran.setVisible(true);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Hata",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}