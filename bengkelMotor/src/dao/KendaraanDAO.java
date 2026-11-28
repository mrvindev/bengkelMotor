package bengkelMotor.src.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import bengkelMotor.src.koneksi.Koneksi;
import bengkelMotor.src.model.Kendaraan;

public class KendaraanDAO {
    public static void insert(Kendaraan kendaraan) {
        String sql = "INSERT INTO kendaraan (id_pelanggan, nomor_polisi, merek_motor, tipe_motor, tahun_motor, warna_motor) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getKoneksi();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, kendaraan.getIdPelanggan());
            stmt.setString(2, kendaraan.getNomorPolisi());
            stmt.setString(3, kendaraan.getMerekMotor());
            stmt.setString(4, kendaraan.getTipeMotor());
            stmt.setInt(5, kendaraan.getTahunMotor());
            stmt.setString(6, kendaraan.getWarnaMotor());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static List<Kendaraan> findAll() {
        List<Kendaraan> list = new ArrayList<>();
        String sql = "SELECT * FROM kendaraan ORDER BY id_kendaraan";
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

    public static Kendaraan findById(int idKendaraan) {
        String sql = "SELECT * FROM kendaraan WHERE id_kendaraan = ?";
        try (Connection conn = Koneksi.getKoneksi();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idKendaraan);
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

    public static void update(Kendaraan kendaraan) {
        String sql = "UPDATE kendaraan SET id_pelanggan = ?, nomor_polisi = ?, merek_motor = ?, tipe_motor = ?, tahun_motor = ?, warna_motor = ? WHERE id_kendaraan = ?";
        try (Connection conn = Koneksi.getKoneksi();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, kendaraan.getIdPelanggan());
            stmt.setString(2, kendaraan.getNomorPolisi());
            stmt.setString(3, kendaraan.getMerekMotor());
            stmt.setString(4, kendaraan.getTipeMotor());
            stmt.setInt(5, kendaraan.getTahunMotor());
            stmt.setString(6, kendaraan.getWarnaMotor());
            stmt.setInt(7, kendaraan.getIdKendaraan());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void delete(int idKendaraan) {
        String sql = "DELETE FROM kendaraan WHERE id_kendaraan = ?";
        try (Connection conn = Koneksi.getKoneksi();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idKendaraan);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static Kendaraan map(ResultSet rs) throws SQLException {
        return new Kendaraan(
                rs.getInt("id_kendaraan"),
                rs.getInt("id_pelanggan"),
                rs.getString("nomor_polisi"),
                rs.getString("merek_motor"),
                rs.getString("tipe_motor"),
                rs.getInt("tahun_motor"),
                rs.getString("warna_motor"));
    }
}
