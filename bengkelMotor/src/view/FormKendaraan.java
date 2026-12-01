package bengkelMotor.src.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import bengkelMotor.src.dao.KendaraanDAO;
import bengkelMotor.src.dao.PelangganDAO;
import bengkelMotor.src.model.Kendaraan;
import bengkelMotor.src.model.Pelanggan;
import java.awt.Dimension;
import java.awt.event.*;
import java.util.List;

public class FormKendaraan extends JPanel {
    JTextField txtId, txtNomorPolisi, txtMerekMotor, txtTipeMotor, txtTahunMotor, txtWarnaMotor, txtCari;
    JComboBox<String> cmbPelanggan;
    JTable table;
    DefaultTableModel model;
    int selectedId = -1;

    public FormKendaraan() {
        setPreferredSize(new Dimension(650, 470));
        setLayout(null);

        JLabel lblId = new JLabel("ID");
        lblId.setBounds(20, 20, 100, 25);
        add(lblId);

        txtId = new JTextField();
        txtId.setBounds(120, 20, 200, 25);
        txtId.setEditable(false);
        add(txtId);

        JLabel lblPelanggan = new JLabel("Pelanggan");
        lblPelanggan.setBounds(20, 60, 100, 25);
        add(lblPelanggan);

        cmbPelanggan = new JComboBox<>();
        cmbPelanggan.setBounds(120, 60, 200, 25);
        add(cmbPelanggan);

        JLabel lblNomorPolisi = new JLabel("No. Polisi");
        lblNomorPolisi.setBounds(20, 100, 100, 25);
        add(lblNomorPolisi);

        txtNomorPolisi = new JTextField();
        txtNomorPolisi.setBounds(120, 100, 200, 25);
        add(txtNomorPolisi);

        JLabel lblMerekMotor = new JLabel("Merek Motor");
        lblMerekMotor.setBounds(20, 140, 100, 25);
        add(lblMerekMotor);

        txtMerekMotor = new JTextField();
        txtMerekMotor.setBounds(120, 140, 200, 25);
        add(txtMerekMotor);

        JLabel lblTipeMotor = new JLabel("Tipe Motor");
        lblTipeMotor.setBounds(20, 180, 100, 25);
        add(lblTipeMotor);

        txtTipeMotor = new JTextField();
        txtTipeMotor.setBounds(120, 180, 200, 25);
        add(txtTipeMotor);

        JLabel lblTahunMotor = new JLabel("Tahun Motor");
        lblTahunMotor.setBounds(20, 220, 100, 25);
        add(lblTahunMotor);

        txtTahunMotor = new JTextField();
        txtTahunMotor.setBounds(120, 220, 200, 25);
        add(txtTahunMotor);

        JLabel lblWarnaMotor = new JLabel("Warna Motor");
        lblWarnaMotor.setBounds(20, 260, 100, 25);
        add(lblWarnaMotor);

        txtWarnaMotor = new JTextField();
        txtWarnaMotor.setBounds(120, 260, 200, 25);
        add(txtWarnaMotor);

        JButton btnSimpan = new JButton("Simpan");
        btnSimpan.setBounds(350, 20, 100, 30);
        add(btnSimpan);

        JButton btnUpdate = new JButton("Update");
        btnUpdate.setBounds(350, 60, 100, 30);
        add(btnUpdate);

        JButton btnDelete = new JButton("Delete");
        btnDelete.setBounds(350, 100, 100, 30);
        add(btnDelete);

        JButton btnBersih = new JButton("Bersih");
        btnBersih.setBounds(350, 140, 100, 30);
        add(btnBersih);

        model = new DefaultTableModel(new String[]{"ID", "ID Pelanggan", "No. Polisi", "Merek", "Tipe", "Tahun", "Warna"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        JScrollPane sp = new JScrollPane(table);
        sp.setBounds(20, 300, 590, 130);
        add(sp);

        JLabel lblCari = new JLabel("Cari");
        lblCari.setBounds(20, 435, 50, 25);
        add(lblCari);

        txtCari = new JTextField();
        txtCari.setBounds(60, 435, 220, 25);
        add(txtCari);

        JButton btnCari = new JButton("Cari");
        btnCari.setBounds(290, 435, 80, 25);
        add(btnCari);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setBounds(380, 435, 100, 25);
        add(btnRefresh);

        loadData();

        // ⬇ Event Simpan
        btnSimpan.addActionListener(e -> {
            if (!validasi()) {
                return;
            }
            Kendaraan kendaraan = new Kendaraan(
                    0,
                    getSelectedPelangganId(),
                    txtNomorPolisi.getText(),
                    txtMerekMotor.getText(),
                    txtTipeMotor.getText(),
                    parseTahun(),
                    txtWarnaMotor.getText());
            KendaraanDAO.insert(kendaraan);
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
            Kendaraan kendaraan = new Kendaraan(
                    selectedId,
                    getSelectedPelangganId(),
                    txtNomorPolisi.getText(),
                    txtMerekMotor.getText(),
                    txtTipeMotor.getText(),
                    parseTahun(),
                    txtWarnaMotor.getText());
            KendaraanDAO.update(kendaraan);
            loadData();
            clearForm();
        });

        // ⬇ Event Table Click
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                selectedId = Integer.parseInt(model.getValueAt(row, 0).toString());
                txtId.setText(model.getValueAt(row, 0).toString());
                selectPelanggan(Integer.parseInt(model.getValueAt(row, 1).toString()));
                txtNomorPolisi.setText(model.getValueAt(row, 2).toString());
                txtMerekMotor.setText(model.getValueAt(row, 3).toString());
                txtTipeMotor.setText(model.getValueAt(row, 4).toString());
                txtTahunMotor.setText(model.getValueAt(row, 5).toString());
                txtWarnaMotor.setText(model.getValueAt(row, 6).toString());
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
                KendaraanDAO.delete(selectedId);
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
        loadPelanggan();
        model.setRowCount(0);
        List<Kendaraan> list = KendaraanDAO.findAll();
        for (Kendaraan k : list) {
            if (!cocok(k.getNomorPolisi(), k.getMerekMotor(), k.getTipeMotor(), k.getWarnaMotor())) {
                continue;
            }
            model.addRow(new Object[]{
                    k.getIdKendaraan(),
                    k.getIdPelanggan(),
                    k.getNomorPolisi(),
                    k.getMerekMotor(),
                    k.getTipeMotor(),
                    k.getTahunMotor(),
                    k.getWarnaMotor()
            });
        }
    }

    private void loadPelanggan() {
        int previous = getSelectedPelangganId();
        cmbPelanggan.removeAllItems();
        List<Pelanggan> list = PelangganDAO.findAll();
        for (Pelanggan p : list) {
            cmbPelanggan.addItem(p.getIdPelanggan() + " - " + p.getNamaPelanggan());
        }
        if (previous != -1) {
            selectPelanggan(previous);
        }
    }

    private void selectPelanggan(int idPelanggan) {
        for (int i = 0; i < cmbPelanggan.getItemCount(); i++) {
            if (parseId(cmbPelanggan.getItemAt(i)) == idPelanggan) {
                cmbPelanggan.setSelectedIndex(i);
                return;
            }
        }
    }

    private int getSelectedPelangganId() {
        Object item = cmbPelanggan.getSelectedItem();
        return item == null ? -1 : parseId(item.toString());
    }

    private int parseId(String item) {
        try {
            return Integer.parseInt(item.split(" - ")[0].trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void clearForm() {
        selectedId = -1;
        txtId.setText("");
        if (cmbPelanggan.getItemCount() > 0) {
            cmbPelanggan.setSelectedIndex(0);
        }
        txtNomorPolisi.setText("");
        txtMerekMotor.setText("");
        txtTipeMotor.setText("");
        txtTahunMotor.setText("");
        txtWarnaMotor.setText("");
        table.clearSelection();
    }

    private boolean validasi() {
        if (getSelectedPelangganId() == -1) {
            JOptionPane.showMessageDialog(this, "Pilih pelanggan dulu (data pelanggan masih kosong?).");
            return false;
        }
        if (txtNomorPolisi.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No. Polisi wajib diisi!");
            return false;
        }
        return true;
    }

    private int parseTahun() {
        try {
            return Integer.parseInt(txtTahunMotor.getText().trim());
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
