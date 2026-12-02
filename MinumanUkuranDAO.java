package main.java.database;
import main.java.model.*;
import java.sql.*;
import java.util.*;

// DAO buat minuman, datanya dibagi dua tabel: minuman_teaji (data umum) dan minuman_ukuran (harga satuan). Mirip konsep inheritance di class.
public class MinumanUkuranDAO extends BaseDAO {
    // Ubah satu baris hasil query jadi objek MinumanUkuran (termasuk harga_satuan).
    private MinumanUkuran map(ResultSet r)throws SQLException{return new MinumanUkuran(r.getInt("id"),r.getString("nama"),r.getString("kategori"),r.getString("rekomendasi_topping"),r.getDouble("harga_medium"),r.getDouble("harga_large"),r.getDouble("harga_satuan"));}
    // Cari minuman berdasarkan id, tabel minuman_teaji di-JOIN dengan minuman_ukuran.
    public Optional<MinumanUkuran> findById(int id)throws SQLException{String q="SELECT m.*,u.harga_satuan FROM minuman_teaji m JOIN minuman_ukuran u ON u.minuman_id=m.id WHERE m.id=?";try(Connection c=getConnection();PreparedStatement p=c.prepareStatement(q)){p.setInt(1,id);try(ResultSet r=p.executeQuery()){return r.next()?Optional.of(map(r)):Optional.empty();}}}
    // Ambil semua minuman, diurutkan per kategori lalu nama.
    public List<MinumanUkuran> findAll()throws SQLException{List<MinumanUkuran> o=new ArrayList<>();String q="SELECT m.*,u.harga_satuan FROM minuman_teaji m JOIN minuman_ukuran u ON u.minuman_id=m.id ORDER BY m.kategori,m.nama";try(Connection c=getConnection();PreparedStatement p=c.prepareStatement(q);ResultSet r=p.executeQuery()){while(r.next())o.add(map(r));}return o;}
    // Simpan ke minuman_teaji dulu lewat MinumanTeajiDAO buat dapat id, lalu simpan harga satuan ke minuman_ukuran pakai id itu.
    public int create(MinumanUkuran m)throws SQLException{MinumanTeajiDAO base=new MinumanTeajiDAO();int id=base.create(m);try(Connection c=getConnection();PreparedStatement p=c.prepareStatement("INSERT INTO minuman_ukuran(minuman_id,harga_satuan) VALUES(?,?)")){p.setInt(1,id);p.setDouble(2,m.getHargaSatuan());p.executeUpdate();}return id;}
    // Update data umum lewat MinumanTeajiDAO, lalu update harga satuannya.
    public void update(MinumanUkuran m)throws SQLException{new MinumanTeajiDAO().update(m);try(Connection c=getConnection();PreparedStatement p=c.prepareStatement("UPDATE minuman_ukuran SET harga_satuan=? WHERE minuman_id=?")){p.setDouble(1,m.getHargaSatuan());p.setInt(2,m.getId());p.executeUpdate();}}
    // Hapus lewat MinumanTeajiDAO (id-nya sama).
    public void delete(int id)throws SQLException{new MinumanTeajiDAO().delete(id);}
}
