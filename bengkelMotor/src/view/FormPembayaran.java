package bengkelMotor.src.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import bengkelMotor.src.dao.PembayaranDAO;
import bengkelMotor.src.dao.ServisDAO;
import bengkelMotor.src.model.Pembayaran;
import bengkelMotor.src.model.Servis;
import java.awt.Dimension;
import java.awt.event.*;
import java.time.LocalDate;
import java.util.List;

public class FormPembayaran extends JPanel {
    JTextField txtId, txtTotal;
    JComboBox<String> cmbServis, cmbMetode, cmbStatus;
    JSpinner spTanggal;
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
    }

    private void loadData() {
        loadServis();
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

    private void loadServis() {
        int previous = getSelectedServisId();
        cmbServis.removeAllItems();
        for (Servis s : ServisDAO.findAll()) {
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
        try {
            return Double.parseDouble(txtTotal.getText().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public void refresh() {
        loadData();
    }
}
