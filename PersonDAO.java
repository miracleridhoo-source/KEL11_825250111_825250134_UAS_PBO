package main.java.database;
import main.java.model.*;
import java.sql.*;
import java.util.*;

// DAO umum buat tabel person (id, nama, role).
public class PersonDAO extends BaseDAO {
    // Tambah orang baru dengan role tertentu (misal Member atau Seller), id dari database diset ke objek.
    public int create(Person p,String role) throws SQLException{
        String q="INSERT INTO person(nama,role) VALUES (?,?) RETURNING id";
        try(Connection c=getConnection();PreparedStatement s=c.prepareStatement(q)){s.setString(1,p.getNama());s.setString(2,role);try(ResultSet r=s.executeQuery()){r.next();int id=r.getInt(1);p.setId(id);return id;}}
    }
    // Ubah nama dan role orang berdasarkan id.
    public void update(Person p,String role) throws SQLException{
        try(Connection c=getConnection();PreparedStatement s=c.prepareStatement("UPDATE person SET nama=?, role=? WHERE id=?")){s.setString(1,p.getNama());s.setString(2,role);s.setInt(3,p.getId());s.executeUpdate();}
    }
    // Hapus orang berdasarkan id.
    public void delete(int id) throws SQLException{try(Connection c=getConnection();PreparedStatement s=c.prepareStatement("DELETE FROM person WHERE id=?")){s.setInt(1,id);s.executeUpdate();}}
    // Ambil semua orang, diurutkan berdasarkan id.
    public List<SimplePerson> findAll() throws SQLException{
        List<SimplePerson> out=new ArrayList<>();String q="SELECT id,nama,role FROM person ORDER BY id";
        try(Connection c=getConnection();PreparedStatement s=c.prepareStatement(q);ResultSet r=s.executeQuery()){while(r.next()){out.add(new SimplePerson(r.getInt(1),r.getString(2),r.getString(3)));}}return out;
    }
    // record = class ringkas buat nyimpen data tanpa perlu nulis getter. Dipakai sebagai hasil findAll.
    public record SimplePerson(int id,String nama,String role) implements java.io.Serializable {}
}
