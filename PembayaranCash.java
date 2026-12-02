package main.java.service;

/** Pembayaran tunai: kasir memasukkan uang yang diterima, sistem menghitung kembalian. */
public class PembayaranCash extends Pembayaran {
    // Uang tunai yang diterima dari pelanggan.
    private double uangDiterima;

    public PembayaranCash(double total, String kodeOrder) { super(total, kodeOrder); }

    @Override public String getMetode() { return CASH; }
    @Override public double getJumlahDibayar() { return uangDiterima; }

    public double getUangDiterima() { return uangDiterima; }
    public void setUangDiterima(double uangDiterima) { this.uangDiterima = Math.max(0, uangDiterima); }

    /**
     * Mengubah teks input menjadi angka. Titik, koma, spasi, dan "Rp" diabaikan
     * sehingga "100.000" dan "Rp 100000" sama-sama menjadi 100000. Teks kosong menghasilkan 0.
     */
    public static double parseNominal(String teks) {
        if (teks == null) return 0;
        String digit = teks.replaceAll("[^0-9]", "");
        if (digit.isEmpty() || digit.length() > 12) return 0;
        return Double.parseDouble(digit);
    }
}
