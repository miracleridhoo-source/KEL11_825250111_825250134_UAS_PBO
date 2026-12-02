package main.java.database;
import main.java.model.*;
import java.sql.*;
import java.util.*;

// DAO buat topping. Data umum di minuman_teaji, harga topping di tabel topping.
public class ToppingDAO extends BaseDAO {
    // Ambil semua topping (JOIN dua tabel tadi), diurutkan berdasarkan nama.
    public List<Topping> findAll()throws SQLException{List<Topping> o=new ArrayList<>();String q="SELECT m.id,m.nama,t.harga FROM topping t JOIN minuman_teaji m ON m.id=t.topping_id ORDER BY m.nama";try(Connection c=getConnection();PreparedStatement p=c.prepareStatement(q);ResultSet r=p.executeQuery()){while(r.next())o.add(new Topping(r.getInt(1),r.getString(2),r.getDouble(3)));}return o;}
    // Cari topping berdasarkan id.
    public Optional<Topping> findById(int id)throws SQLException{String q="SELECT m.id,m.nama,t.harga FROM topping t JOIN minuman_teaji m ON m.id=t.topping_id WHERE t.topping_id=?";try(Connection c=getConnection();PreparedStatement p=c.prepareStatement(q)){p.setInt(1,id);try(ResultSet r=p.executeQuery()){return r.next()?Optional.of(new Topping(r.getInt(1),r.getString(2),r.getDouble(3))):Optional.empty();}}}
    // Simpan ke minuman_teaji dulu lewat MinumanTeajiDAO buat dapat id, lalu simpan harganya ke tabel topping.
    public int create(Topping t)throws SQLException{MinumanTeaji base=t;int id=new MinumanTeajiDAO().create(base);try(Connection c=getConnection();PreparedStatement p=c.prepareStatement("INSERT INTO topping(topping_id,harga) VALUES(?,?)")){p.setInt(1,id);p.setDouble(2,t.getHarga());p.executeUpdate();}t.setId(id);return id;}
    // Update data umum lewat MinumanTeajiDAO, lalu update harga topping.
    public void update(Topping t)throws SQLException{new MinumanTeajiDAO().update(t);try(Connection c=getConnection();PreparedStatement p=c.prepareStatement("UPDATE topping SET harga=? WHERE topping_id=?")){p.setDouble(1,t.getHarga());p.setInt(2,t.getId());p.executeUpdate();}}
    // Hapus lewat MinumanTeajiDAO.
    public void delete(int id)throws SQLException{new MinumanTeajiDAO().delete(id);}
}
