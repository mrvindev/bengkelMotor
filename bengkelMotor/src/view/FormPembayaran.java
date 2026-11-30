package bengkelMotor.src.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import bengkelMotor.src.dao.PembayaranDAO;
import bengkelMotor.src.model.Pembayaran;
import java.awt.Dimension;
import java.awt.event.*;
import java.time.LocalDate;
import java.util.List;

public class FormPembayaran extends JPanel {
    JTextField txtId, txtIdServis, txtTanggal, txtTotal;
    JComboBox<String> cmbMetode, cmbStatus;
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

        JLabel lblIdServis = new JLabel("ID Servis");
        lblIdServis.setBounds(20, 50, 100, 25);
        add(lblIdServis);

        txtIdServis = new JTextField();
        txtIdServis.setBounds(120, 50, 200, 25);
        add(txtIdServis);

        JLabel lblTanggal = new JLabel("Tanggal (yyyy-mm-dd)");
        lblTanggal.setBounds(20, 80, 100, 25);
        add(lblTanggal);

        txtTanggal = new JTextField();
        txtTanggal.setBounds(120, 80, 200, 25);
        add(txtTanggal);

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

        model = new DefaultTableModel(new String[]{"ID", "ID Servis", "Tanggal", "Metode", "Total", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        JScrollPane sp = new JScrollPane(table);
        sp.setBounds(20, 220, 590, 180);
        add(sp);

        loadData();

        // ⬇ Event Simpan
        btnSimpan.addActionListener(e -> {
            if (!validasi()) {
                return;
            }
            Pembayaran pembayaran = new Pembayaran(
                    0,
                    Integer.parseInt(txtIdServis.getText().trim()),
                    LocalDate.parse(txtTanggal.getText().trim()),
                    Pembayaran.MetodePembayaran.fromLabel(cmbMetode.getSelectedItem().toString()),
                    parseTotal(),
                    Pembayaran.StatusPembayaran.fromLabel(cmbStatus.getSelectedItem().toString()));
            PembayaranDAO.insert(pembayaran);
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
                    Integer.parseInt(txtIdServis.getText().trim()),
                    LocalDate.parse(txtTanggal.getText().trim()),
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
                txtIdServis.setText(model.getValueAt(row, 1).toString());
                txtTanggal.setText(model.getValueAt(row, 2).toString());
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
    }

    private void loadData() {
        model.setRowCount(0);
        List<Pembayaran> list = PembayaranDAO.findAll();
        for (Pembayaran p : list) {
            model.addRow(new Object[]{
                    p.getIdPembayaran(),
                    p.getIdServis(),
                    p.getTanggalPembayaran(),
                    p.getMetodePembayaran().getLabel(),
                    p.getTotalPembayaran(),
                    p.getStatusPembayaran().getLabel()
            });
        }
    }

    private void clearForm() {
        selectedId = -1;
        txtId.setText("");
        txtIdServis.setText("");
        txtTanggal.setText("");
        cmbMetode.setSelectedIndex(0);
        txtTotal.setText("");
        cmbStatus.setSelectedIndex(0);
        table.clearSelection();
    }

    private boolean validasi() {
        if (txtIdServis.getText().trim().isEmpty() || txtTanggal.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID Servis dan Tanggal wajib diisi!");
            return false;
        }
        try {
            Integer.parseInt(txtIdServis.getText().trim());
            LocalDate.parse(txtTanggal.getText().trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Format ID / Tanggal tidak valid!");
            return false;
        }
        return true;
    }

    private double parseTotal() {
        try {
            return Double.parseDouble(txtTotal.getText().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
