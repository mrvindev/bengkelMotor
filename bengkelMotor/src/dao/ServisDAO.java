package bengkelMotor.src.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import bengkelMotor.src.koneksi.Koneksi;
import bengkelMotor.src.model.Servis;

public class ServisDAO {
    public static void insert(Servis servis) {
        String sql = "INSERT INTO servis (id_kendaraan, id_karyawan, id_layanan, tanggal_servis, jam_servis, keluhan, status_servis, total_biaya) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getKoneksi();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, servis.getIdKendaraan());
            stmt.setInt(2, servis.getIdKaryawan());
            stmt.setInt(3, servis.getIdLayanan());
            stmt.setDate(4, Date.valueOf(servis.getTanggalServis()));
            setJam(stmt, 5, servis.getJamServis());
            stmt.setString(6, servis.getKeluhan());
            stmt.setString(7, servis.getStatusServis().getLabel());
            stmt.setDouble(8, servis.getTotalBiaya());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static List<Servis> findAll() {
        List<Servis> list = new ArrayList<>();
        String sql = "SELECT * FROM servis ORDER BY id_servis";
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

    public static Servis findById(int idServis) {
        String sql = "SELECT * FROM servis WHERE id_servis = ?";
        try (Connection conn = Koneksi.getKoneksi();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idServis);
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

    public static void update(Servis servis) {
        String sql = "UPDATE servis SET id_kendaraan = ?, id_karyawan = ?, id_layanan = ?, tanggal_servis = ?, jam_servis = ?, keluhan = ?, status_servis = ?, total_biaya = ? WHERE id_servis = ?";
        try (Connection conn = Koneksi.getKoneksi();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, servis.getIdKendaraan());
            stmt.setInt(2, servis.getIdKaryawan());
            stmt.setInt(3, servis.getIdLayanan());
            stmt.setDate(4, Date.valueOf(servis.getTanggalServis()));
            setJam(stmt, 5, servis.getJamServis());
            stmt.setString(6, servis.getKeluhan());
            stmt.setString(7, servis.getStatusServis().getLabel());
            stmt.setDouble(8, servis.getTotalBiaya());
            stmt.setInt(9, servis.getIdServis());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void delete(int idServis) {
        String sql = "DELETE FROM servis WHERE id_servis = ?";
        try (Connection conn = Koneksi.getKoneksi();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idServis);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void setJam(PreparedStatement stmt, int index, LocalTime jam) throws SQLException {
        if (jam == null) {
            stmt.setNull(index, java.sql.Types.TIME);
        } else {
            stmt.setTime(index, Time.valueOf(jam));
        }
    }

    private static Servis map(ResultSet rs) throws SQLException {
        Date tanggalSql = rs.getDate("tanggal_servis");
        Time jamSql = rs.getTime("jam_servis");
        LocalDate tanggal = tanggalSql != null ? tanggalSql.toLocalDate() : null;
        LocalTime jam = jamSql != null ? jamSql.toLocalTime() : null;
        return new Servis(
                rs.getInt("id_servis"),
                rs.getInt("id_kendaraan"),
                rs.getInt("id_karyawan"),
                rs.getInt("id_layanan"),
                tanggal,
                jam,
                rs.getString("keluhan"),
                Servis.StatusServis.fromLabel(rs.getString("status_servis")),
                rs.getDouble("total_biaya"));
    }
}
