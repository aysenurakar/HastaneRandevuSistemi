package dao;

import model.Doktor;
import model.Hasta;
import model.Kullanici;
import model.Personel;
import pattern.KullaniciFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KullaniciDAO {

    public Kullanici girisYap(String email, String sifre) {
        String sql = "SELECT k.*, d.doktor_id, d.brans_id, d.poliklinik, b.brans_adi " +
                "FROM KULLANICILAR k " +
                "LEFT JOIN DOKTORLAR d ON k.kullanici_id = d.kullanici_id " +
                "LEFT JOIN BRANSLAR b ON d.brans_id = b.brans_id " +
                "WHERE LOWER(k.email) = LOWER(?) AND k.sifre = ?";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, email.trim());
                ps.setString(2, sifre);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return kullaniciOlusturResultSetten(rs);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Giris sirasinda veritabani hatasi: " + e.getMessage(), e);
        }
        return null;
    }

    public int kullaniciEkle(Kullanici kullanici, String rol) {
        String sql = "INSERT INTO KULLANICILAR (ad, soyad, tc_no, email, telefon, sifre, rol) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, kullanici.getAd().trim());
                ps.setString(2, kullanici.getSoyad().trim());
                ps.setString(3, kullanici.getTcNo().trim());
                ps.setString(4, kullanici.getEmail().trim());
                ps.setString(5, kullanici.getTelefon().trim());
                ps.setString(6, kullanici.getSifre());
                ps.setString(7, rol.toUpperCase());

                int etkilenen = ps.executeUpdate();
                if (etkilenen > 0) {
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            int id = keys.getInt(1);
                            kullanici.setId(id);
                            return id;
                        }
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Kullanici eklenemedi: " + e.getMessage(), e);
        }
        return -1;
    }

    public boolean profilGuncelle(int kullaniciId, String ad, String soyad, String telefon, String email) {
        String sql = "UPDATE KULLANICILAR SET ad = ?, soyad = ?, telefon = ?, email = ? WHERE kullanici_id = ?";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, ad.trim());
                ps.setString(2, soyad.trim());
                ps.setString(3, telefon.trim());
                ps.setString(4, email.trim());
                ps.setInt(5, kullaniciId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Profil guncellenemedi: " + e.getMessage(), e);
        }
    }

    public boolean hastaProfilGuncelle(int kullaniciId, String ad, String soyad, String telefon, String email,
                                       int yas, double kilo, String kanGrubu) {
        String sql = "UPDATE KULLANICILAR SET ad = ?, soyad = ?, telefon = ?, email = ?, " +
                "yas = ?, kilo = ?, kan_grubu = ? WHERE kullanici_id = ?";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, ad.trim());
                ps.setString(2, soyad.trim());
                ps.setString(3, telefon.trim());
                ps.setString(4, email.trim());
                ps.setInt(5, yas);
                ps.setDouble(6, kilo);
                ps.setString(7, kanGrubu);
                ps.setInt(8, kullaniciId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Hasta profili guncellenemedi: " + e.getMessage(), e);
        }
    }

    public List<Hasta> hastalariListele() {
        List<Hasta> hastalar = new ArrayList<>();
        String sql = "SELECT * FROM KULLANICILAR WHERE UPPER(rol) = 'HASTA' ORDER BY ad, soyad";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Hasta hasta = new Hasta(
                            rs.getInt("kullanici_id"),
                            rs.getString("ad"),
                            rs.getString("soyad"),
                            rs.getString("tc_no"),
                            rs.getString("telefon"),
                            rs.getString("email"),
                            rs.getString("sifre"),
                            rs.getInt("yas"),
                            rs.getDouble("kilo"),
                            rs.getString("kan_grubu")
                    );
                    hastalar.add(hasta);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Hastalar listelenemedi: " + e.getMessage(), e);
        }
        return hastalar;
    }

    public Kullanici kullaniciGetirById(int kullaniciId) {
        String sql = "SELECT k.*, d.doktor_id, d.brans_id, d.poliklinik, b.brans_adi " +
                "FROM KULLANICILAR k " +
                "LEFT JOIN DOKTORLAR d ON k.kullanici_id = d.kullanici_id " +
                "LEFT JOIN BRANSLAR b ON d.brans_id = b.brans_id " +
                "WHERE k.kullanici_id = ?";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, kullaniciId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return kullaniciOlusturResultSetten(rs);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Kullanici bilgisi alinamadi: " + e.getMessage(), e);
        }
        return null;
    }

    public boolean kullaniciSil(int kullaniciId) {
        String sql = "DELETE FROM KULLANICILAR WHERE kullanici_id = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, kullaniciId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Kullanici kaydi silinemedi: " + e.getMessage(), e);
        }
    }

    private Kullanici kullaniciOlusturResultSetten(ResultSet rs) throws SQLException {
        String rol = rs.getString("rol");
        Kullanici k = KullaniciFactory.kullaniciOlustur(rol);
        k.setId(rs.getInt("kullanici_id"));
        k.setAd(rs.getString("ad"));
        k.setSoyad(rs.getString("soyad"));
        k.setTcNo(rs.getString("tc_no"));
        k.setTelefon(rs.getString("telefon"));
        k.setEmail(rs.getString("email"));
        k.setSifre(rs.getString("sifre"));

        if (k instanceof Doktor doktor) {
            doktor.setDoktorId(rs.getInt("doktor_id"));
            doktor.setBransId(rs.getInt("brans_id"));
            doktor.setBransAdi(rs.getString("brans_adi"));
            doktor.setPoliklinik(rs.getString("poliklinik"));
        } else if (k instanceof Hasta hasta) {
            hasta.setYas(rs.getInt("yas"));
            hasta.setKilo(rs.getDouble("kilo"));
            hasta.setKanGrubu(rs.getString("kan_grubu"));
        } else if (k instanceof Personel) {
            // Ek alan gerekirse buraya eklenir
        }
        return k;
    }
}