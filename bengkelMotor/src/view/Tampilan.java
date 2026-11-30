package bengkelMotor.src.view;

import javax.swing.*;

public class Tampilan extends JFrame {
    JTabbedPane tabbedPane;

    public Tampilan() {
        setTitle("Aplikasi Bengkel Motor");
        setSize(720, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Pelanggan", new FormPelanggan());
        tabbedPane.addTab("Karyawan", new FormKaryawan());
        tabbedPane.addTab("Kendaraan", new FormKendaraan());
        tabbedPane.addTab("Layanan", new FormLayanan());
        tabbedPane.addTab("Servis", new FormServis());
        tabbedPane.addTab("Pembayaran", new FormPembayaran());

        tabbedPane.addChangeListener(e -> {
            Object selected = tabbedPane.getSelectedComponent();
            if (selected instanceof FormKendaraan) {
                ((FormKendaraan) selected).refresh();
            } else if (selected instanceof FormServis) {
                ((FormServis) selected).refresh();
            } else if (selected instanceof FormPembayaran) {
                ((FormPembayaran) selected).refresh();
            }
        });

        add(tabbedPane);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Tampilan().setVisible(true));
    }
}
