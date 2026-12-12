package pattern;

import dao.DatabaseConnection;
import model.Doktor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class IsmeGoreArama implements AramaStratejisi {

    @Override
    public List<Doktor> ara(String kriter) {
        List<Doktor> doktorlar = new ArrayList<>();
        String sql = "SELECT k.kullanici_id, k.ad, k.soyad, k.tc_no, k.telefon, k.email, k.sifre, " +
                "d.doktor_id, d.brans_id, d.poliklinik, b.brans_adi " +
                "FROM DOKTORLAR d " +
                "JOIN KULLANICILAR k ON d.kullanici_id = k.kullanici_id " +
                "JOIN BRANSLAR b ON d.brans_id = b.brans_id " +
                "WHERE LOWER(CONCAT(k.ad, ' ', k.soyad)) LIKE LOWER(?)";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, "%" + (kriter == null ? "" : kriter.trim()) + "%");
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        doktorlar.add(new Doktor(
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
            throw new RuntimeException("Isme gore doktor arama hatasi: " + e.getMessage(), e);
        }
        return doktorlar;
    }
}