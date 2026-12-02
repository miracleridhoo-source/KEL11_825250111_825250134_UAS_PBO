package main.java.controller;
import main.java.database.OrderDAO;
import main.java.model.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

// Controller buat pesanan, perantara antara halaman pemesanan dan OrderDAO.
public class OrderController {
    // DAO yang dipakai buat simpan dan ambil order.
    private final OrderDAO dao=new OrderDAO();
    // Bikin objek Order baru dan isi data awalnya (kasir, cabang, pelanggan, tipe order, pembayaran). Belum disimpan ke database.
    public Order prepare(Seller seller,Cabang cabang,String nama,Member member,String type,String payment,double paid){
        Order o=new Order();o.setSeller(seller);o.setCabang(cabang);o.setNamaPelanggan(nama);o.setMember(member);
        o.setTypeOrder(type);o.setMetodePembayaran(payment);o.setPembayaran(paid);
        // Waktu sekarang dalam format yyyyMMddHHmmss, dipakai buat bikin kode order dan nomor struk yang unik.
        String stamp=LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        // Tanggal transaksi disimpan dalam format yyyy-MM-dd HH:mm:ss.
        o.setTanggal(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        // Nomor antrian di-set 1. Kode order dibuat "ORD-" + waktu + "-1", nomor struk "RC-" + waktu.
        o.setQueueNo(1);o.setOrderID("ORD-"+stamp+"-1");o.setReceiptNo("RC-"+stamp);return o;
    }
    // Simpan order ke database dan balikin id-nya.
    public int save(Order o)throws SQLException{return dao.create(o);}
    // Cari order berdasarkan id.
    public Optional<Order> find(int id)throws SQLException{return dao.findById(id);}
    // Cari order berdasarkan kode order.
    public Optional<Order> findByCode(String code)throws SQLException{return dao.findByCode(code);}
    // Ambil riwayat order terbaru, dibatasi sejumlah limit.
    public List<Order> history(int limit)throws SQLException{return dao.findHistory(limit);}
    // Ubah data order.
    public void update(Order o)throws SQLException{dao.update(o);}
    // Hapus order berdasarkan id.
    public void delete(int id)throws SQLException{dao.delete(id);}
    // Tambah item ke order lalu hitung ulang totalnya.
    public void addItem(Order o,OrderItem i){o.addItem(i);o.hitungTotal();}
}
