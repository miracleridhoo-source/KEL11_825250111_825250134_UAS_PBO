package main.java.service;

import java.util.Locale;

/**
 * Pembayaran QRIS. Menyusun payload QR mengikuti format EMV QR Code (TLV + CRC16),
 * yang menjadi dasar standar QRIS. Pembayaran QRIS selalu sebesar total (uang pas).
 * Catatan: identitas merchant di sini hanya simulasi untuk keperluan tugas, bukan merchant QRIS resmi.
 */
public class PembayaranQris extends Pembayaran {
    public PembayaranQris(double total, String kodeOrder) { super(total, kodeOrder); }

    @Override public String getMetode() { return QRIS; }
    @Override public double getJumlahDibayar() { return getTotal(); }

    /** Isi QR: data merchant, nominal, dan kode order, diakhiri CRC16 supaya mudah divalidasi pemindai. */
    public String buatPayload() {
        StringBuilder sb = new StringBuilder();
        sb.append(tlv("00", "01"));                 // versi payload
        sb.append(tlv("01", "12"));                 // 12 = QR dinamis (nominal sudah terisi)
        sb.append(tlv("26", tlv("00", "COM.TEAJI.WWW") + tlv("01", "ID1000000000001") + tlv("02", "TEAJI")));
        sb.append(tlv("52", "5814"));               // kategori merchant: kedai minuman
        sb.append(tlv("53", "360"));                // mata uang IDR
        sb.append(tlv("54", String.format(Locale.US, "%.0f", getTotal())));
        sb.append(tlv("58", "ID"));                 // negara
        sb.append(tlv("59", "TEAJI"));              // nama merchant
        sb.append(tlv("60", "INDONESIA"));          // kota
        String referensi = getKodeOrder().length() > 25 ? getKodeOrder().substring(0, 25) : getKodeOrder();
        sb.append(tlv("62", tlv("01", referensi))); // referensi = kode order
        sb.append("6304");                          // tag CRC, nilainya dihitung dari seluruh teks di atas
        sb.append(String.format("%04X", crc16(sb.toString())));
        return sb.toString();
    }

    // Satu elemen TLV: tag (2 digit) + panjang (2 digit) + nilai.
    private static String tlv(String tag, String nilai) {
        return tag + String.format("%02d", nilai.length()) + nilai;
    }

    // CRC-16/CCITT-FALSE (polinomial 0x1021, nilai awal 0xFFFF), sesuai spesifikasi EMV QR.
    static int crc16(String teks) {
        int crc = 0xFFFF;
        for (byte b : teks.getBytes(java.nio.charset.StandardCharsets.US_ASCII)) {
            crc ^= (b & 0xFF) << 8;
            for (int i = 0; i < 8; i++) crc = (crc & 0x8000) != 0 ? ((crc << 1) ^ 0x1021) & 0xFFFF : (crc << 1) & 0xFFFF;
        }
        return crc;
    }
}
