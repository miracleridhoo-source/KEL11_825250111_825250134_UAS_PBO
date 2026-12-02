package main.java.database;
import main.java.model.Seller;
import java.sql.*;
import java.util.*;

// DAO buat seller (kasir). Datanya dibagi dua tabel: person (id dan nama) dan seller (username dan password hash).
public class SellerDAO extends BaseDAO {
    // Daftarin seller baru ke dua tabel sekaligus dalam satu transaksi.
    public Seller create(Seller s)throws SQLException{
        // Matikan auto-commit biar bisa dibatalkan (rollback) kalau ada yang gagal.
        try(Connection c=getConnection()){c.setAutoCommit(false);try{
            // Langkah 1: insert ke person, ambil id yang dibuat database.
            int id;try(PreparedStatement p=c.prepareStatement("INSERT INTO person(nama,role) VALUES (?, 'Seller') RETURNING id")){p.setString(1,s.getNama());try(ResultSet r=p.executeQuery()){r.next();id=r.getInt(1);}}
            // Langkah 2: insert username dan password. Password di-hash dulu lewat PasswordUtil, nggak disimpan mentah.
            try(PreparedStatement p=c.prepareStatement("INSERT INTO seller(seller_id,username,password_hash) VALUES (?,?,?)")){p.setInt(1,id);p.setString(2,s.getUsername());p.setString(3,PasswordUtil.hash(s.getPassword()));p.executeUpdate();}
            // Berhasil, simpan permanen. Password di objek dikosongkan lagi biar nggak kebawa-bawa.
            c.commit();s.setId(id);s.setPassword("");return s;
        // Kalau gagal, rollback lalu lempar error.
        }catch(Exception e){c.rollback();if(e instanceof SQLException)throw (SQLException)e;throw new SQLException(e);}}
    }
    // Proses login: cari seller berdasarkan username, lalu cocokkan password dengan hash.
    public Optional<Seller> login(String username,String password)throws SQLException{
        String q="SELECT p.id,p.nama,s.username,s.password_hash FROM seller s JOIN person p ON p.id=s.seller_id WHERE s.username=?";
        // Kalau username ketemu dan password cocok, dibuat objek Seller dengan status authenticated true. Kalau nggak, hasilnya kosong (login gagal).
        try(Connection c=getConnection();PreparedStatement p=c.prepareStatement(q)){p.setString(1,username);try(ResultSet r=p.executeQuery()){if(r.next()&&PasswordUtil.matches(password,r.getString(4))){Seller s=new Seller(r.getInt(1),r.getString(2),r.getString(3),"");s.setAuthenticated(true);return Optional.of(s);}}}return Optional.empty();
    }
    // Cari seller berdasarkan id (tanpa password).
    public Optional<Seller> findById(int id)throws SQLException{
        String q="SELECT p.id,p.nama,s.username FROM seller s JOIN person p ON p.id=s.seller_id WHERE p.id=?";
        try(Connection c=getConnection();PreparedStatement p=c.prepareStatement(q)){p.setInt(1,id);try(ResultSet r=p.executeQuery()){if(r.next())return Optional.of(new Seller(r.getInt(1),r.getString(2),r.getString(3),""));}}return Optional.empty();
    }
    // Ambil semua seller, diurutkan berdasarkan id.
    public List<Seller> findAll()throws SQLException{
        List<Seller> out=new ArrayList<>();String q="SELECT p.id,p.nama,s.username FROM seller s JOIN person p ON p.id=s.seller_id ORDER BY p.id";
        try(Connection c=getConnection();PreparedStatement p=c.prepareStatement(q);ResultSet r=p.executeQuery()){while(r.next())out.add(new Seller(r.getInt(1),r.getString(2),r.getString(3),""));}return out;
    }
    // Cuma nama yang diubah di database (tabel person). Username dan password nggak ikut diupdate di sini.
    public void update(Seller s)throws SQLException{
        try(Connection c=getConnection();PreparedStatement p=c.prepareStatement("UPDATE person SET nama=? WHERE id=?")){p.setString(1,s.getNama());p.setInt(2,s.getId());p.executeUpdate();}
    }
    // Hapus seller lewat tabel person.
    public void delete(int id)throws SQLException{try(Connection c=getConnection();PreparedStatement p=c.prepareStatement("DELETE FROM person WHERE id=?")){p.setInt(1,id);p.executeUpdate();}}
}
