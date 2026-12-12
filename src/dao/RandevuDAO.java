package dao;

import model.Randevu;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class RandevuDAO {

    public boolean cakismaVarMi(int doktorId, LocalDate tarih, LocalTime saat, Integer haricRandevuId) {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM RANDEVULAR " +
                        "WHERE doktor_id = ? AND tarih = ? AND saat = ? AND durum = 'Planlandı'"
        );
        if (haricRandevuId != null) {
            sql.append(" AND randevu_id <> ?");
        }

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                ps.setInt(1, doktorId);
                ps.setDate(2, Date.valueOf(tarih));
                ps.setTime(3, Time.valueOf(saat));
                if (haricRandevuId != null) {
                    ps.setInt(4, haricRandevuId);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1) > 0;
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Randevu cakisma kontrolu yapilamadi: " + e.getMessage(), e);
        }
        return false;
    }

    public int randevuOlustur(Randevu randevu) {
        String sql = "INSERT INTO RANDEVULAR (hasta_id, doktor_id, tarih, saat, durum, muayene_notu) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, randevu.getHastaId());
                ps.setInt(2, randevu.getDoktorId());
                ps.setDate(3, Date.valueOf(randevu.getTarih()));
                ps.setTime(4, Time.valueOf(randevu.getSaat()));
                ps.setString(5, randevu.getDurum() != null ? randevu.getDurum() : "Planlandı");
                ps.setString(6, randevu.getMuayeneNotu());

                int etkilenen = ps.executeUpdate();
                if (etkilenen > 0) {
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            int id = keys.getInt(1);
                            randevu.setRandevuId(id);
                            return id;
                        }
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Randevu kaydedilemedi: " + e.getMessage(), e);
        }
        return -1;
    }

    public boolean randevuGuncelle(Randevu randevu) {
        String sql = "UPDATE RANDEVULAR SET tarih = ?, saat = ?, durum = ?, muayene_notu = ? " +
                "WHERE randevu_id = ?";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDate(1, Date.valueOf(randevu.getTarih()));
                ps.setTime(2, Time.valueOf(randevu.getSaat()));
                ps.setString(3, randevu.getDurum());
                ps.setString(4, randevu.getMuayeneNotu());
                ps.setInt(5, randevu.getRandevuId());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Randevu guncellenemedi: " + e.getMessage(), e);
        }
    }

    public boolean randevuSil(int randevuId) {
        String sql = "DELETE FROM RANDEVULAR WHERE randevu_id = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, randevuId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Randevu silinemedi: " + e.getMessage(), e);
        }
    }

    public Randevu randevuGetirById(int randevuId) {
        String sql = temelSelectSql() + " WHERE r.randevu_id = ?";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, randevuId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return randevuOlustur(rs);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Randevu getirilemedi: " + e.getMessage(), e);
        }
        return null;
    }

    public List<Randevu> hastaninRandevulari(int hastaId) {
        List<Randevu> liste = new ArrayList<>();
        String sql = temelSelectSql() + " WHERE r.hasta_id = ? ORDER BY r.tarih DESC, r.saat DESC";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, hastaId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        liste.add(randevuOlustur(rs));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Hasta randevulari listelenemedi: " + e.getMessage(), e);
        }
        return liste;
    }

    public List<Randevu> doktorunRandevulari(int doktorId) {
        List<Randevu> liste = new ArrayList<>();
        String sql = temelSelectSql() + " WHERE r.doktor_id = ? ORDER BY r.tarih ASC, r.saat ASC";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, doktorId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        liste.add(randevuOlustur(rs));
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Doktor randevulari listelenemedi: " + e.getMessage(), e);
        }
        return liste;
    }

    public List<Randevu> tumRandevulariGetir() {
        List<Randevu> liste = new ArrayList<>();
        String sql = temelSelectSql() + " ORDER BY r.tarih DESC, r.saat DESC";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(randevuOlustur(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Randevular listelenemedi: " + e.getMessage(), e);
        }
        return liste;
    }

    private String temelSelectSql() {
        return "SELECT r.randevu_id, r.hasta_id, r.doktor_id, r.tarih, r.saat, r.durum, r.muayene_notu, " +
                "CONCAT(hk.ad, ' ', hk.soyad) AS hasta_ad_soyad, " +
                "CONCAT('Dr. ', dk.ad, ' ', dk.soyad) AS doktor_ad_soyad, " +
                "b.brans_adi " +
                "FROM RANDEVULAR r " +
                "JOIN KULLANICILAR hk ON r.hasta_id = hk.kullanici_id " +
                "JOIN DOKTORLAR d ON r.doktor_id = d.doktor_id " +
                "JOIN KULLANICILAR dk ON d.kullanici_id = dk.kullanici_id " +
                "JOIN BRANSLAR b ON d.brans_id = b.brans_id";
    }

    private Randevu randevuOlustur(ResultSet rs) throws SQLException {
        Randevu r = new Randevu(
                rs.getInt("randevu_id"),
                rs.getInt("hasta_id"),
                rs.getInt("doktor_id"),
                rs.getDate("tarih").toLocalDate(),
                rs.getTime("saat").toLocalTime(),
                rs.getString("durum"),
                rs.getString("muayene_notu")
        );
        r.setHastaAdSoyad(rs.getString("hasta_ad_soyad"));
        r.setDoktorAdSoyad(rs.getString("doktor_ad_soyad"));
        r.setBransAdi(rs.getString("brans_adi"));
        return r;
    }
}