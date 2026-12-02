package main.java.controller;

import java.time.LocalDate;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextArea;
import main.java.database.OrderDAO;
import main.java.view.PrintUtil;

// Controller halaman Laporan Penjualan (sales_report.fxml): pilih tanggal, lihat rekap, dan cetak.
public class SalesReportFxController {
    // Pemilih tanggal dan area teks buat preview laporan, tersambung ke FXML.
    @FXML private DatePicker reportDatePicker;
    @FXML private TextArea reportPreview;

    // DAO yang bikin teks laporan penjualan.
    private final OrderDAO dao = new OrderDAO();

    // Otomatis jalan pas halaman dibuka: tanggal diisi hari ini dan laporannya langsung ditampilkan.
    @FXML
    private void initialize() {
        reportDatePicker.setValue(LocalDate.now());
        preview();
    }

    @FXML
    // Handler tombol Preview: ambil tanggal terpilih lalu tampilkan laporannya.
    private void preview() {
        try {
            LocalDate date = reportDatePicker.getValue();
            // Kalau tanggal belum dipilih, kasih pesan error.
            if (date == null) throw new IllegalArgumentException("Pilih tanggal laporan terlebih dahulu.");
            // Laporan dibuat dari database lalu ditampilkan di area teks.
            reportPreview.setText(dao.getDailySalesReport(date));
        } catch (Exception e) { error(e); }
    }

    @FXML
    // Handler tombol Cetak.
    private void print() {
        try {
            // Perbarui preview dulu biar yang dicetak sesuai tanggal terbaru.
            preview();
            String report = reportPreview.getText();
            // Cegah cetak kalau laporannya kosong.
            if (report == null || report.isBlank()) throw new IllegalStateException("Laporan belum tersedia.");

            // Buka jendela cetak lewat PrintUtil (isi laporan, judul, ukuran font, pesan berhasil, pesan gagal).
            PrintUtil.print(report, "Laporan Penjualan TEAJI - " + reportDatePicker.getValue(), 10,
                    "Laporan berhasil dikirim ke printer.", "Laporan gagal dicetak.");
        } catch (Exception e) { error(e); }
    }

    // Tampilkan dialog error, kalau pesannya kosong pakai teks dari exception.
    private void error(Exception e) {
        new Alert(Alert.AlertType.ERROR, e.getMessage() == null ? e.toString() : e.getMessage()).showAndWait();
    }
}
