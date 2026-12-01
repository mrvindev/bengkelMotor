package bengkelMotor.src.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import bengkelMotor.src.dao.PelangganDAO;
import bengkelMotor.src.model.Pelanggan;
import java.awt.Dimension;
import java.awt.event.*;
import java.util.List;

public class FormPelanggan extends JPanel {
    JTextField txtId, txtNama, txtAlamat, txtNoTelp, txtCari;
    JComboBox<String> cmbJenisKelamin;
    JTable table;
    DefaultTableModel model;
    int selectedId = -1;

    public FormPelanggan() {
        setPreferredSize(new Dimension(650, 420));
        setLayout(null);

        JLabel lblId = new JLabel("ID");
        lblId.setBounds(20, 20, 100, 25);
        add(lblId);

        txtId = new JTextField();
        txtId.setBounds(120, 20, 200, 25);
        txtId.setEditable(false);
        add(txtId);

        JLabel lblNama = new JLabel("Nama");
        lblNama.setBounds(20, 60, 100, 25);
        add(lblNama);

        txtNama = new JTextField();
        txtNama.setBounds(120, 60, 200, 25);
        add(txtNama);

        JLabel lblJenisKelamin = new JLabel("Jenis Kelamin");
        lblJenisKelamin.setBounds(20, 100, 100, 25);
        add(lblJenisKelamin);

        cmbJenisKelamin = new JComboBox<>(new String[]{"Laki-laki", "Perempuan"});
        cmbJenisKelamin.setBounds(120, 100, 200, 25);
        add(cmbJenisKelamin);

        JLabel lblAlamat = new JLabel("Alamat");
        lblAlamat.setBounds(20, 140, 100, 25);
        add(lblAlamat);

        txtAlamat = new JTextField();
        txtAlamat.setBounds(120, 140, 200, 25);
        add(txtAlamat);

        JLabel lblNoTelp = new JLabel("No. Telp");
        lblNoTelp.setBounds(20, 180, 100, 25);
        add(lblNoTelp);

        txtNoTelp = new JTextField();
        txtNoTelp.setBounds(120, 180, 200, 25);
        add(txtNoTelp);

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

        model = new DefaultTableModel(new String[]{"ID", "Nama", "Jenis Kelamin", "Alamat", "No. Telp"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        JScrollPane sp = new JScrollPane(table);
        sp.setBounds(20, 220, 590, 150);
        add(sp);

        JLabel lblCari = new JLabel("Cari");
        lblCari.setBounds(20, 375, 50, 25);
        add(lblCari);

        txtCari = new JTextField();
        txtCari.setBounds(60, 375, 220, 25);
        add(txtCari);

        JButton btnCari = new JButton("Cari");
        btnCari.setBounds(290, 375, 80, 25);
        add(btnCari);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setBounds(380, 375, 100, 25);
        add(btnRefresh);

        loadData();

        // ⬇ Event Simpan
        btnSimpan.addActionListener(e -> {
            if (txtNama.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama tidak boleh kosong!");
                return;
            }
            Pelanggan pelanggan = new Pelanggan(
                    0,
                    txtNama.getText(),
                    getJenisKelamin(),
                    txtAlamat.getText(),
                    txtNoTelp.getText());
            PelangganDAO.insert(pelanggan);
            loadData();
            clearForm();
        });

        // ⬇ Event Update
        btnUpdate.addActionListener(e -> {
            if (selectedId == -1) {
                JOptionPane.showMessageDialog(this, "Pilih data di tabel dulu!");
                return;
            }
            Pelanggan pelanggan = new Pelanggan(
                    selectedId,
                    txtNama.getText(),
                    getJenisKelamin(),
                    txtAlamat.getText(),
                    txtNoTelp.getText());
            PelangganDAO.update(pelanggan);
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
                cmbJenisKelamin.setSelectedItem(model.getValueAt(row, 2).toString());
                txtAlamat.setText(model.getValueAt(row, 3).toString());
                txtNoTelp.setText(model.getValueAt(row, 4).toString());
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
                PelangganDAO.delete(selectedId);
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
        List<Pelanggan> list = PelangganDAO.findAll();
        for (Pelanggan p : list) {
            if (!cocok(p.getNamaPelanggan(), p.getAlamat(), p.getNoTelp())) {
                continue;
            }
            model.addRow(new Object[]{
                    p.getIdPelanggan(),
                    p.getNamaPelanggan(),
                    labelJenisKelamin(p.getJenisKelamin()),
                    p.getAlamat(),
                    p.getNoTelp()
            });
        }
    }

    private void clearForm() {
        selectedId = -1;
        txtId.setText("");
        txtNama.setText("");
        cmbJenisKelamin.setSelectedIndex(0);
        txtAlamat.setText("");
        txtNoTelp.setText("");
        table.clearSelection();
    }

    private Pelanggan.JenisKelamin getJenisKelamin() {
        return cmbJenisKelamin.getSelectedIndex() == 1
                ? Pelanggan.JenisKelamin.PEREMPUAN
                : Pelanggan.JenisKelamin.LAKI_LAKI;
    }

    private String labelJenisKelamin(Pelanggan.JenisKelamin jenisKelamin) {
        return jenisKelamin == Pelanggan.JenisKelamin.PEREMPUAN ? "Perempuan" : "Laki-laki";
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
