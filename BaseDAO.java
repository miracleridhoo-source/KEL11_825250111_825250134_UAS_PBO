package main.java.database;
import java.sql.Connection;
// Class induk semua DAO (Data Access Object, class yang ngurus akses database). Abstract jadi nggak dibuat objeknya langsung.
public abstract class BaseDAO {
    // Semua DAO turunan tinggal manggil getConnection() buat dapat koneksi, jadi kodenya nggak diulang-ulang. Protected biar cuma class turunan yang bisa pakai.
    protected Connection getConnection() throws java.sql.SQLException { return PostgreSQLConnection.getConnection(); }
}
