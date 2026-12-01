package bengkelMotor.src.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import bengkelMotor.src.dao.KaryawanDAO;
import bengkelMotor.src.dao.KendaraanDAO;
import bengkelMotor.src.dao.LayananDAO;
import bengkelMotor.src.dao.ServisDAO;
import bengkelMotor.src.model.Karyawan;
import bengkelMotor.src.model.Kendaraan;
import bengkelMotor.src.model.Layanan;
import bengkelMotor.src.model.Servis;
import java.awt.Dimension;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

public class FormServis extends JPanel {
    JTextField txtId, txtKeluhan, txtTotal, txtCari;
    JComboBox<String> cmbKendaraan, cmbKaryawan, cmbLayanan, cmbStatus;
    JSpinner spTanggal, spJam;
    List<Layanan> dataLayanan;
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

        JLabel lblKendaraan = new JLabel("Kendaraan");
        lblKendaraan.setBounds(20, 50, 100, 25);
        add(lblKendaraan);

        cmbKendaraan = new JComboBox<>();
        cmbKendaraan.setBounds(120, 50, 200, 25);
        add(cmbKendaraan);

        JLabel lblKaryawan = new JLabel("Karyawan");
        lblKaryawan.setBounds(20, 80, 100, 25);
        add(lblKaryawan);

        cmbKaryawan = new JComboBox<>();
        cmbKaryawan.setBounds(120, 80, 200, 25);
        add(cmbKaryawan);

        JLabel lblLayanan = new JLabel("Layanan");
        lblLayanan.setBounds(20, 110, 100, 25);
        add(lblLayanan);

        cmbLayanan = new JComboBox<>();
        cmbLayanan.setBounds(120, 110, 200, 25);
        add(cmbLayanan);

        JLabel lblTanggal = new JLabel("Tanggal");
        lblTanggal.setBounds(20, 140, 100, 25);
        add(lblTanggal);

        spTanggal = new JSpinner(new SpinnerDateModel());
        spTanggal.setEditor(new JSpinner.DateEditor(spTanggal, "yyyy-MM-dd"));
        spTanggal.setBounds(120, 140, 200, 25);
        add(spTanggal);

        JLabel lblJam = new JLabel("Jam");
        lblJam.setBounds(20, 170, 100, 25);
        add(lblJam);

        spJam = new JSpinner(new SpinnerDateModel());
        spJam.setEditor(new JSpinner.DateEditor(spJam, "HH:mm"));
        spJam.setBounds(120, 170, 200, 25);
        add(spJam);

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
        sp.setBounds(20, 300, 590, 140);
        add(sp);

        JLabel lblCari = new JLabel("Cari");
        lblCari.setBounds(20, 445, 50, 25);
        add(lblCari);

        txtCari = new JTextField();
        txtCari.setBounds(60, 445, 220, 25);
        add(txtCari);

        JButton btnCari = new JButton("Cari");
        btnCari.setBounds(290, 445, 80, 25);
        add(btnCari);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setBounds(380, 445, 100, 25);
        add(btnRefresh);

        loadData();

        cmbLayanan.addActionListener(e -> isiTotalDariLayanan());

        // ⬇ Event Simpan
        btnSimpan.addActionListener(e -> {
            if (!validasi()) {
                return;
            }
            Servis servis = new Servis(
                    selectedId == -1 ? 0 : selectedId,
                    getSelectedId(cmbKendaraan),
                    getSelectedId(cmbKaryawan),
                    getSelectedId(cmbLayanan),
                    getTanggal(),
                    getJam(),
                    txtKeluhan.getText(),
                    Servis.StatusServis.fromLabel(cmbStatus.getSelectedItem().toString()),
                    parseTotal());
            if (selectedId == -1) {
                ServisDAO.insert(servis);
            } else {
                ServisDAO.update(servis);
            }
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
                    getSelectedId(cmbKendaraan),
                    getSelectedId(cmbKaryawan),
                    getSelectedId(cmbLayanan),
                    getTanggal(),
                    getJam(),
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
                selectById(cmbKendaraan, Integer.parseInt(model.getValueAt(row, 1).toString()));
                selectById(cmbKaryawan, Integer.parseInt(model.getValueAt(row, 2).toString()));
                selectById(cmbLayanan, Integer.parseInt(model.getValueAt(row, 3).toString()));
                spTanggal.setValue(java.sql.Date.valueOf((LocalDate) model.getValueAt(row, 4)));
                Object jamValue = model.getValueAt(row, 5);
                if (jamValue instanceof LocalTime) {
                    spJam.setValue(java.sql.Time.valueOf((LocalTime) jamValue));
                }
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

        btnCari.addActionListener(e -> loadData());
        btnRefresh.addActionListener(e -> {
            txtCari.setText("");
            loadData();
        });
        txtCari.addActionListener(e -> loadData());
    }

    private void loadData() {
        loadCombos();
        model.setRowCount(0);
        List<Servis> list = ServisDAO.findAll();
        for (Servis s : list) {
            if (!cocok(s.getKeluhan(), s.getStatusServis().getLabel(),
                    s.getTanggalServis() != null ? s.getTanggalServis().toString() : "")) {
                continue;
            }
            model.addRow(new Object[]{
                    s.getIdServis(),
                    s.getIdKendaraan(),
                    s.getIdKaryawan(),
                    s.getIdLayanan(),
                    s.getTanggalServis(),
                    s.getJamServis() != null ? s.getJamServis() : "",
                    s.getKeluhan(),
                    s.getStatusServis().getLabel(),
                    formatRupiah(s.getTotalBiaya())
            });
        }
    }

    private void loadCombos() {
        int kendaraan = getSelectedId(cmbKendaraan);
        int karyawan = getSelectedId(cmbKaryawan);
        int layanan = getSelectedId(cmbLayanan);

        cmbKendaraan.removeAllItems();
        for (Kendaraan k : KendaraanDAO.findAll()) {
            cmbKendaraan.addItem(k.getIdKendaraan() + " - " + k.getNomorPolisi());
        }

        cmbKaryawan.removeAllItems();
        for (Karyawan k : KaryawanDAO.findAll()) {
            cmbKaryawan.addItem(k.getIdKaryawan() + " - " + k.getNamaKaryawan());
        }

        cmbLayanan.removeAllItems();
        dataLayanan = LayananDAO.findAll();
        for (Layanan l : dataLayanan) {
            cmbLayanan.addItem(l.getIdLayanan() + " - " + l.getNamaLayanan());
        }

        selectById(cmbKendaraan, kendaraan);
        selectById(cmbKaryawan, karyawan);
        selectById(cmbLayanan, layanan);
    }

    private void selectById(JComboBox<String> combo, int id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (parseId(combo.getItemAt(i)) == id) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private int getSelectedId(JComboBox<String> combo) {
        Object item = combo.getSelectedItem();
        return item == null ? -1 : parseId(item.toString());
    }

    private int parseId(String item) {
        try {
            return Integer.parseInt(item.split(" - ")[0].trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private LocalDate getTanggal() {
        java.util.Date d = (java.util.Date) spTanggal.getValue();
        return new java.sql.Date(d.getTime()).toLocalDate();
    }

    private LocalTime getJam() {
        java.util.Date d = (java.util.Date) spJam.getValue();
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalTime()
                .withSecond(0).withNano(0);
    }

    private void isiTotalDariLayanan() {
        int id = getSelectedId(cmbLayanan);
        if (id == -1 || dataLayanan == null) {
            return;
        }
        for (Layanan l : dataLayanan) {
            if (l.getIdLayanan() == id) {
                txtTotal.setText(formatRupiah(l.getHargaLayanan()));
                return;
            }
        }
    }

    private void clearForm() {
        selectedId = -1;
        txtId.setText("");
        if (cmbKendaraan.getItemCount() > 0) {
            cmbKendaraan.setSelectedIndex(0);
        }
        if (cmbKaryawan.getItemCount() > 0) {
            cmbKaryawan.setSelectedIndex(0);
        }
        if (cmbLayanan.getItemCount() > 0) {
            cmbLayanan.setSelectedIndex(0);
        }
        spTanggal.setValue(new java.util.Date());
        spJam.setValue(new java.util.Date());
        txtKeluhan.setText("");
        cmbStatus.setSelectedIndex(0);
        txtTotal.setText("");
        table.clearSelection();
    }

    private boolean validasi() {
        if (getSelectedId(cmbKendaraan) == -1 || getSelectedId(cmbKaryawan) == -1 || getSelectedId(cmbLayanan) == -1) {
            JOptionPane.showMessageDialog(this, "Lengkapi pilihan Kendaraan, Karyawan, dan Layanan dulu.");
            return false;
        }
        return true;
    }

    private double parseTotal() {
        return parseRupiah(txtTotal.getText());
    }

    private String formatRupiah(double nilai) {
        return "Rp " + String.format("%,.0f", nilai).replace(',', '.');
    }

    private double parseRupiah(String teks) {
        String angka = teks.replaceAll("[^0-9]", "");
        if (angka.isEmpty()) {
            return 0;
        }
        try {
            return Double.parseDouble(angka);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public void refresh() {
        loadData();
    }

    private boolean cocok(String... values) {
        String key = txtCari.getText().trim().toLowerCase();
        if (key.isEmpty()) {
            return true;
        }
        for (String value : values) {
            if (value != null && value.toLowerCase().contains(key)) {
                return true;
            }
        }
        return false;
    }
}
