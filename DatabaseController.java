package main.java.controller;
import main.java.database.PostgreSQLConnection;
// Controller kecil buat ngecek apakah aplikasi bisa nyambung ke database.
public class DatabaseController {
    // Coba buka koneksi. Kalau berhasil dan koneksinya masih terbuka hasilnya true, kalau gagal (SQLException) hasilnya false. try-with-resources nutup koneksi otomatis.
    public boolean testConnection(){try (java.sql.Connection c = PostgreSQLConnection.getConnection()) { return c != null && !c.isClosed(); } catch (java.sql.SQLException e) { return false; }}
}
