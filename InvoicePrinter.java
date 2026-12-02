package main.java.database;

import main.java.model.Order;
import main.java.model.OrderItem;
import java.awt.Desktop;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Locale;

// Bikin dan buka struk dalam bentuk file HTML. Semua method-nya static, jadi nggak perlu bikin objek.
public final class InvoicePrinter {
    // Constructor private biar class ini nggak bisa dibuat objeknya.
    private InvoicePrinter() {}

    // Bikin file HTML struk dari sebuah order, lalu balikin lokasi filenya.
    public static Path createHtml(Order order) throws IOException {
        // Hitung ulang total biar angka di struk akurat.
        order.hitungTotal();
        // Bagian atas HTML (head, gaya CSS, judul) ditulis dulu, sisanya ditambahkan di bawah pakai append.
        StringBuilder html = new StringBuilder("""
<!doctype html>
<html lang="id">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Struk TEAJI</title>
<style>
*{box-sizing:border-box}body{font-family:Arial,sans-serif;width:360px;margin:18px auto;padding:8px;color:#203b31;font-size:12px}
h1{text-align:center;letter-spacing:4px;margin:0;font-size:28px;color:#214b3b}.tag{text-align:center;margin:3px 0 14px;color:#9b7a3d;font-size:10px;letter-spacing:1px}
hr{border:0;border-top:1px dashed #777;margin:10px 0}.row{display:flex;justify-content:space-between;gap:12px;margin:5px 0}.row span:last-child{text-align:right}.muted{color:#666;font-size:10px;line-height:1.45}.section{font-weight:bold;margin:10px 0 6px;color:#214b3b}.item{margin:10px 0;line-height:1.45}.item-name{font-weight:bold}.item-detail{font-size:11px;color:#555}.total{font-size:17px;font-weight:bold;color:#214b3b;margin-top:9px}.center{text-align:center}
@media print{body{width:72mm;margin:0 auto;padding:3mm;font-size:11px}@page{size:auto;margin:4mm}}
</style>
</head>
<body>
<h1>TEAJI</h1><div class="tag">TEA • ORDER • EXPERIENCE</div><div class="center"><b>PAYMENT RECEIPT</b></div><hr>
""");
        // Info transaksi: nomor struk, kode order, tanggal, antrian, cabang, pelanggan, member, tipe order, dan kasir.
        row(html, "Receipt No", order.getReceiptNo());
        row(html, "Order ID", order.getOrderID());
        row(html, "Tanggal", order.getTanggal());
        row(html, "Queue No", String.valueOf(order.getQueueNo()));
        row(html, "Cabang", order.getCabang() == null ? "" : order.getCabang().getNama());
        // Alamat cabang. esc() dipakai buat ngamanin karakter khusus HTML.
        html.append("<div class='muted'>").append(esc(order.getCabang() == null ? "" : order.getCabang().getAlamat())).append("</div>");
        row(html, "Customer", order.getNamaPelanggan());
        row(html, "Member", order.getMemberText());
        row(html, "Order Type", order.getTypeOrder());
        row(html, "Cashier", order.getKasirText());
        // Bagian daftar pesanan.
        html.append("<hr><div class='section'>ORDER DETAILS</div>");
        // Perulangan: tulis tiap item (nama minuman, detail, jumlah, dan harga).
        for (OrderItem item : order.getListItem()) {
            html.append("<div class='item'><div class='item-name'>").append(esc(item.getMinuman().getNama())).append("</div>")
                .append("<div class='item-detail'>").append(esc(item.getDetail())).append("</div>")
                .append("<div class='row'><span>Qty ").append(item.getJumlah()).append("</span><b>Rp ").append(money(item.getHarga())).append("</b></div></div>");
        }
        // Bagian ringkasan pembayaran.
        html.append("<hr>");
        row(html, "Subtotal", "Rp " + money(order.getSubtotal()));
        // Baris diskon dan reward cuma muncul kalau ada.
        if (order.getDiscount() > 0) row(html, "Discount", "-Rp " + money(order.getDiscount()));
        if (!order.getRewardSummary().isBlank()) row(html, "Reward", order.getRewardSummary());
        html.append("<div class='row total'><span>TOTAL</span><span>Rp ").append(money(order.getTotal())).append("</span></div>");
        row(html, "Payment", order.getMetodePembayaran());
        row(html, "Paid", "Rp " + money(order.getPembayaran()));
        // Kembalian cuma ditampilkan kalau bayarnya Cash.
        if ("Cash".equalsIgnoreCase(order.getMetodePembayaran())) row(html, "Change", "Rp " + money(order.hitungJumlahKembalian()));
        // Info level dan stamp member, cuma ada kalau transaksinya pakai member.
        if (order.getMember() != null) {
            html.append("<hr><div class='section'>MEMBER REWARD</div>");
            row(html, "Level", order.getMember().getReward().getLevel() + " (" + order.getMember().getReward().getNamaLevel() + ")");
            row(html, "Stamp", order.getMember().getReward().getProgressText());
        }
        // Penutup struk.
        html.append("<hr><p class='center muted'>Thank you for choosing TEAJI!<br>Tea time, anytime.</p></body></html>");
        // File disimpan di folder "invoice" (dibuat kalau belum ada) dengan nama invoice-nomorStruk.html.
        Path directory = Paths.get("invoice");
        Files.createDirectories(directory);
        Path file = directory.resolve("invoice-" + safe(order.getReceiptNo()) + ".html");
        // Tulis isi HTML ke file pakai encoding UTF-8.
        Files.writeString(file, html.toString(), StandardCharsets.UTF_8);
        return file;
    }

    // Bikin file struk lalu buka di aplikasi bawaan komputer (biasanya browser), dari situ bisa diprint.
    public static void print(Order order) throws IOException {
        Path file = createHtml(order);
        // Kalau komputer nggak mendukung buka file otomatis, lempar error yang menyebutkan lokasi filenya.
        if (!Desktop.isDesktopSupported()) throw new IOException("Desktop tidak tersedia. Struk sudah dibuat: " + file.toAbsolutePath());
        Desktop.getDesktop().open(file.toFile());
    }

    // Method bantu buat nulis satu baris "label ... nilai" di HTML.
    private static void row(StringBuilder html, String key, String value) {
        html.append("<div class='row'><span>").append(esc(key)).append("</span><span>").append(esc(value)).append("</span></div>");
    }
    // Format angka jadi gaya rupiah pakai titik pemisah ribuan.
    private static String money(double value) { return String.format(Locale.US, "%,.0f", value).replace(',', '.'); }
    // Bersihin nomor struk supaya aman jadi nama file (karakter selain huruf, angka, titik, garis diganti "_").
    private static String safe(String value) { return value == null ? String.valueOf(System.currentTimeMillis()) : value.replaceAll("[^a-zA-Z0-9._-]", "_"); }
    // Ganti karakter khusus HTML (&, <, >, ") supaya nggak merusak tampilan atau dianggap tag.
    private static String esc(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
