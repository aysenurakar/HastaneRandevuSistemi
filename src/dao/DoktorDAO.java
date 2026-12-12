package dao;

import model.CalismaSaati;
import model.Doktor;

import java.sql.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class DoktorDAO {

    public List<Doktor> tumDoktorlariGetir() {
        List<Doktor> liste = new ArrayList<>();
        String sql = "SELECT k.kullanici_id, k.ad, k.soyad, k.tc_no, k.telefon, k.email, k.sifre, " +
                "d.doktor_id, d.brans_id, d.poliklinik, b.brans_adi " +
                "FROM DOKTORLAR d " +
                "JOIN KULLANICILAR k ON d.kullanici_id = k.kullanici_id " +
                "JOIN BRANSLAR b ON d.brans_id = b.brans_id " +
                "ORDER BY b.brans_adi, k.ad, k.soyad";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new Doktor(
                            rs.getInt("kullanici_id"),
                            rs.getString("ad"),
                            rs.getString("soyad"),
                            rs.getString("tc_no"),
                            rs.getString("telefon"),
                            rs.getString("email"),
                            rs.getString("sifre"),
                            rs.getInt("doktor_id"),
                            rs.getInt("brans_id"),
                            rs.getString("brans_adi"),
                            rs.getString("poliklinik")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Doktorlar listelenemedi: " + e.getMessage(), e);
        }
        return liste;
    }

    public List<Doktor> bransaGoreDoktorGetir(int bransId) {
        List<Doktor> liste = new ArrayList<>();
        String sql = "SELECT k.kullanici_id, k.ad, k.soyad, k.tc_no, k.telefon, k.email, k.sifre, " +
                "d.doktor_id, d.brans_id, d.poliklinik, b.brans_adi " +
                "FROM DOKTORLAR d " +
                "JOIN KULLANICILAR k ON d.kullanici_id = k.kullanici_id " +
                "JOIN BRANSLAR b ON d.brans_id = b.brans_id " +
                "WHERE d.brans_id = ? " +
                "ORDER BY k.ad, k.soyad";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, bransId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        liste.add(new Doktor(
                                rs.getInt("kullanici_id"),
                                rs.getString("ad"),
                                rs.getString("soyad"),
                                rs.getString("tc_no"),
                                rs.getString("telefon"),
                                rs.getString("email"),
                                rs.getString("sifre"),
                                rs.getInt("doktor_id"),
                                rs.getInt("brans_id"),
                                rs.getString("brans_adi"),
                                rs.getString("poliklinik")
                        ));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Bransa gore doktorlar getirilemedi: " + e.getMessage(), e);
        }
        return liste;
    }

    public int doktorKaydiEkle(int kullaniciId, int bransId, String poliklinik) {
        String sql = "INSERT INTO DOKTORLAR (kullanici_id, brans_id, poliklinik) VALUES (?, ?, ?)";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, kullaniciId);
                ps.setInt(2, bransId);
                ps.setString(3, poliklinik.trim());
                int etkilenen = ps.executeUpdate();
                if (etkilenen > 0) {
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            return keys.getInt(1);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Doktor kaydi olusturulamadi: " + e.getMessage(), e);
        }
        return -1;
    }

    public boolean calismaSaatiEkle(int doktorId, String gun, LocalTime baslangic, LocalTime bitis) {
        String sql = "INSERT INTO CALISMA_SAATLERI (doktor_id, gun, baslangic_saati, bitis_saati) VALUES (?, ?, ?, ?)";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, doktorId);
                ps.setString(2, gun.trim());
                ps.setTime(3, Time.valueOf(baslangic));
                ps.setTime(4, Time.valueOf(bitis));
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Calisma saati eklenemedi: " + e.getMessage(), e);
        }
    }

    public List<CalismaSaati> calismaSaatleriniGetir(int doktorId) {
        List<CalismaSaati> liste = new ArrayList<>();
        String sql = "SELECT saat_id, doktor_id, gun, baslangic_saati, bitis_saati " +
                "FROM CALISMA_SAATLERI WHERE doktor_id = ? ORDER BY saat_id";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, doktorId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        liste.add(new CalismaSaati(
                                rs.getInt("saat_id"),
                                rs.getInt("doktor_id"),
                                rs.getString("gun"),
                                rs.getTime("baslangic_saati").toLocalTime(),
                                rs.getTime("bitis_saati").toLocalTime()
                        ));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Calisma saatleri getirilemedi: " + e.getMessage(), e);
        }
        return liste;
    }
    public boolean calismaSaatiSil(int saatId) {
        String sql = "DELETE FROM CALISMA_SAATLERI WHERE saat_id = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, saatId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Calisma saati silinemedi: " + e.getMessage(), e);
        }
    }
}