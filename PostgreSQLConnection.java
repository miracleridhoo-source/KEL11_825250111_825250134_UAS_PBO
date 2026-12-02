
package main.java.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Class khusus buat bikin koneksi ke database PostgreSQL. Semua DAO lewat sini.
public class PostgreSQLConnection {

    // URL koneksi ke database PostgreSQL
    // static final artinya nilainya tetap dan dipakai bersama. Kalau mau ganti database, ubah di bagian URL, USER, dan PASSWORD ini.
    /* Koneksi database mengikuti pola PostgreSQLConnection pada contoh fxml.zip. */
    private static final String URL = "jdbc:postgresql://localhost:5432/MinumanTeaji";
        private static final String USER = "Ferensia";
        private static final String PASSWORD = "Moeis111";

    // Method untuk membuat koneksi database
    // Static, jadi bisa dipanggil langsung tanpa bikin objek. Dipanggil lagi tiap kali DAO butuh koneksi.
    public static Connection getConnection() throws SQLException {

        try {
            // Memanggil PostgreSQL JDBC Driver
            Class.forName("org.postgresql.Driver");

        // Kalau driver PostgreSQL (file jar) nggak ada di folder lib, lempar error dengan pesan yang jelas.
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "PostgreSQL Driver jar missing from lib/ folder", e
            );
        }

        // Membuat dan mengembalikan koneksi database
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
