package main.java.service;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Abstraksi metode pembayaran. Setiap metode (Cash, QRIS) mewarisi class ini dan
 * mengisi aturannya sendiri (polymorphism), sehingga controller cukup memakai
 * tipe Pembayaran tanpa peduli metode apa yang dipilih.
 */
public abstract class Pembayaran {
    public static final String CASH = "Cash";
    public static final String QRIS = "QRIS";

    // Total tagihan yang harus dibayar. Tidak boleh diubah setelah objek dibuat.
    private final double total;
    // Kode order, dipakai sebagai referensi transaksi (misalnya di payload QRIS).
    private final String kodeOrder;

    protected Pembayaran(double total, String kodeOrder) {
        this.total = Math.max(0, total);
        this.kodeOrder = kodeOrder == null ? "" : kodeOrder;
    }

    /** Factory: membuat objek pembayaran yang sesuai dengan nama metode di combo box. */
    public static Pembayaran buat(String metode, double total, String kodeOrder) {
        if (QRIS.equalsIgnoreCase(metode)) return new PembayaranQris(total, kodeOrder);
        return new PembayaranCash(total, kodeOrder);
    }

    public double getTotal() { return total; }
    public String getKodeOrder() { return kodeOrder; }

    /** Nama metode, sama dengan yang disimpan di kolom metode_pembayaran. */
    public abstract String getMetode();

    /** Jumlah uang yang tercatat sebagai pembayaran. */
    public abstract double getJumlahDibayar();

    /** Apakah pembayaran sudah cukup untuk menyelesaikan pesanan. */
    public boolean isLunas() { return getJumlahDibayar() >= total; }

    /** Kembalian, tidak pernah minus. */
    public double getKembalian() { return Math.max(0, getJumlahDibayar() - total); }

    /** Format angka gaya Indonesia, misal 25000 menjadi "Rp 25.000". */
    public static String formatRupiah(double nilai) {
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"));
        nf.setMaximumFractionDigits(0);
        return "Rp " + nf.format(nilai);
    }
}
