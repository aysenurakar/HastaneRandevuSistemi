package dao;

import model.Brans;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BransDAO {

    public List<Brans> tumBranslariGetir() {
        List<Brans> liste = new ArrayList<>();
        String sql = "SELECT brans_id, brans_adi FROM BRANSLAR ORDER BY brans_adi";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new Brans(rs.getInt("brans_id"), rs.getString("brans_adi")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Branslar listelenemedi: " + e.getMessage(), e);
        }
        return liste;
    }

    public boolean bransEkle(String bransAdi) {
        String sql = "INSERT INTO BRANSLAR (brans_adi) VALUES (?)";
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, bransAdi.trim());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Brans eklenemedi: " + e.getMessage(), e);
        }
    }
}
