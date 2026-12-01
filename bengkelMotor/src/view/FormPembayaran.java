package bengkelMotor.src.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import bengkelMotor.src.dao.KaryawanDAO;
import bengkelMotor.src.dao.KendaraanDAO;
import bengkelMotor.src.dao.LayananDAO;
import bengkelMotor.src.dao.PelangganDAO;
import bengkelMotor.src.dao.PembayaranDAO;
import bengkelMotor.src.dao.ServisDAO;
import bengkelMotor.src.model.Karyawan;
import bengkelMotor.src.model.Kendaraan;
import bengkelMotor.src.model.Layanan;
import bengkelMotor.src.model.Pelanggan;
import bengkelMotor.src.model.Pembayaran;
import bengkelMotor.src.model.Servis;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.*;
import java.time.LocalDate;
import java.util.List;

public class FormPembayaran extends JPanel {
    JTextField txtId, txtTotal, txtCari;
    JComboBox<String> cmbServis, cmbMetode, cmbStatus;
    JSpinner spTanggal;
    List<Servis> dataServis;
    JTable table;
    DefaultTableModel model;
    int selectedId = -1;

    public FormPembayaran() {
        setPreferredSize(new Dimension(650, 440));
        setLayout(null);

        JLabel lblId = new JLabel("ID");
        lblId.setBounds(20, 20, 100, 25);
        add(lblId);

        txtId = new JTextField();
        txtId.setBounds(120, 20, 200, 25);
        txtId.setEditable(false);
        add(txtId);

        JLabel lblServis = new JLabel("Servis");
        lblServis.setBounds(20, 50, 100, 25);
        add(lblServis);

        cmbServis = new JComboBox<>();
        cmbServis.setBounds(120, 50, 200, 25);
        add(cmbServis);

        JLabel lblTanggal = new JLabel("Tanggal");
        lblTanggal.setBounds(20, 80, 100, 25);
        add(lblTanggal);

        spTanggal = new JSpinner(new SpinnerDateModel());
        spTanggal.setEditor(new JSpinner.DateEditor(spTanggal, "yyyy-MM-dd"));
        spTanggal.setBounds(120, 80, 200, 25);
        add(spTanggal);

        JLabel lblMetode = new JLabel("Metode");
        lblMetode.setBounds(20, 110, 100, 25);
        add(lblMetode);

        cmbMetode = new JComboBox<>(new String[]{"Tunai", "Transfer", "QRIS"});
        cmbMetode.setBounds(120, 110, 200, 25);
        add(cmbMetode);

        JLabel lblTotal = new JLabel("Total");
        lblTotal.setBounds(20, 140, 100, 25);
        add(lblTotal);

        txtTotal = new JTextField();
        txtTotal.setBounds(120, 140, 200, 25);
        add(txtTotal);

        JLabel lblStatus = new JLabel("Status");
        lblStatus.setBounds(20, 170, 100, 25);
        add(lblStatus);

        cmbStatus = new JComboBox<>(new String[]{"Lunas", "Belum Lunas"});
        cmbStatus.setBounds(120, 170, 200, 25);
        add(cmbStatus);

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

        JButton btnCetak = new JButton("Cetak Struk");
        btnCetak.setBounds(350, 140, 100, 30);
        add(btnCetak);

        model = new DefaultTableModel(new String[]{"ID", "ID Servis", "Tanggal", "Metode", "Total", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        JScrollPane sp = new JScrollPane(table);
        sp.setBounds(20, 220, 590, 155);
        add(sp);

        JLabel lblCari = new JLabel("Cari");
        lblCari.setBounds(20, 380, 50, 25);
        add(lblCari);

        txtCari = new JTextField();
        txtCari.setBounds(60, 380, 220, 25);
        add(txtCari);

        JButton btnCari = new JButton("Cari");
        btnCari.setBounds(290, 380, 80, 25);
        add(btnCari);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setBounds(380, 380, 100, 25);
        add(btnRefresh);

        loadData();

        cmbServis.addActionListener(e -> isiTotalDariServis());

        // ⬇ Event Simpan
        btnSimpan.addActionListener(e -> {
            if (!validasi()) {
                return;
            }
            Pembayaran pembayaran = new Pembayaran(
                    selectedId == -1 ? 0 : selectedId,
                    getSelectedServisId(),
                    getTanggal(),
                    Pembayaran.MetodePembayaran.fromLabel(cmbMetode.getSelectedItem().toString()),
                    parseTotal(),
                    Pembayaran.StatusPembayaran.fromLabel(cmbStatus.getSelectedItem().toString()));
            if (selectedId == -1) {
                PembayaranDAO.insert(pembayaran);
            } else {
                PembayaranDAO.update(pembayaran);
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
            Pembayaran pembayaran = new Pembayaran(
                    selectedId,
                    getSelectedServisId(),
                    getTanggal(),
                    Pembayaran.MetodePembayaran.fromLabel(cmbMetode.getSelectedItem().toString()),
                    parseTotal(),
                    Pembayaran.StatusPembayaran.fromLabel(cmbStatus.getSelectedItem().toString()));
            PembayaranDAO.update(pembayaran);
            loadData();
            clearForm();
        });

        // ⬇ Event Table Click
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                selectedId = Integer.parseInt(model.getValueAt(row, 0).toString());
                txtId.setText(model.getValueAt(row, 0).toString());
                selectServis(Integer.parseInt(model.getValueAt(row, 1).toString()));
                spTanggal.setValue(java.sql.Date.valueOf((LocalDate) model.getValueAt(row, 2)));
                cmbMetode.setSelectedItem(model.getValueAt(row, 3).toString());
                txtTotal.setText(model.getValueAt(row, 4).toString());
                cmbStatus.setSelectedItem(model.getValueAt(row, 5).toString());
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
                PembayaranDAO.delete(selectedId);
                loadData();
                clearForm();
            }
        });

        // ⬇ Event Bersih
        btnBersih.addActionListener(e -> clearForm());

        btnCetak.addActionListener(e -> cetakStruk());

        btnCari.addActionListener(e -> loadData());
        btnRefresh.addActionListener(e -> {
            txtCari.setText("");
            loadData();
        });
        txtCari.addActionListener(e -> loadData());
    }

    private void loadData() {
        loadServis();
        model.setRowCount(0);
        List<Pembayaran> list = PembayaranDAO.findAll();
        for (Pembayaran p : list) {
            if (!cocok(p.getMetodePembayaran().getLabel(), p.getStatusPembayaran().getLabel(),
                    p.getTanggalPembayaran() != null ? p.getTanggalPembayaran().toString() : "")) {
                continue;
            }
            model.addRow(new Object[]{
                    p.getIdPembayaran(),
                    p.getIdServis(),
                    p.getTanggalPembayaran(),
                    p.getMetodePembayaran().getLabel(),
                    formatRupiah(p.getTotalPembayaran()),
                    p.getStatusPembayaran().getLabel()
            });
        }
    }

    private void loadServis() {
        int previous = getSelectedServisId();
        cmbServis.removeAllItems();
        dataServis = ServisDAO.findAll();
        for (Servis s : dataServis) {
            cmbServis.addItem(s.getIdServis() + " - " + s.getTanggalServis());
        }
        if (previous != -1) {
            selectServis(previous);
        }
    }

    private void selectServis(int idServis) {
        for (int i = 0; i < cmbServis.getItemCount(); i++) {
            if (parseId(cmbServis.getItemAt(i)) == idServis) {
                cmbServis.setSelectedIndex(i);
                return;
            }
        }
    }

    private int getSelectedServisId() {
        Object item = cmbServis.getSelectedItem();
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

    private void isiTotalDariServis() {
        int id = getSelectedServisId();
        if (id == -1 || dataServis == null) {
            return;
        }
        for (Servis s : dataServis) {
            if (s.getIdServis() == id) {
                txtTotal.setText(formatRupiah(s.getTotalBiaya()));
                return;
            }
        }
    }

    private void clearForm() {
        selectedId = -1;
        txtId.setText("");
        if (cmbServis.getItemCount() > 0) {
            cmbServis.setSelectedIndex(0);
        }
        spTanggal.setValue(new java.util.Date());
        cmbMetode.setSelectedIndex(0);
        txtTotal.setText("");
        cmbStatus.setSelectedIndex(0);
        table.clearSelection();
    }

    private boolean validasi() {
        if (getSelectedServisId() == -1) {
            JOptionPane.showMessageDialog(this, "Pilih servis dulu (data servis masih kosong?).");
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

    private void cetakStruk() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data pembayaran di tabel dulu!");
            return;
        }
        Pembayaran pembayaran = PembayaranDAO.findById(selectedId);
        if (pembayaran == null) {
            JOptionPane.showMessageDialog(this, "Data pembayaran tidak ditemukan.");
            return;
        }
        Servis servis = ServisDAO.findById(pembayaran.getIdServis());
        tampilkanStruk(buatStruk(pembayaran, servis));
    }

    private String buatStruk(Pembayaran pembayaran, Servis servis) {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("             BENGKEL MOTOR\n");
        sb.append("       Jl. Contoh No. 1, Kota\n");
        sb.append("        Telp. 0812-0000-0000\n");
        sb.append("========================================\n");
        sb.append(String.format("No. Bayar  : %d\n", pembayaran.getIdPembayaran()));
        sb.append(String.format("Tanggal    : %s\n", pembayaran.getTanggalPembayaran()));
        sb.append(String.format("Metode     : %s\n", pembayaran.getMetodePembayaran().getLabel()));
        sb.append(String.format("Status     : %s\n", pembayaran.getStatusPembayaran().getLabel()));
        sb.append("----------------------------------------\n");

        if (servis != null) {
            Kendaraan kendaraan = KendaraanDAO.findById(servis.getIdKendaraan());
            Karyawan karyawan = KaryawanDAO.findById(servis.getIdKaryawan());
            Layanan layanan = LayananDAO.findById(servis.getIdLayanan());
            Pelanggan pelanggan = kendaraan != null ? PelangganDAO.findById(kendaraan.getIdPelanggan()) : null;

            String kendaraanText = kendaraan != null
                    ? kendaraan.getNomorPolisi() + " - " + kendaraan.getMerekMotor() + " " + kendaraan.getTipeMotor()
                    : "-";

            sb.append(String.format("No. Servis : %d\n", servis.getIdServis()));
            sb.append(String.format("Pelanggan  : %s\n", pelanggan != null ? pelanggan.getNamaPelanggan() : "-"));
            sb.append(String.format("Kendaraan  : %s\n", kendaraanText));
            sb.append(String.format("Layanan    : %s\n", layanan != null ? layanan.getNamaLayanan() : "-"));
            sb.append(String.format("Montir     : %s\n", karyawan != null ? karyawan.getNamaKaryawan() : "-"));
            sb.append(String.format("Keluhan    : %s\n", servis.getKeluhan() != null ? servis.getKeluhan() : "-"));
            sb.append("----------------------------------------\n");
        }

        sb.append(String.format("TOTAL      : %s\n", formatRupiah(pembayaran.getTotalPembayaran())));
        sb.append("========================================\n");
        sb.append("        Terima kasih atas\n");
        sb.append("      kepercayaan Anda.\n");
        return sb.toString();
    }

    private void tampilkanStruk(String isi) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Struk Pembayaran",
                Dialog.ModalityType.APPLICATION_MODAL);

        JTextArea area = new JTextArea(isi);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setEditable(false);
        area.setMargin(new java.awt.Insets(10, 10, 10, 10));

        JButton btnPrint = new JButton("Cetak");
        JButton btnTutup = new JButton("Tutup");
        btnPrint.addActionListener(e -> {
            try {
                area.print();
            } catch (java.awt.print.PrinterException ex) {
                JOptionPane.showMessageDialog(dialog, "Gagal mencetak: " + ex.getMessage());
            }
        });
        btnTutup.addActionListener(e -> dialog.dispose());

        JPanel panelTombol = new JPanel();
        panelTombol.add(btnPrint);
        panelTombol.add(btnTutup);

        dialog.setLayout(new BorderLayout());
        dialog.add(new JScrollPane(area), BorderLayout.CENTER);
        dialog.add(panelTombol, BorderLayout.SOUTH);
        dialog.setSize(430, 540);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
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
