package bengkelMotor.src.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import bengkelMotor.src.dao.LayananDAO;
import bengkelMotor.src.model.Layanan;
import java.awt.Dimension;
import java.awt.event.*;
import java.util.List;

public class FormLayanan extends JPanel {
    JTextField txtId, txtNama, txtDeskripsi, txtHarga, txtCari;
    JTable table;
    DefaultTableModel model;
    int selectedId = -1;

    public FormLayanan() {
        setPreferredSize(new Dimension(650, 420));
        setLayout(null);

        JLabel lblId = new JLabel("ID");
        lblId.setBounds(20, 20, 100, 25);
        add(lblId);

        txtId = new JTextField();
        txtId.setBounds(120, 20, 200, 25);
        txtId.setEditable(false);
        add(txtId);

        JLabel lblNama = new JLabel("Nama Layanan");
        lblNama.setBounds(20, 60, 100, 25);
        add(lblNama);

        txtNama = new JTextField();
        txtNama.setBounds(120, 60, 200, 25);
        add(txtNama);

        JLabel lblDeskripsi = new JLabel("Deskripsi");
        lblDeskripsi.setBounds(20, 100, 100, 25);
        add(lblDeskripsi);

        txtDeskripsi = new JTextField();
        txtDeskripsi.setBounds(120, 100, 200, 25);
        add(txtDeskripsi);

        JLabel lblHarga = new JLabel("Harga");
        lblHarga.setBounds(20, 140, 100, 25);
        add(lblHarga);

        txtHarga = new JTextField();
        txtHarga.setBounds(120, 140, 200, 25);
        add(txtHarga);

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

        model = new DefaultTableModel(new String[]{"ID", "Nama Layanan", "Deskripsi", "Harga"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        JScrollPane sp = new JScrollPane(table);
        sp.setBounds(20, 200, 590, 155);
        add(sp);

        JLabel lblCari = new JLabel("Cari");
        lblCari.setBounds(20, 360, 50, 25);
        add(lblCari);

        txtCari = new JTextField();
        txtCari.setBounds(60, 360, 220, 25);
        add(txtCari);

        JButton btnCari = new JButton("Cari");
        btnCari.setBounds(290, 360, 80, 25);
        add(btnCari);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setBounds(380, 360, 100, 25);
        add(btnRefresh);

        loadData();

        // ⬇ Event Simpan
        btnSimpan.addActionListener(e -> {
            if (txtNama.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama layanan tidak boleh kosong!");
                return;
            }
            Layanan layanan = new Layanan(
                    0,
                    txtNama.getText(),
                    txtDeskripsi.getText(),
                    parseHarga());
            LayananDAO.insert(layanan);
            loadData();
            clearForm();
        });

        // ⬇ Event Update
        btnUpdate.addActionListener(e -> {
            if (selectedId == -1) {
                JOptionPane.showMessageDialog(this, "Pilih data di tabel dulu!");
                return;
            }
            Layanan layanan = new Layanan(
                    selectedId,
                    txtNama.getText(),
                    txtDeskripsi.getText(),
                    parseHarga());
            LayananDAO.update(layanan);
            loadData();
            clearForm();
        });

        // ⬇ Event Table Click
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                selectedId = Integer.parseInt(model.getValueAt(row, 0).toString());
                txtId.setText(model.getValueAt(row, 0).toString());
                txtNama.setText(model.getValueAt(row, 1).toString());
                txtDeskripsi.setText(model.getValueAt(row, 2).toString());
                txtHarga.setText(model.getValueAt(row, 3).toString());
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
                LayananDAO.delete(selectedId);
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
        model.setRowCount(0);
        List<Layanan> list = LayananDAO.findAll();
        for (Layanan l : list) {
            if (!cocok(l.getNamaLayanan(), l.getDeskripsi())) {
                continue;
            }
            model.addRow(new Object[]{
                    l.getIdLayanan(),
                    l.getNamaLayanan(),
                    l.getDeskripsi(),
                    formatRupiah(l.getHargaLayanan())
            });
        }
    }

    private void clearForm() {
        selectedId = -1;
        txtId.setText("");
        txtNama.setText("");
        txtDeskripsi.setText("");
        txtHarga.setText("");
        table.clearSelection();
    }

    private double parseHarga() {
        return parseRupiah(txtHarga.getText());
    }

    private String formatRupiah(double nilai) {
        return "Rp " + String.format("%,.0f", nilai).replace(',', '.');
    }

    //method parse rupiah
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
