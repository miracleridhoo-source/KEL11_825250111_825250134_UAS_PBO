package main.java.controller;
import main.java.database.*;
import main.java.model.*;
import java.sql.SQLException;
import java.util.*;

// Controller buat data menu: minuman, topping, dan cabang. Perantara ke DAO-nya.
public class MenuController {
    // DAO untuk minuman, topping, dan cabang.
    private final MinumanUkuranDAO minumanDAO=new MinumanUkuranDAO();
    private final ToppingDAO toppingDAO=new ToppingDAO();
    private final CabangDAO cabangDAO=new CabangDAO();
    // Ambil semua minuman.
    public List<MinumanUkuran> getMinuman()throws SQLException{return minumanDAO.findAll();}
    // Ambil semua topping.
    public List<Topping> getTopping()throws SQLException{return toppingDAO.findAll();}
    // Ambil semua cabang.
    public List<Cabang> getCabang()throws SQLException{return cabangDAO.findAll();}
    // Tambah minuman baru.
    public void createMinuman(MinumanUkuran x)throws SQLException{minumanDAO.create(x);}
    // Ubah data minuman.
    public void updateMinuman(MinumanUkuran x)throws SQLException{minumanDAO.update(x);}
    // Hapus minuman berdasarkan id.
    public void deleteMinuman(int id)throws SQLException{minumanDAO.delete(id);}
}
