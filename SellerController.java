package main.java.controller;
import main.java.database.SellerDAO;
import main.java.model.Seller;
import java.sql.SQLException;
import java.util.Optional;

// Controller buat seller (kasir): login, daftar, ubah, dan hapus. Perantara ke SellerDAO.
public class SellerController {
    // DAO yang dipakai buat akses data seller.
    private final SellerDAO dao=new SellerDAO();
    // Proses login. Kalau username atau password salah, lempar error dengan pesan yang bisa ditampilkan ke user.
    public Seller login(String username,String password)throws SQLException{
        // Cari seller yang cocok. Optional kosong berarti login gagal.
        Optional<Seller> s=dao.login(username,password);
        if(s.isEmpty())throw new IllegalArgumentException("Username atau password salah.");
        return s.get();
    }
    // Daftarin seller baru.
    public Seller register(String nama,String username,String password)throws SQLException{
        // Validasi: nama, username, dan password nggak boleh kosong.
        if(nama==null||nama.isBlank()||username==null||username.isBlank()||password==null||password.isBlank())throw new IllegalArgumentException("Data seller wajib diisi.");
        // Kalau valid, simpan ke database (password di-hash di dalam DAO).
        return dao.create(new Seller(nama,username,password));
    }
    // Update data seller.
    public void update(Seller s)throws SQLException{dao.update(s);}
    // Hapus seller berdasarkan id.
    public void delete(int id)throws SQLException{dao.delete(id);}
}
