package main.java.database;
import main.java.model.*;
import java.sql.*;
import java.util.*;

// DAO buat member. Datanya terpisah di tiga tabel: person (id dan nama), member (nomor telepon), dan reward.
public class MemberDAO extends BaseDAO {
    // Dipakai buat ngambil dan ngubah reward tiap member.
    private final RewardDAO rewardDAO=new RewardDAO();
    // Simpan member baru ke tiga tabel sekaligus dalam satu transaksi.
    public Member create(Member m)throws SQLException{
        // Matikan auto-commit, supaya semua insert baru disimpan permanen kalau sudah berhasil semua (commit).
        try(Connection c=getConnection()){c.setAutoCommit(false);try{
            // Langkah 1: insert ke person, id yang dibuat database diambil lewat RETURNING id.
            int id;try(PreparedStatement p=c.prepareStatement("INSERT INTO person(nama,role) VALUES (?, 'Member') RETURNING id")){p.setString(1,m.getNama());try(ResultSet r=p.executeQuery()){r.next();id=r.getInt(1);}}
            // Langkah 2: insert nomor telepon ke tabel member, pakai id yang sama.
            try(PreparedStatement p=c.prepareStatement("INSERT INTO member(member_id,nomor_telepon) VALUES (?,?)")){p.setInt(1,id);p.setString(2,m.getNomorTelepon());p.executeUpdate();}
            // Langkah 3: bikin data reward awal buat member ini (level 1, stamp 0).
            try(PreparedStatement p=c.prepareStatement("INSERT INTO reward(member_id,level,stamp) VALUES (?,1,0)")){p.setInt(1,id);p.executeUpdate();}
            // Semua berhasil, simpan permanen, lalu set id baru ke objek member.
            c.commit();m.setId(id);m.getReward().setMemberId(id);return m;
        // Kalau ada yang gagal, rollback (batalkan semua insert tadi) lalu lempar error ke atas.
        }catch(Exception e){c.rollback();if(e instanceof SQLException)throw (SQLException)e;throw new SQLException(e);}}
    }
    // Cari member berdasarkan id.
    public Optional<Member> findById(int id)throws SQLException{
        // JOIN person dan member, karena nama ada di person dan nomor telepon di member.
        String q="SELECT p.id,p.nama,m.nomor_telepon FROM member m JOIN person p ON p.id=m.member_id WHERE m.member_id=?";
        // Kalau ketemu, dibuat objek Member lalu reward-nya ikut diambil lewat withReward. Kalau nggak, hasilnya Optional kosong.
        try(Connection c=getConnection();PreparedStatement p=c.prepareStatement(q)){p.setInt(1,id);try(ResultSet r=p.executeQuery()){if(r.next())return Optional.of(withReward(new Member(r.getInt(1),r.getString(2),r.getString(3))));}}return Optional.empty();
    }
    // Cari member berdasarkan nomor telepon (dipakai pas transaksi pakai member).
    public Optional<Member> findByPhone(String phone)throws SQLException{
        String q="SELECT p.id,p.nama,m.nomor_telepon FROM member m JOIN person p ON p.id=m.member_id WHERE m.nomor_telepon=?";
        try(Connection c=getConnection();PreparedStatement p=c.prepareStatement(q)){p.setString(1,phone);try(ResultSet r=p.executeQuery()){if(r.next())return Optional.of(withReward(new Member(r.getInt(1),r.getString(2),r.getString(3))));}}return Optional.empty();
    }
    // Ambil semua member, diurutkan berdasarkan id.
    public List<Member> findAll()throws SQLException{
        List<Member> out=new ArrayList<>();String q="SELECT p.id,p.nama,m.nomor_telepon FROM member m JOIN person p ON p.id=m.member_id ORDER BY p.id";
        try(Connection c=getConnection();PreparedStatement p=c.prepareStatement(q);ResultSet r=p.executeQuery()){while(r.next())out.add(withReward(new Member(r.getInt(1),r.getString(2),r.getString(3))));}return out;
    }
    // Pelengkap: ambil reward milik member dari database lalu dipasang ke objek member.
    private Member withReward(Member m)throws SQLException{Reward rw=rewardDAO.findByMemberId(m.getId());rw.setMemberId(m.getId());m.setReward(rw);return m;}
    // Ubah data member. Dilakukan tiga langkah: nama, nomor telepon, lalu reward.
    public void update(Member m)throws SQLException{
        // Update nama di tabel person.
        try(Connection c=getConnection();PreparedStatement p=c.prepareStatement("UPDATE person SET nama=? WHERE id=?")){p.setString(1,m.getNama());p.setInt(2,m.getId());p.executeUpdate();}
        // Update nomor telepon di tabel member.
        try(Connection c=getConnection();PreparedStatement p=c.prepareStatement("UPDATE member SET nomor_telepon=? WHERE member_id=?")){p.setString(1,m.getNomorTelepon());p.setInt(2,m.getId());p.executeUpdate();}
        // Level dan stamp sengaja tidak diubah di sini: itu hanya berubah lewat transaksi berhasil, supaya edit data member tidak menimpa stamp.
    }
    // Hapus baris member di tabel person (data di tabel turunan mengikuti aturan relasi di database).
    public void delete(int id)throws SQLException{
        try(Connection c=getConnection();PreparedStatement p=c.prepareStatement("DELETE FROM person WHERE id=?")){p.setInt(1,id);p.executeUpdate();}
        // Setelah member terhapus, riwayat reward-nya ikut dibersihkan (tabel reward_history tidak punya relasi cascade otomatis).
        rewardDAO.deleteByMember(id);
    }
}
