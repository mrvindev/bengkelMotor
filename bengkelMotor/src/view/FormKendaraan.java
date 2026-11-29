package bengkelMotor.src.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import bengkelMotor.src.dao.KendaraanDAO;
import bengkelMotor.src.model.Kendaraan;
import java.awt.Dimension;
import java.awt.event.*;
import java.util.List;

public class FormKendaraan extends JPanel {
    JTextField txtId, txtIdPelanggan, txtNomorPolisi, txtMerekMotor, txtTipeMotor, txtTahunMotor, txtWarnaMotor;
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

        JLabel lblIdPelanggan = new JLabel("ID Pelanggan");
        lblIdPelanggan.setBounds(20, 60, 100, 25);
        add(lblIdPelanggan);

        txtIdPelanggan = new JTextField();
        txtIdPelanggan.setBounds(120, 60, 200, 25);
        add(txtIdPelanggan);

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
        sp.setBounds(20, 300, 590, 150);
        add(sp);

        loadData();

        // ⬇ Event Simpan
        btnSimpan.addActionListener(e -> {
            if (!validasi()) {
                return;
            }
            Kendaraan kendaraan = new Kendaraan(
                    0,
                    Integer.parseInt(txtIdPelanggan.getText().trim()),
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
                    Integer.parseInt(txtIdPelanggan.getText().trim()),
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
                txtIdPelanggan.setText(model.getValueAt(row, 1).toString());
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
    }

    private void loadData() {
        model.setRowCount(0);
        List<Kendaraan> list = KendaraanDAO.findAll();
        for (Kendaraan k : list) {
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

    private void clearForm() {
        selectedId = -1;
        txtId.setText("");
        txtIdPelanggan.setText("");
        txtNomorPolisi.setText("");
        txtMerekMotor.setText("");
        txtTipeMotor.setText("");
        txtTahunMotor.setText("");
        txtWarnaMotor.setText("");
        table.clearSelection();
    }

    private boolean validasi() {
        if (txtIdPelanggan.getText().trim().isEmpty() || txtNomorPolisi.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID Pelanggan dan No. Polisi wajib diisi!");
            return false;
        }
        try {
            Integer.parseInt(txtIdPelanggan.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "ID Pelanggan harus berupa angka!");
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
}
