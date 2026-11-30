package bengkelMotor.src.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import bengkelMotor.src.dao.ServisDAO;
import bengkelMotor.src.model.Servis;
import java.awt.Dimension;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class FormServis extends JPanel {
    JTextField txtId, txtIdKendaraan, txtIdKaryawan, txtIdLayanan, txtTanggal, txtJam, txtKeluhan, txtTotal;
    JComboBox<String> cmbStatus;
    JTable table;
    DefaultTableModel model;
    int selectedId = -1;

    public FormServis() {
        setPreferredSize(new Dimension(650, 480));
        setLayout(null);

        JLabel lblId = new JLabel("ID");
        lblId.setBounds(20, 20, 100, 25);
        add(lblId);

        txtId = new JTextField();
        txtId.setBounds(120, 20, 200, 25);
        txtId.setEditable(false);
        add(txtId);

        JLabel lblIdKendaraan = new JLabel("ID Kendaraan");
        lblIdKendaraan.setBounds(20, 50, 100, 25);
        add(lblIdKendaraan);

        txtIdKendaraan = new JTextField();
        txtIdKendaraan.setBounds(120, 50, 200, 25);
        add(txtIdKendaraan);

        JLabel lblIdKaryawan = new JLabel("ID Karyawan");
        lblIdKaryawan.setBounds(20, 80, 100, 25);
        add(lblIdKaryawan);

        txtIdKaryawan = new JTextField();
        txtIdKaryawan.setBounds(120, 80, 200, 25);
        add(txtIdKaryawan);

        JLabel lblIdLayanan = new JLabel("ID Layanan");
        lblIdLayanan.setBounds(20, 110, 100, 25);
        add(lblIdLayanan);

        txtIdLayanan = new JTextField();
        txtIdLayanan.setBounds(120, 110, 200, 25);
        add(txtIdLayanan);

        JLabel lblTanggal = new JLabel("Tanggal (yyyy-mm-dd)");
        lblTanggal.setBounds(20, 140, 100, 25);
        add(lblTanggal);

        txtTanggal = new JTextField();
        txtTanggal.setBounds(120, 140, 200, 25);
        add(txtTanggal);

        JLabel lblJam = new JLabel("Jam (HH:mm)");
        lblJam.setBounds(20, 170, 100, 25);
        add(lblJam);

        txtJam = new JTextField();
        txtJam.setBounds(120, 170, 200, 25);
        add(txtJam);

        JLabel lblKeluhan = new JLabel("Keluhan");
        lblKeluhan.setBounds(20, 200, 100, 25);
        add(lblKeluhan);

        txtKeluhan = new JTextField();
        txtKeluhan.setBounds(120, 200, 200, 25);
        add(txtKeluhan);

        JLabel lblStatus = new JLabel("Status");
        lblStatus.setBounds(20, 230, 100, 25);
        add(lblStatus);

        cmbStatus = new JComboBox<>(new String[]{"Menunggu", "Dikerjakan", "Selesai"});
        cmbStatus.setBounds(120, 230, 200, 25);
        add(cmbStatus);

        JLabel lblTotal = new JLabel("Total Biaya");
        lblTotal.setBounds(20, 260, 100, 25);
        add(lblTotal);

        txtTotal = new JTextField();
        txtTotal.setBounds(120, 260, 200, 25);
        add(txtTotal);

        JButton btnSimpan = new JButton("Simpan");
        btnSimpan.setBounds(350, 20, 100, 30);
        add(btnSimpan);

        JButton btnUpdate = new JButton("Update");
        btnUpdate.setBounds(350, 50, 100, 30);
        add(btnUpdate);

        JButton btnDelete = new JButton("Delete");
        btnDelete.setBounds(350, 80, 100, 30);
        add(btnDelete);

        JButton btnBersih = new JButton("Bersih");
        btnBersih.setBounds(350, 110, 100, 30);
        add(btnBersih);

        model = new DefaultTableModel(new String[]{"ID", "ID Kendaraan", "ID Karyawan", "ID Layanan", "Tanggal", "Jam", "Keluhan", "Status", "Total"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        JScrollPane sp = new JScrollPane(table);
        sp.setBounds(20, 300, 590, 160);
        add(sp);

        loadData();

        // ⬇ Event Simpan
        btnSimpan.addActionListener(e -> {
            if (!validasi()) {
                return;
            }
            Servis servis = new Servis(
                    0,
                    Integer.parseInt(txtIdKendaraan.getText().trim()),
                    Integer.parseInt(txtIdKaryawan.getText().trim()),
                    Integer.parseInt(txtIdLayanan.getText().trim()),
                    LocalDate.parse(txtTanggal.getText().trim()),
                    parseJam(),
                    txtKeluhan.getText(),
                    Servis.StatusServis.fromLabel(cmbStatus.getSelectedItem().toString()),
                    parseTotal());
            ServisDAO.insert(servis);
            loadData();
            clearForm();
        });

        // ⬇ Event Update
        btnUpdate.addActionListener(e -> {
            if (selectedId == -1) {
                JOptionPane.showMessageDialog(this, "Pilih data di tabel dulu!");
                return;
            }
            if (!validasi()) {
                return;
            }
            Servis servis = new Servis(
                    selectedId,
                    Integer.parseInt(txtIdKendaraan.getText().trim()),
                    Integer.parseInt(txtIdKaryawan.getText().trim()),
                    Integer.parseInt(txtIdLayanan.getText().trim()),
                    LocalDate.parse(txtTanggal.getText().trim()),
                    parseJam(),
                    txtKeluhan.getText(),
                    Servis.StatusServis.fromLabel(cmbStatus.getSelectedItem().toString()),
                    parseTotal());
            ServisDAO.update(servis);
            loadData();
            clearForm();
        });

        // ⬇ Event Table Click
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                selectedId = Integer.parseInt(model.getValueAt(row, 0).toString());
                txtId.setText(model.getValueAt(row, 0).toString());
                txtIdKendaraan.setText(model.getValueAt(row, 1).toString());
                txtIdKaryawan.setText(model.getValueAt(row, 2).toString());
                txtIdLayanan.setText(model.getValueAt(row, 3).toString());
                txtTanggal.setText(model.getValueAt(row, 4).toString());
                txtJam.setText(model.getValueAt(row, 5).toString());
                txtKeluhan.setText(model.getValueAt(row, 6).toString());
                cmbStatus.setSelectedItem(model.getValueAt(row, 7).toString());
                txtTotal.setText(model.getValueAt(row, 8).toString());
            }
        });

        // ⬇ Event Delete
        btnDelete.addActionListener(e -> {
            if (selectedId == -1) {
                JOptionPane.showMessageDialog(this, "Pilih data di tabel dulu!");
                return;
            }
            int konfirmasi = JOptionPane.showConfirmDialog(this, "Hapus data ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (konfirmasi == JOptionPane.YES_OPTION) {
                ServisDAO.delete(selectedId);
                loadData();
                clearForm();
            }
        });

        // ⬇ Event Bersih
        btnBersih.addActionListener(e -> clearForm());
    }

    private void loadData() {
        model.setRowCount(0);
        List<Servis> list = ServisDAO.findAll();
        for (Servis s : list) {
            model.addRow(new Object[]{
                    s.getIdServis(),
                    s.getIdKendaraan(),
                    s.getIdKaryawan(),
                    s.getIdLayanan(),
                    s.getTanggalServis(),
                    s.getJamServis() != null ? s.getJamServis() : "",
                    s.getKeluhan(),
                    s.getStatusServis().getLabel(),
                    s.getTotalBiaya()
            });
        }
    }

    private void clearForm() {
        selectedId = -1;
        txtId.setText("");
        txtIdKendaraan.setText("");
        txtIdKaryawan.setText("");
        txtIdLayanan.setText("");
        txtTanggal.setText("");
        txtJam.setText("");
        txtKeluhan.setText("");
        cmbStatus.setSelectedIndex(0);
        txtTotal.setText("");
        table.clearSelection();
    }

    private boolean validasi() {
        if (txtIdKendaraan.getText().trim().isEmpty()
                || txtIdKaryawan.getText().trim().isEmpty()
                || txtIdLayanan.getText().trim().isEmpty()
                || txtTanggal.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID Kendaraan, ID Karyawan, ID Layanan, dan Tanggal wajib diisi!");
            return false;
        }
        try {
            Integer.parseInt(txtIdKendaraan.getText().trim());
            Integer.parseInt(txtIdKaryawan.getText().trim());
            Integer.parseInt(txtIdLayanan.getText().trim());
            LocalDate.parse(txtTanggal.getText().trim());
            if (!txtJam.getText().trim().isEmpty()) {
                LocalTime.parse(txtJam.getText().trim());
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Format ID / Tanggal / Jam tidak valid!");
            return false;
        }
        return true;
    }

    private LocalTime parseJam() {
        if (txtJam.getText().trim().isEmpty()) {
            return null;
        }
        return LocalTime.parse(txtJam.getText().trim());
    }

    private double parseTotal() {
        try {
            return Double.parseDouble(txtTotal.getText().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
