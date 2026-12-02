package main.java.controller;
import main.java.model.Seller;
// Session nyimpen data kasir yang lagi login, supaya bisa dipakai dari halaman mana pun tanpa dikirim-kirim lewat parameter.
public final class Session {
    // Constructor private karena class ini cuma dipakai lewat atribut static, nggak perlu dibuat objeknya.
    private Session(){}
    // Static, jadi cuma ada satu nilai yang dipakai bareng-bareng. Diisi pas login berhasil (di LoginFxController).
    public static Seller seller;
}
