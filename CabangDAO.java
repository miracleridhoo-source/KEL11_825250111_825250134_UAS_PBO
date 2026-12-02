package main.java.database;
import main.java.model.Cabang;
import java.sql.*;
import java.util.*;

// DAO buat tabel cabang. Mewarisi BaseDAO supaya bisa pakai getConnection().
public class CabangDAO extends BaseDAO {
    // Ubah satu baris hasil query (ResultSet) jadi objek Cabang. Dipakai berulang di method find.
    private Cabang map(ResultSet r)throws SQLException{return new Cabang(r.getInt("id"),r.getString("nama"),r.getString("alamat"));}
    // Ngisi daftar cabang awal. Cabang yang namanya sudah ada di database dilewati, jadi aman dipanggil berkali-kali.
    public void seedDefaults() throws SQLException {
        // Data awal cabang: tiap baris berisi [nama, alamat].
        String[][] data = {
            {"Pasaraya Blok M (Jakarta Selatan)", "Pasaraya Blok M, Lantai Ground, Jl. Iskandarsyah II, Blok M, Kebayoran Baru, Jakarta Selatan"},
            {"Pacific Place Mall (Jakarta Selatan)", "Pacific Place Mall, Lantai B1, Jl. Jend. Sudirman Kav. 52-53, SCBD, Jakarta Selatan"},
            {"Plaza Senayan (Jakarta Selatan)", "Plaza Senayan, Basement The FoodHall, Jl. Asia Afrika, Senayan, Jakarta Selatan"},
            {"Senayan City (Jakarta Selatan)", "Senayan City, Lantai 5 Delicae Food Court, Jl. Asia Afrika, Senayan, Jakarta Selatan"},
            {"Gandaria City (Jakarta Selatan)", "Gandaria City, Lantai 2, Jl. Sultan Iskandar Muda, Jakarta Selatan"},
            {"Kota Kasablanka (Jakarta Selatan)", "Kota Kasablanka, LG Floor, Jl. Casablanca Raya, Tebet, Jakarta Selatan"},
            {"Kuningan City (Jakarta Selatan)", "Kuningan City, LG Floor, Jl. Prof. Dr. Satrio, Jakarta Selatan"},
            {"Lotte Mall Jakarta (Jakarta Selatan)", "Lotte Mall Jakarta, Lantai 3, Jl. Prof. Dr. Satrio, Jakarta Selatan"},
            {"Kebayoran Park Mall (Jakarta Selatan)", "Kebayoran Park Mall, Jl. Ciledug Raya No. 18, Kebayoran Lama, Jakarta Selatan"},
            {"Lippo Mall Puri (Jakarta Barat)", "Lippo Mall Puri, Jl. Puri Indah Raya, Kembangan Selatan, Jakarta Barat"},
            {"Mall Taman Anggrek (Jakarta Barat)", "Mall Taman Anggrek, Ground Floor, Jl. Letjen S. Parman Kav. 21, Jakarta Barat"},
            {"Kebon Jeruk (Jakarta Barat)", "Jl. Raya Pos Pengumben No.188C (sebelah PHD), Jakarta Barat"},
            {"Mall of Indonesia (Jakarta Utara)", "Mall of Indonesia, Lantai 1F Unit B8, Jl. Boulevard Barat Raya No.12, Kelapa Gading, Jakarta Utara"},
            {"Emporium Pluit Mall (Jakarta Utara)", "Emporium Pluit Mall, Lantai 1, Jl. Pluit Selatan Raya, Jakarta Utara"},
            {"Baywalk Mall (Jakarta Utara)", "Baywalk Mall, Ground Floor, Jl. Pluit Karang Ayu, Jakarta Utara"},
            {"Batavia PIK (Jakarta Utara)", "Batavia PIK, Pantai Indah Kapuk, Jakarta Utara"},
            {"Tokyo Hub Mall PIK 2 (Jakarta Utara)", "Tokyo Hub Mall PIK 2, Pantai Indah Kapuk 2, Jakarta Utara"},
            {"Indonesia Design District / IDD PIK 2 (Jakarta Utara)", "Indonesia Design District (IDD), PIK 2, Jakarta Utara"},
            {"Aloha Pasir Putih PIK 2 (Jakarta Utara)", "Aloha Pasir Putih, PIK 2, Jakarta Utara"},
            {"Agora Mall Thamrin Nine (Jakarta Pusat)", "Agora Mall Thamrin Nine, Lantai 2, Jl. MH Thamrin No.10, Jakarta Pusat"},
            {"Gajah Mada Plaza (Jakarta Pusat)", "Gajah Mada Plaza, Lantai 1, Jl. Gajah Mada No.19-26, Jakarta Pusat"},
            {"K Mall Kemayoran (Jakarta Pusat)", "K Mall Kemayoran, Lower Ground, Jl. Kota Baru Bandar Kemayoran No. C-8, Jakarta Pusat"},
            {"The Amboja (Jakarta Timur)", "The Amboja, Ground Floor, Jl. Raya Mabes Hankam, Bambu Apus, Jakarta Timur"},
            {"Jakarta Premium Outlets Alam Sutera (Tangerang Selatan)", "Jakarta Premium Outlets Alam Sutera, Lantai 2, Jl. Jalur Sutera Boulevard No. 41, Alam Sutera, Serpong, Tangerang Selatan"}
        };
        // Insert hanya kalau belum ada cabang dengan nama yang sama (WHERE NOT EXISTS). Tanda ? diisi lewat PreparedStatement.
        String sql = "INSERT INTO cabang(nama, alamat) SELECT ?, ? WHERE NOT EXISTS (SELECT 1 FROM cabang WHERE nama = ?)";
        // try-with-resources, koneksi dan statement otomatis ditutup setelah selesai.
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            // Ulang buat tiap cabang di data: isi parameter 1 dan 2 buat insert, parameter 3 buat ngecek nama, lalu dijalankan.
            for (String[] row : data) {
                p.setString(1, row[0]); p.setString(2, row[1]); p.setString(3, row[0]); p.executeUpdate();
            }
        }
    }
    // Ambil semua cabang, diurutkan berdasarkan nama.
    public List<Cabang> findAll()throws SQLException{List<Cabang> o=new ArrayList<>();try(Connection c=getConnection();PreparedStatement p=c.prepareStatement("SELECT * FROM cabang ORDER BY nama");ResultSet r=p.executeQuery()){while(r.next())o.add(map(r));}return o;}
    // Cari cabang berdasarkan id. Hasilnya Optional, jadi kosong kalau nggak ketemu.
    public Optional<Cabang> findById(int id)throws SQLException{try(Connection c=getConnection();PreparedStatement p=c.prepareStatement("SELECT * FROM cabang WHERE id=?")){p.setInt(1,id);try(ResultSet r=p.executeQuery()){return r.next()?Optional.of(map(r)):Optional.empty();}}}
    // Tambah cabang baru. RETURNING id dipakai buat dapat id yang dibuat database, lalu diset ke objek.
    public int create(Cabang x)throws SQLException{try(Connection c=getConnection();PreparedStatement p=c.prepareStatement("INSERT INTO cabang(nama,alamat) VALUES(?,?) RETURNING id")){p.setString(1,x.getNama());p.setString(2,x.getAlamat());try(ResultSet r=p.executeQuery()){r.next();x.setId(r.getInt(1));return x.getId();}}}
    // Ubah nama dan alamat cabang berdasarkan id.
    public void update(Cabang x)throws SQLException{try(Connection c=getConnection();PreparedStatement p=c.prepareStatement("UPDATE cabang SET nama=?,alamat=? WHERE id=?")){p.setString(1,x.getNama());p.setString(2,x.getAlamat());p.setInt(3,x.getId());p.executeUpdate();}}
    // Hapus cabang berdasarkan id.
    public void delete(int id)throws SQLException{try(Connection c=getConnection();PreparedStatement p=c.prepareStatement("DELETE FROM cabang WHERE id=?")){p.setInt(1,id);p.executeUpdate();}}
}
