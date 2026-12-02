package main.java.database;

import main.java.model.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class OrderDAO extends BaseDAO {
    // DAO buat transaksi (tabel orders, order_item, dan order_item_topping).
    /**
     * Menyimpan orders + order_item + order_item_topping sebagai SATU transaksi.
     * Jika satu bagian gagal, rollback seluruh transaksi.
     */
    // Simpan satu pesanan lengkap. Tiga tabel diisi dalam satu transaksi, jadi kalau satu gagal semuanya dibatalkan.
    public int create(Order order)throws SQLException{
        // Tiga query insert: oq buat order, iq buat item, tq buat topping. RETURNING id dipakai buat dapat id baru.
        String oq="INSERT INTO orders(order_code,receipt_no,queue_no,tanggal,seller_id,member_id,nama_pelanggan,cabang_id,tipe_order,subtotal,discount,total,reward_summary,metode_pembayaran,pembayaran) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?) RETURNING id";
        String iq="INSERT INTO order_item(order_id,minuman_id,jumlah,ukuran,sugar,honey,ice,is_reward,reward_label) VALUES(?,?,?,?,?,?,?,?,?) RETURNING id";
        String tq="INSERT INTO order_item_topping(order_item_id,topping_id,gratis,harga) VALUES(?,?,?,?)";
        // Pastikan tabel riwayat reward sudah ada sebelum transaksi dimulai.
        RewardDAO.ensureSchema();
        // Buka koneksi lalu matikan auto-commit biar bisa commit/rollback manual.
        try(Connection c=getConnection()){
            c.setAutoCommit(false);
            try{
                int orderId;
                // Insert ke tabel orders. Parameter diisi satu per satu sesuai urutan tanda ?.
                try(PreparedStatement p=c.prepareStatement(oq)){
                    p.setString(1,order.getOrderID());p.setString(2,order.getReceiptNo());p.setInt(3,order.getQueueNo());
                    p.setTimestamp(4,parseTimestamp(order.getTanggal()));p.setInt(5,order.getSeller()==null?0:order.getSeller().getId());
                    // Kalau nggak pakai member, kolom member_id diisi NULL.
                    if(order.getMember()!=null&&order.getMember().getId()>0)p.setInt(6,order.getMember().getId());else p.setNull(6,Types.INTEGER);
                    p.setString(7,order.getNamaPelanggan());p.setInt(8,order.getCabang()==null?0:order.getCabang().getId());p.setString(9,order.getTypeOrder());
                    // Hitung ulang total dulu supaya subtotal dan total yang disimpan sudah terbaru.
                    order.hitungTotal();p.setDouble(10,order.getSubtotal());p.setDouble(11,order.getDiscount());p.setDouble(12,order.getTotal());
                    p.setString(13,order.getRewardSummary());p.setString(14,order.getMetodePembayaran());p.setDouble(15,order.getPembayaran());
                    // Ambil id order yang baru dibuat database.
                    try(ResultSet r=p.executeQuery()){r.next();orderId=r.getInt(1);}
                }
                // Perulangan: simpan tiap item pesanan, pakai id order tadi.
                for(OrderItem item:order.getListItem()){
                    try(PreparedStatement p=c.prepareStatement(iq)){
                        // Isi data item: id order, id minuman, jumlah, ukuran, gula, madu, es, penanda reward, dan label reward.
                        p.setInt(1,orderId);p.setInt(2,item.getMinuman().getId());p.setInt(3,item.getJumlah());p.setString(4,item.getUkuran());
                        p.setString(5,item.getSugar());p.setString(6,item.getHoney());p.setString(7,item.getIce());p.setBoolean(8,item.isRewardItem());p.setString(9,item.getRewardLabel());
                        // Simpan id item yang baru dibuat ke objek item.
                        try(ResultSet r=p.executeQuery()){r.next();item.setId(r.getInt(1));item.setOrderId(orderId);}
                    }
                    // Perulangan: simpan tiap topping dari item ini (id topping, status gratis, harga).
                    for(OrderItemTopping ot:item.getListTopping()){
                        try(PreparedStatement p=c.prepareStatement(tq)){p.setInt(1,item.getId());p.setInt(2,ot.getTopping().getId());p.setBoolean(3,ot.isGratis());p.setDouble(4,ot.getHarga());p.executeUpdate();}
                    }
                }
                // Urusan reward member, di transaksi yang sama dengan order: kalau salah satu gagal, semuanya rollback
                // (reward tidak terpakai dan stamp tidak bertambah).
                if(order.getMember()!=null&&order.getMember().getId()>0){
                    int memberId=order.getMember().getId();
                    RewardDAO rewardDAO=new RewardDAO();
                    // 1) Reward yang dipakai di order ini dikurangi kuotanya.
                    for(RewardUsage u:order.getRewardUsages())rewardDAO.useInTx(c,u.getRewardId(),memberId,u.getJumlah(),orderId);
                    // 2) Transaksi berhasil = member dapat 1 stamp untuk tiap cup berbayar (cup gratis dari reward tidak menambah stamp).
                    // Reward baru (stamp ke-10/15/20 yang terlewati) dicatat ke riwayat dengan status TERSEDIA.
                    int stampBaru=0;
                    for(OrderItem item:order.getListItem())if(!item.isRewardItem())stampBaru+=item.getJumlah();
                    order.setStampDidapat(stampBaru);
                    order.getRewardBaru().clear();
                    order.getRewardBaru().addAll(rewardDAO.awardStampInTx(c,memberId,stampBaru));
                }else if(!order.getRewardUsages().isEmpty()){
                    throw new SQLException("Reward hanya bisa dipakai oleh member.");
                }
                // Semua berhasil, simpan permanen dan set id ke objek order.
                c.commit();order.setId(orderId);return orderId;
            // Kalau ada yang gagal, rollback semua lalu lempar error.
            }catch(Exception e){c.rollback();if(e instanceof SQLException)throw (SQLException)e;throw new SQLException(e);}
        }
    }
    // Ubah teks tanggal jadi Timestamp. Kalau formatnya salah, dipakai waktu sekarang.
    private Timestamp parseTimestamp(String s){try{return Timestamp.valueOf(s);}catch(Exception e){return Timestamp.valueOf(LocalDateTime.now());}}
    // Cari order berdasarkan id.
    public Optional<Order> findById(int id)throws SQLException{return findOne("WHERE o.id=?",id);}
    // Cari order berdasarkan kode order (misal ORD-2025...).
    public Optional<Order> findByCode(String code)throws SQLException{return findOne("WHERE o.order_code=?",code);}
    // Method bantu buat findById dan findByCode: query yang sama, bedanya cuma kondisi WHERE.
    private Optional<Order> findOne(String where,Object val)throws SQLException{
        // Ambil data order sekaligus nama dan alamat cabang (LEFT JOIN ke tabel cabang).
        String q="SELECT o.*, c.nama AS cabang_nama, c.alamat AS cabang_alamat FROM orders o LEFT JOIN cabang c ON c.id=o.cabang_id "+where;
        // Isi parameter sesuai tipe: angka kalau id, teks kalau kode.
        try(Connection c=getConnection();PreparedStatement p=c.prepareStatement(q)){if(val instanceof Integer)p.setInt(1,(Integer)val);else p.setString(1,String.valueOf(val));try(ResultSet r=p.executeQuery()){if(!r.next())return Optional.empty();return Optional.of(mapOrder(c,r));}}
    }
    // Ambil riwayat order terbaru, dibatasi sejumlah limit.
    public List<Order> findHistory(int limit)throws SQLException{
        List<Order> out=new ArrayList<>();String q="SELECT o.*, c.nama AS cabang_nama, c.alamat AS cabang_alamat FROM orders o LEFT JOIN cabang c ON c.id=o.cabang_id ORDER BY o.tanggal DESC LIMIT ?";
        try(Connection c=getConnection();PreparedStatement p=c.prepareStatement(q)){p.setInt(1,limit);try(ResultSet r=p.executeQuery()){while(r.next())out.add(mapOrder(c,r));}}return out;
    }
    // Ubah satu baris tabel orders jadi objek Order lengkap: data utama, member, item, dan topping.
    private Order mapOrder(Connection c,ResultSet r)throws SQLException{
        // Isi data utama order dari kolom-kolom hasil query.
        Order o=new Order();o.setId(r.getInt("id"));o.setOrderID(r.getString("order_code"));o.setReceiptNo(r.getString("receipt_no"));o.setQueueNo(r.getInt("queue_no"));
        o.setTanggal(r.getTimestamp("tanggal").toString());
        // Kasir diambil dari tabel seller lewat SellerDAO, lalu dipasang sebagai objek Seller.
        new SellerDAO().findById(r.getInt("seller_id")).ifPresent(o::setSeller);
        // Cek member_id: kalau NULL di database (wasNull), berarti pembelinya bukan member.
        int memberId = r.getInt("member_id");
        if (!r.wasNull() && memberId > 0) {
            // Kalau ada member, ambil datanya lalu dipasang ke order.
            new MemberDAO().findById(memberId).ifPresent(o::setMember);
        }
        o.setNamaPelanggan(r.getString("nama_pelanggan"));
        o.setCabang(new Cabang(r.getInt("cabang_id"),r.getString("cabang_nama"),r.getString("cabang_alamat")));o.setTypeOrder(r.getString("tipe_order"));o.setDiscount(r.getDouble("discount"));o.setRewardSummary(r.getString("reward_summary"));
        o.setMetodePembayaran(r.getString("metode_pembayaran"));o.setPembayaran(r.getDouble("pembayaran"));
        o.setDiscount(r.getDouble("discount"));
        // Query buat ngambil semua item di order ini beserta data minumannya.
        String iq="SELECT oi.*,m.nama,m.kategori,m.rekomendasi_topping,m.harga_medium,m.harga_large,u.harga_satuan FROM order_item oi JOIN minuman_ukuran u ON u.minuman_id=oi.minuman_id JOIN minuman_teaji m ON m.id=u.minuman_id WHERE oi.order_id=? ORDER BY oi.id";
        // Untuk tiap item dibuat objek OrderItem dan minumannya, lalu isi ukuran, sugar, honey, dan ice, dan ambil topping-nya lewat loadToppings.
        try(PreparedStatement p=c.prepareStatement(iq)){p.setInt(1,o.getId());try(ResultSet x=p.executeQuery()){while(x.next()){OrderItem item=new OrderItem();item.setId(x.getInt("id"));item.setOrderId(o.getId());item.setMinuman(new MinumanUkuran(x.getInt("minuman_id"),x.getString("nama"),x.getString("kategori"),x.getString("rekomendasi_topping"),x.getDouble("harga_medium"),x.getDouble("harga_large"),x.getDouble("harga_satuan")));item.setJumlah(x.getInt("jumlah"));item.setUkuran(x.getString("ukuran"));item.setSugar(x.getString("sugar"));item.setHoney(x.getString("honey"));item.setIce(x.getString("ice"));item.setRewardItem(x.getBoolean("is_reward"));item.setRewardLabel(x.getString("reward_label"));loadToppings(c,item);o.addItem(item);}}}
        // Hitung total sebelum order dikembalikan.
        o.hitungTotal();return o;
    }
    // Ambil topping milik satu item lalu ditambahkan ke objek item sebagai OrderItemTopping (topping, status gratis, dan harga saat transaksi).
    private void loadToppings(Connection c,OrderItem item)throws SQLException{
        String q="SELECT oit.id,t.topping_id,m.nama,t.harga,oit.harga,oit.gratis FROM order_item_topping oit JOIN topping t ON t.topping_id=oit.topping_id JOIN minuman_teaji m ON m.id=t.topping_id WHERE oit.order_item_id=? ORDER BY oit.id";
        try(PreparedStatement p=c.prepareStatement(q)){p.setInt(1,item.getId());try(ResultSet r=p.executeQuery()){while(r.next())item.addTopping(new OrderItemTopping(r.getInt(1),new Topping(r.getInt(2),r.getString(3),r.getDouble(4)),r.getBoolean(6),r.getDouble(5)));}}
    }
    // Ubah data utama order (bukan item-nya). Total dihitung ulang dulu.
    public void update(Order o)throws SQLException{
        o.hitungTotal();String q="UPDATE orders SET queue_no=?,nama_pelanggan=?,member_id=?,cabang_id=?,tipe_order=?,subtotal=?,discount=?,total=?,reward_summary=?,metode_pembayaran=?,pembayaran=? WHERE id=?";
        try(Connection c=getConnection();PreparedStatement p=c.prepareStatement(q)){p.setInt(1,o.getQueueNo());p.setString(2,o.getNamaPelanggan());if(o.getMember()!=null&&o.getMember().getId()>0)p.setInt(3,o.getMember().getId());else p.setNull(3,Types.INTEGER);p.setInt(4,o.getCabang()==null?0:o.getCabang().getId());p.setString(5,o.getTypeOrder());p.setDouble(6,o.getSubtotal());p.setDouble(7,o.getDiscount());p.setDouble(8,o.getTotal());p.setString(9,o.getRewardSummary());p.setString(10,o.getMetodePembayaran());p.setDouble(11,o.getPembayaran());p.setInt(12,o.getId());p.executeUpdate();}
    }

    // Bagian laporan penjualan harian.
    /** Membuat rekap seluruh penjualan pada satu tanggal untuk semua cabang. */
    // Bikin teks laporan penjualan satu hari untuk semua cabang.
    public String getDailySalesReport(LocalDate date) throws SQLException {
        // Teks laporan disusun pelan-pelan di sini.
        StringBuilder out = new StringBuilder();
        // Garis pemisah antar bagian laporan.
        String separator = "==============================================================";
        String rupiah = "Rp ";
        // Variabel penampung angka ringkasan, awalnya 0.
        int transactionCount = 0;
        int itemCount = 0;
        double subtotal = 0;
        double discount = 0;
        double total = 0;

        // Query ringkasan: jumlah transaksi dan total subtotal, diskon, total. COALESCE biar hasilnya 0 kalau nggak ada data.
        String summarySql = "SELECT COUNT(*) AS jumlah_transaksi, " +
                "COALESCE(SUM(subtotal),0) AS subtotal, COALESCE(SUM(discount),0) AS diskon, " +
                "COALESCE(SUM(total),0) AS total " +
                // Filter satu hari penuh: dari jam 00:00 tanggal itu sampai sebelum 00:00 hari berikutnya.
                "FROM orders WHERE tanggal >= ? AND tanggal < ?";
        // Koneksi dipakai bareng buat ketiga query di bawah.
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(summarySql)) {
            // Isi batas awal dan batas akhir hari.
            p.setTimestamp(1, Timestamp.valueOf(date.atStartOfDay()));
            p.setTimestamp(2, Timestamp.valueOf(date.plusDays(1).atStartOfDay()));
            // Kalau ada hasil, simpan angka-angkanya ke variabel.
            try (ResultSet r = p.executeQuery()) {
                if (r.next()) {
                    transactionCount = r.getInt("jumlah_transaksi");
                    subtotal = r.getDouble("subtotal");
                    discount = r.getDouble("diskon");
                    total = r.getDouble("total");
                }
            }

            // Query kedua: hitung total cup minuman yang terjual pada hari itu.
            String itemSql = "SELECT COALESCE(SUM(oi.jumlah),0) FROM order_item oi " +
                    "JOIN orders o ON o.id=oi.order_id WHERE o.tanggal >= ? AND o.tanggal < ?";
            try (PreparedStatement ip = c.prepareStatement(itemSql)) {
                ip.setTimestamp(1, Timestamp.valueOf(date.atStartOfDay()));
                ip.setTimestamp(2, Timestamp.valueOf(date.plusDays(1).atStartOfDay()));
                try (ResultSet ir = ip.executeQuery()) { if (ir.next()) itemCount = ir.getInt(1); }
            }

            // Tulis bagian atas laporan sampai ringkasan penjualan.
            out.append("                         TEAJI\n")
               .append("                  LAPORAN PENJUALAN HARIAN\n")
               .append(separator).append("\n")
               .append("Tanggal : ").append(date.format(DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.forLanguageTag("id-ID")))).append("\n")
               .append("Cakupan : Seluruh cabang\n")
               .append(separator).append("\n\n")
               .append("RINGKASAN PENJUALAN\n")
               .append(String.format(Locale.US, "Jumlah transaksi     : %d%n", transactionCount))
               .append(String.format(Locale.US, "Jumlah minuman terjual: %d%n", itemCount))
               .append("Subtotal             : ").append(rupiah).append(formatSalesNumber(subtotal)).append("\n")
               .append("Diskon / Reward      : ").append(rupiah).append(formatSalesNumber(discount)).append("\n")
               .append("TOTAL PENDAPATAN     : ").append(rupiah).append(formatSalesNumber(total)).append("\n\n")
               .append(separator).append("\n")
               .append("RINCIAN METODE PEMBAYARAN\n");

            // Query ketiga: rincian per metode pembayaran (jumlah transaksi dan nominal), dikelompokkan dengan GROUP BY.
            String paymentSql = "SELECT COALESCE(metode_pembayaran,'Tidak diketahui') AS metode, " +
                    "COUNT(*) AS jumlah, COALESCE(SUM(total),0) AS nominal " +
                    "FROM orders WHERE tanggal >= ? AND tanggal < ? " +
                    "GROUP BY metode_pembayaran ORDER BY metode_pembayaran";
            try (PreparedStatement pp = c.prepareStatement(paymentSql)) {
                pp.setTimestamp(1, Timestamp.valueOf(date.atStartOfDay()));
                pp.setTimestamp(2, Timestamp.valueOf(date.plusDays(1).atStartOfDay()));
                try (ResultSet pr = pp.executeQuery()) {
                    boolean hasPayment = false;
                    // Perulangan: tulis satu baris per metode pembayaran.
                    while (pr.next()) {
                        hasPayment = true;
                        out.append(String.format(Locale.US, "%-23s %3d transaksi  %s%s%n",
                                pr.getString("metode"), pr.getInt("jumlah"), rupiah,
                                formatSalesNumber(pr.getDouble("nominal"))));
                    }
                    // Kalau nggak ada transaksi sama sekali, tampilkan pesan khusus.
                    if (!hasPayment) out.append("Belum ada transaksi pada tanggal ini.\n");
                }
            }

            // Bagian penutup laporan: waktu laporan dibuat.
            out.append("\n").append(separator).append("\n")
               .append("Laporan dibuat : ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"))).append("\n")
               .append("                 TEAJI MANAGEMENT SYSTEM\n");
        }
        // Kembalikan laporan sebagai satu String.
        return out.toString();
    }

    // Format angka pakai titik pemisah ribuan, misal 1500000 jadi 1.500.000.
    private String formatSalesNumber(double value) {
        return String.format(Locale.US, "%,.0f", value).replace(',', '.');
    }

    // Hapus order berdasarkan id.
    public void delete(int id)throws SQLException{try(Connection c=getConnection();PreparedStatement p=c.prepareStatement("DELETE FROM orders WHERE id=?")){p.setInt(1,id);p.executeUpdate();}}
}
