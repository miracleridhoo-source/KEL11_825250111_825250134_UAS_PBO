package main.java.view;

import javafx.geometry.Insets;
import javafx.print.PageLayout;
import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;

/**
 * Cetak teks monospace (struk / laporan) tanpa TextArea, sehingga tidak ada
 * garis fokus biru, tidak ada scrollbar, dan ukuran otomatis pas dengan isi
 * serta area cetak kertas.
 */
// Class bantu buat cetak teks lewat printer JavaFX. Dipakai buat struk dan laporan.
public final class PrintUtil {
    // Constructor private, semua method-nya static.
    private PrintUtil() { }

    /** Menampilkan jendela cetak, membuka dialog printer, lalu mencetak. */
    // Parameternya: teks yang dicetak, judul jendela, ukuran font, pesan kalau berhasil, dan pesan kalau gagal.
    public static void print(String text, String windowTitle, double fontSize, String successMessage, String failMessage) {
        // Teks dibuat jadi komponen Text dengan font Courier New (monospace) biar sejajar rapi kayak struk.
        Text content = new Text(text.stripTrailing());
        content.setFont(Font.font("Courier New", fontSize));
        content.setFill(Color.BLACK);
        content.setLineSpacing(1.5);

        // Halaman yang mau dicetak: teks dibungkus VBox dengan padding dan latar putih.
        VBox page = new VBox(content);
        page.setPadding(new Insets(10));
        page.setStyle("-fx-background-color: white;");

        // Ukuran halaman mengikuti isi teks.
        double pageW = Math.ceil(content.getLayoutBounds().getWidth()) + 20;
        double pageH = Math.ceil(content.getLayoutBounds().getHeight()) + 20;
        page.setPrefSize(pageW, pageH);
        page.setMinSize(pageW, pageH);
        page.setMaxSize(pageW, pageH);

        // Pembungkus untuk tampilan jendela: tanpa border / ring fokus.
        // ScrollPane dipakai buat nampilin halaman di jendela preview.
        ScrollPane view = new ScrollPane(page);
        view.setFitToWidth(false);
        view.setPannable(true);
        view.setStyle("-fx-background-color: white; -fx-background: white; -fx-padding: 0; -fx-background-insets: 0;"
                + "-fx-focus-color: transparent; -fx-faint-focus-color: transparent;");
        StackPane root = new StackPane(view);
        root.setStyle("-fx-background-color: white; -fx-focus-color: transparent; -fx-faint-focus-color: transparent;");

        // Bikin jendela baru buat nampilin isi cetak, ukurannya dibatasi maksimal 900x800.
        Stage stage = new Stage();
        stage.setTitle(windowTitle);
        stage.setScene(new Scene(root, Math.min(pageW + 24, 900), Math.min(pageH + 8, 800)));
        stage.show();
        root.requestFocus();

        // Bagian cetak ke printer.
        try {
            // PrinterJob = tugas cetak. Hasilnya null kalau nggak ada printer.
            PrinterJob job = PrinterJob.createPrinterJob();
            if (job == null) throw new IllegalStateException("Printer tidak ditemukan. Periksa koneksi printer.");
            // Tampilkan dialog pilih printer. Kalau user batal, tugas cetak dibatalkan dan jendela ditutup.
            if (!job.showPrintDialog(stage)) { job.cancelJob(); stage.close(); return; }

            // Skala agar isi pas di area cetak (tidak terpotong kanan / bawah).
            // Ambil tata letak halaman kertas yang dipilih.
            PageLayout layout = job.getJobSettings().getPageLayout();
            // Hitung skala biar isi muat di area cetak (nggak pernah diperbesar, paling besar 1.0).
            double scale = Math.min(1.0, Math.min(layout.getPrintableWidth() / pageW, layout.getPrintableHeight() / pageH));
            // Terapkan skala sementara ke halaman.
            Scale s = new Scale(scale, scale, 0, 0);
            page.getTransforms().add(s);
            // ok = apakah pencetakan berhasil.
            boolean ok;
            // finally memastikan skala dilepas lagi apa pun hasilnya.
            try {
                ok = job.printPage(layout, page);
            } finally {
                page.getTransforms().remove(s);
            }
            // Kalau berhasil, tugas cetak diselesaikan. Kalau gagal, dibatalkan.
            if (ok) job.endJob(); else job.cancelJob();
            stage.close();
            // Tampilkan dialog hasil: info kalau berhasil, error kalau gagal.
            new Alert(ok ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR, ok ? successMessage : failMessage).showAndWait();
        // Kalau ada error (misal printer nggak ada), jendela ditutup dan error ditampilkan.
        } catch (Exception e) {
            stage.close();
            new Alert(Alert.AlertType.ERROR, e.getMessage() == null ? e.toString() : e.getMessage()).showAndWait();
        }
    }
}
