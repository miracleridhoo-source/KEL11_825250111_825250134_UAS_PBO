package main.java.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import main.java.database.OrderDAO;
import main.java.model.Order;
import main.java.view.PrintUtil;

// Controller untuk halaman Invoice/Struk (invoice_form.fxml). Isinya event handler tombol Preview dan Cetak.
public class InvoiceFxController {
    // Kolom input kode order dan kolom nomor struk, ditandai @FXML supaya nyambung ke komponen di file FXML.
    @FXML private TextField orderIdField, receiptField;
    // Area teks buat nampilin isi struk.
    @FXML private TextArea invoicePreview;

    // DAO buat nyari order di database.
    private final OrderDAO dao = new OrderDAO();

    // Handler tombol Preview: ambil order, lalu tampilkan teks struknya.
    @FXML
    private void preview() {
        try {
            // Cari order dari kode yang diketik (error kalau kosong atau nggak ketemu).
            Order order = loadOrder();
            // Isi nomor struk otomatis dari data order.
            receiptField.setText(order.getReceiptNo());
            // Tampilkan teks struk di area preview.
            invoicePreview.setText(order.getReceiptText());
        // Kalau ada error apa pun, tampilkan lewat dialog error.
        } catch (Exception e) { error(e); }
    }

    // Handler tombol Cetak: sama kayak preview, tapi lanjut ke printer.
    @FXML
    private void print() {
        try {
            Order order = loadOrder();
            receiptField.setText(order.getReceiptNo());
            // Teks struk disimpan dulu biar dipakai buat preview dan cetak.
            String receipt = order.getReceiptText();
            invoicePreview.setText(receipt);

            // Buka jendela cetak lewat PrintUtil. Parameternya isi struk, judul jendela, ukuran font, pesan berhasil, dan pesan gagal.
            PrintUtil.print(receipt, "Struk TEAJI - " + order.getReceiptNo(), 10,
                    "Struk berhasil dikirim ke printer.", "Struk gagal dicetak.");
        } catch (Exception e) { error(e); }
    }

    // Method bantu: baca kode order dari input lalu cari di database.
    private Order loadOrder() throws Exception {
        // Ambil teks kode order, aman dari null, dan spasi di pinggir dibuang.
        String orderCode = orderIdField.getText() == null ? "" : orderIdField.getText().trim();
        // Kalau kosong, minta user ngisi dulu.
        if (orderCode.isEmpty()) throw new IllegalArgumentException("Masukkan Order ID terlebih dahulu.");
        // Cari order, kalau nggak ada lempar error "Order tidak ditemukan".
        return dao.findByCode(orderCode)
                .orElseThrow(() -> new IllegalArgumentException("Order tidak ditemukan: " + orderCode));
    }

    // Tampilkan error. Kalau pesan error kosong, pakai teks dari exception-nya.
    private void error(Exception e) {
        new Alert(Alert.AlertType.ERROR, e.getMessage() == null ? e.toString() : e.getMessage()).showAndWait();
    }
}
