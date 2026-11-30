package bengkelMotor.src.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import bengkelMotor.src.koneksi.Koneksi;
import bengkelMotor.src.model.Pembayaran;

public class PembayaranDAO {
    public static void insert(Pembayaran pembayaran) {
        String sql = "INSERT INTO pembayaran (id_servis, tanggal_pembayaran, metode_pembayaran, total_pembayaran, status_pembayaran) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getKoneksi();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, pembayaran.getIdServis());
            stmt.setDate(2, Date.valueOf(pembayaran.getTanggalPembayaran()));
            stmt.setString(3, pembayaran.getMetodePembayaran().getLabel());
            stmt.setDouble(4, pembayaran.getTotalPembayaran());
            stmt.setString(5, pembayaran.getStatusPembayaran().getLabel());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static List<Pembayaran> findAll() {
        List<Pembayaran> list = new ArrayList<>();
        String sql = "SELECT * FROM pembayaran ORDER BY id_pembayaran";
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

    public static Pembayaran findById(int idPembayaran) {
        String sql = "SELECT * FROM pembayaran WHERE id_pembayaran = ?";
        try (Connection conn = Koneksi.getKoneksi();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idPembayaran);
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

    public static void update(Pembayaran pembayaran) {
        String sql = "UPDATE pembayaran SET id_servis = ?, tanggal_pembayaran = ?, metode_pembayaran = ?, total_pembayaran = ?, status_pembayaran = ? WHERE id_pembayaran = ?";
        try (Connection conn = Koneksi.getKoneksi();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, pembayaran.getIdServis());
            stmt.setDate(2, Date.valueOf(pembayaran.getTanggalPembayaran()));
            stmt.setString(3, pembayaran.getMetodePembayaran().getLabel());
            stmt.setDouble(4, pembayaran.getTotalPembayaran());
            stmt.setString(5, pembayaran.getStatusPembayaran().getLabel());
            stmt.setInt(6, pembayaran.getIdPembayaran());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void delete(int idPembayaran) {
        String sql = "DELETE FROM pembayaran WHERE id_pembayaran = ?";
        try (Connection conn = Koneksi.getKoneksi();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idPembayaran);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static Pembayaran map(ResultSet rs) throws SQLException {
        Date tanggalSql = rs.getDate("tanggal_pembayaran");
        LocalDate tanggal = tanggalSql != null ? tanggalSql.toLocalDate() : null;
        return new Pembayaran(
                rs.getInt("id_pembayaran"),
                rs.getInt("id_servis"),
                tanggal,
                Pembayaran.MetodePembayaran.fromLabel(rs.getString("metode_pembayaran")),
                rs.getDouble("total_pembayaran"),
                Pembayaran.StatusPembayaran.fromLabel(rs.getString("status_pembayaran")));
    }
}
