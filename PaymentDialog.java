package main.java.view;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Window;
import main.java.service.Pembayaran;
import main.java.service.PembayaranCash;
import main.java.service.PembayaranQris;

/**
 * Pop up pembayaran. Tampilannya mengikuti jenis pembayaran:
 * QRIS menampilkan QR code, Cash menampilkan ikon uang tunai beserta nominalnya.
 * Class ini hanya mengurus tampilan; aturan pembayaran ada di service Pembayaran.
 */
public final class PaymentDialog {
    private static final String CSS = "/main/resources/css/style.css";
    private static final int QR_PIXELS = 240;

    private PaymentDialog() {}

    /**
     * Menampilkan pop up sesuai jenis pembayaran dan menunggu kasir.
     * @return true kalau pembayaran dikonfirmasi, false kalau dibatalkan.
     *         Untuk Cash, uang yang diterima sudah tersimpan di objek pembayaran.
     */
    public static boolean tampilkan(Window owner, Pembayaran pembayaran) {
        if (pembayaran instanceof PembayaranQris qris) return tampilkanQris(owner, qris);
        if (pembayaran instanceof PembayaranCash cash) return tampilkanCash(owner, cash);
        throw new IllegalArgumentException("Metode pembayaran tidak dikenal: " + pembayaran.getMetode());
    }

    // ---------------------------------------------------------------- QRIS
    private static boolean tampilkanQris(Window owner, PembayaranQris qris) {
        Dialog<ButtonType> dialog = buatDialog(owner, "Pembayaran QRIS");

        VBox isi = new VBox(12);
        isi.setAlignment(Pos.CENTER);
        isi.setPadding(new Insets(18, 26, 8, 26));

        HBox judul = new HBox(10, gambar("illustrations/qris.png", 44), teks("Pembayaran QRIS", "payment-title"));
        judul.setAlignment(Pos.CENTER);

        Label labelTotal = teks("Total pembayaran", "payment-caption");
        Label nominal = teks(Pembayaran.formatRupiah(qris.getTotal()), "payment-amount");

        // Bingkai putih supaya QR mudah dipindai walau tema aplikasi berwarna krem.
        StackPane bingkai = new StackPane(gambarQr(qris.buatPayload()));
        bingkai.getStyleClass().add("qris-frame");
        bingkai.setMaxWidth(QR_PIXELS + 28);

        Label petunjuk = teks("Scan QR dengan aplikasi e-wallet atau mobile banking pelanggan.\n"
                + "Tekan \"Pembayaran Diterima\" setelah pelanggan selesai membayar.", "hint-text");
        petunjuk.setWrapText(true);
        petunjuk.setAlignment(Pos.CENTER);
        petunjuk.setMaxWidth(340);
        Label referensi = teks("Order: " + qris.getKodeOrder(), "payment-reference");

        isi.getChildren().addAll(judul, labelTotal, nominal, bingkai, petunjuk, referensi);
        dialog.getDialogPane().setContent(isi);

        ButtonType diterima = new ButtonType("Pembayaran Diterima", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(diterima, ButtonType.CANCEL);
        gayaTombol(dialog, diterima, "button-checkout");
        return dialog.showAndWait().filter(b -> b == diterima).isPresent();
    }

    // Menggambar QR code ke Canvas. Satu modul = satu kotak hitam.
    private static Canvas gambarQr(String payload) {
        QrCodeGenerator qr = QrCodeGenerator.encodeText(payload);
        int sel = Math.max(1, QR_PIXELS / qr.getSize());
        double sisi = (double) sel * qr.getSize();
        Canvas canvas = new Canvas(sisi, sisi);
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(Color.WHITE);
        g.fillRect(0, 0, sisi, sisi);
        g.setFill(Color.BLACK);
        for (int y = 0; y < qr.getSize(); y++)
            for (int x = 0; x < qr.getSize(); x++)
                if (qr.isDark(x, y)) g.fillRect((double) x * sel, (double) y * sel, sel, sel);
        return canvas;
    }

    // ---------------------------------------------------------------- CASH
    private static boolean tampilkanCash(Window owner, PembayaranCash cash) {
        Dialog<ButtonType> dialog = buatDialog(owner, "Pembayaran Tunai");

        VBox isi = new VBox(12);
        isi.setAlignment(Pos.CENTER);
        isi.setPadding(new Insets(18, 26, 8, 26));

        Label judul = teks("Pembayaran Tunai", "payment-title");
        Label labelTotal = teks("Total yang harus dibayar", "payment-caption");
        Label nominal = teks(Pembayaran.formatRupiah(cash.getTotal()), "payment-amount");

        TextField input = new TextField();
        input.setPromptText("Uang diterima, contoh 100000");
        input.setMaxWidth(260);
        input.setAlignment(Pos.CENTER);
        if (cash.getUangDiterima() > 0) input.setText(String.valueOf((long) cash.getUangDiterima()));

        // Tombol pintas nominal umum supaya kasir tidak perlu mengetik.
        HBox cepat = new HBox(8);
        cepat.setAlignment(Pos.CENTER);
        cepat.getChildren().add(tombolCepat("Uang Pas", input, cash.getTotal()));
        for (long pecahan : new long[] {50_000L, 100_000L}) {
            if (pecahan >= cash.getTotal()) cepat.getChildren().add(tombolCepat(String.format("%,d", pecahan).replace(',', '.'), input, pecahan));
        }

        Label kembalian = teks("", "payment-change");

        isi.getChildren().addAll(gambar("illustrations/cash.png", 112), judul, labelTotal, nominal, input, cepat, kembalian);
        dialog.getDialogPane().setContent(isi);

        ButtonType konfirmasi = new ButtonType("Terima Pembayaran", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(konfirmasi, ButtonType.CANCEL);
        Button tombolOk = gayaTombol(dialog, konfirmasi, "button-checkout");

        // Setiap angka berubah: hitung ulang kembalian dan aktifkan tombol hanya kalau uangnya cukup.
        Runnable perbarui = () -> {
            cash.setUangDiterima(PembayaranCash.parseNominal(input.getText()));
            kembalian.getStyleClass().removeAll("payment-change-ok", "payment-change-bad");
            if (cash.getUangDiterima() <= 0) {
                kembalian.setText("Masukkan uang yang diterima");
                kembalian.getStyleClass().add("payment-change-bad");
                tombolOk.setDisable(true);
            } else if (cash.isLunas()) {
                kembalian.setText("Kembalian: " + Pembayaran.formatRupiah(cash.getKembalian()));
                kembalian.getStyleClass().add("payment-change-ok");
                tombolOk.setDisable(false);
            } else {
                kembalian.setText("Uang kurang " + Pembayaran.formatRupiah(cash.getTotal() - cash.getUangDiterima()));
                kembalian.getStyleClass().add("payment-change-bad");
                tombolOk.setDisable(true);
            }
        };
        input.textProperty().addListener((o, lama, baru) -> perbarui.run());
        perbarui.run();
        Platform.runLater(input::requestFocus);

        boolean ok = dialog.showAndWait().filter(b -> b == konfirmasi).isPresent();
        if (!ok) cash.setUangDiterima(0);
        return ok;
    }

    private static Button tombolCepat(String teks, TextField input, double nilai) {
        Button b = new Button(teks);
        b.getStyleClass().add("button-secondary");
        b.setOnAction(e -> input.setText(String.valueOf((long) Math.ceil(nilai))));
        return b;
    }

    // ---------------------------------------------------------------- Pembantu
    private static Dialog<ButtonType> buatDialog(Window owner, String judul) {
        Dialog<ButtonType> dialog = new Dialog<>();
        if (owner != null) dialog.initOwner(owner);
        dialog.setTitle(judul);
        dialog.setHeaderText(null);
        dialog.setGraphic(null);
        var css = PaymentDialog.class.getResource(CSS);
        if (css != null) dialog.getDialogPane().getStylesheets().add(css.toExternalForm());
        dialog.getDialogPane().getStyleClass().add("payment-dialog");
        return dialog;
    }

    private static Button gayaTombol(Dialog<ButtonType> dialog, ButtonType tipe, String kelasCss) {
        Node node = dialog.getDialogPane().lookupButton(tipe);
        Button tombol = (Button) node;
        tombol.getStyleClass().add(kelasCss);
        return tombol;
    }

    private static Label teks(String isi, String kelasCss) {
        Label l = new Label(isi);
        l.getStyleClass().add(kelasCss);
        return l;
    }

    private static ImageView gambar(String path, double ukuran) {
        ImageView v = new ImageView(UiAssets.image(path));
        v.setFitWidth(ukuran);
        v.setFitHeight(ukuran);
        v.setPreserveRatio(true);
        return v;
    }
}
