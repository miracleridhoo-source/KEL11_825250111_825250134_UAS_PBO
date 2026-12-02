package main.java.database;
import main.java.model.MinumanTeaji;
import java.sql.*;
import java.util.*;

// DAO buat tabel minuman_teaji, tabel induk yang dipakai bersama oleh minuman dan topping.
public class MinumanTeajiDAO extends BaseDAO {
    // Ubah satu baris hasil query jadi objek MinumanTeaji.
    private MinumanTeaji map(ResultSet r)throws SQLException{return new MinumanTeaji(r.getInt("id"),r.getString("nama"),r.getString("kategori"),r.getString("rekomendasi_topping"),r.getDouble("harga_medium"),r.getDouble("harga_large"));}
    // Tambah menu baru dan balikin id yang dibuat database (RETURNING id), id-nya juga diset ke objek.
    public int create(MinumanTeaji m)throws SQLException{String q="INSERT INTO minuman_teaji(nama,kategori,rekomendasi_topping,harga_medium,harga_large) VALUES(?,?,?,?,?) RETURNING id";try(Connection c=getConnection();PreparedStatement p=c.prepareStatement(q)){p.setString(1,m.getNama());p.setString(2,m.getKategori());p.setString(3,m.getRekomendasiTopping());p.setDouble(4,m.getHargaMedium());p.setDouble(5,m.getHargaLarge());try(ResultSet r=p.executeQuery()){r.next();m.setId(r.getInt(1));return m.getId();}}}
    // Ambil semua menu, diurutkan per kategori lalu nama.
    public List<MinumanTeaji> findAll()throws SQLException{List<MinumanTeaji> o=new ArrayList<>();try(Connection c=getConnection();PreparedStatement p=c.prepareStatement("SELECT * FROM minuman_teaji ORDER BY kategori,nama");ResultSet r=p.executeQuery()){while(r.next())o.add(map(r));}return o;}
    // Cari menu berdasarkan id.
    public Optional<MinumanTeaji> findById(int id)throws SQLException{try(Connection c=getConnection();PreparedStatement p=c.prepareStatement("SELECT * FROM minuman_teaji WHERE id=?")){p.setInt(1,id);try(ResultSet r=p.executeQuery()){return r.next()?Optional.of(map(r)):Optional.empty();}}}
    // Ubah semua data menu berdasarkan id.
    public void update(MinumanTeaji m)throws SQLException{String q="UPDATE minuman_teaji SET nama=?,kategori=?,rekomendasi_topping=?,harga_medium=?,harga_large=? WHERE id=?";try(Connection c=getConnection();PreparedStatement p=c.prepareStatement(q)){p.setString(1,m.getNama());p.setString(2,m.getKategori());p.setString(3,m.getRekomendasiTopping());p.setDouble(4,m.getHargaMedium());p.setDouble(5,m.getHargaLarge());p.setInt(6,m.getId());p.executeUpdate();}}
    // Hapus menu berdasarkan id.
    public void delete(int id)throws SQLException{try(Connection c=getConnection();PreparedStatement p=c.prepareStatement("DELETE FROM minuman_teaji WHERE id=?")){p.setInt(1,id);p.executeUpdate();}}
}
