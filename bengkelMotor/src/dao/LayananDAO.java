package bengkelMotor.src.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import bengkelMotor.src.koneksi.Koneksi;
import bengkelMotor.src.model.Layanan;

public class LayananDAO {
    public static void insert(Layanan layanan) {
        String sql = "INSERT INTO layanan (nama_layanan, deskripsi, harga_layanan) VALUES (?, ?, ?)";
        try (Connection conn = Koneksi.getKoneksi();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, layanan.getNamaLayanan());
            stmt.setString(2, layanan.getDeskripsi());
            stmt.setDouble(3, layanan.getHargaLayanan());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static List<Layanan> findAll() {
        List<Layanan> list = new ArrayList<>();
        String sql = "SELECT * FROM layanan ORDER BY id_layanan";
        try (Connection conn = Koneksi.getKoneksi();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static Layanan findById(int idLayanan) {
        String sql = "SELECT * FROM layanan WHERE id_layanan = ?";
        try (Connection conn = Koneksi.getKoneksi();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idLayanan);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static void update(Layanan layanan) {
        String sql = "UPDATE layanan SET nama_layanan = ?, deskripsi = ?, harga_layanan = ? WHERE id_layanan = ?";
        try (Connection conn = Koneksi.getKoneksi();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, layanan.getNamaLayanan());
            stmt.setString(2, layanan.getDeskripsi());
            stmt.setDouble(3, layanan.getHargaLayanan());
            stmt.setInt(4, layanan.getIdLayanan());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void delete(int idLayanan) {
        String sql = "DELETE FROM layanan WHERE id_layanan = ?";
        try (Connection conn = Koneksi.getKoneksi();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idLayanan);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static Layanan map(ResultSet rs) throws SQLException {
        return new Layanan(
                rs.getInt("id_layanan"),
                rs.getString("nama_layanan"),
                rs.getString("deskripsi"),
                rs.getDouble("harga_layanan"));
    }
}
