package main.java.controller;
import main.java.database.MemberDAO;
import main.java.model.Member;
import java.sql.SQLException;
import java.util.*;

// Controller buat member. Perantara antara tampilan dan MemberDAO.
public class MemberController {
    // DAO yang dipakai buat akses data member.
    private final MemberDAO dao=new MemberDAO();
    // Bikin member baru dari nama dan nomor telepon lalu disimpan.
    public Member create(String nama,String phone)throws SQLException{return dao.create(new Member(nama,phone));}
    // Cari member berdasarkan nomor telepon.
    public Optional<Member> searchByPhone(String phone)throws SQLException{return dao.findByPhone(phone);}
    // Ambil semua member.
    public List<Member> getAll()throws SQLException{return dao.findAll();}
    // Update data member.
    public void update(Member m)throws SQLException{dao.update(m);}
    // Hapus member berdasarkan id.
    public void delete(int id)throws SQLException{dao.delete(id);}
}
