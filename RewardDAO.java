package main.java.database;
import main.java.model.Reward;
import main.java.model.RewardHistory;
import java.sql.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

// DAO buat reward: stamp card member (tabel reward) dan riwayat reward (tabel reward_history).
public class RewardDAO extends BaseDAO {
    // Penanda tabel reward_history sudah dipastikan ada, supaya DDL cuma dijalankan sekali per aplikasi.
    private static boolean schemaReady = false;
    // Format tanggal yang ditampilkan di tabel riwayat reward.
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    // Kolom yang dibaca dari reward_history.
    private static final String HIST_COLS = "id,member_id,level,tipe,tahap,judul,deskripsi,kategori_berlaku,kuota_total,kuota_terpakai,status,earned_at,claimed_at,used_at,order_id,milestone,upsize";

    // Bikin tabel reward_history kalau belum ada (aman dipanggil berkali-kali). Skrip yang sama ada di sql/reward_schema.sql.
    public static synchronized void ensureSchema() throws SQLException {
        if (schemaReady) return;
        try (Connection c = PostgreSQLConnection.getConnection(); Statement st = c.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS reward_history("
                    + "id SERIAL PRIMARY KEY,"
                    + "member_id INTEGER NOT NULL,"
                    + "level INTEGER NOT NULL,"
                    + "tipe VARCHAR(20) NOT NULL,"
                    + "tahap VARCHAR(20) NOT NULL,"
                    + "judul VARCHAR(150) NOT NULL,"
                    + "deskripsi TEXT,"
                    + "kategori_berlaku TEXT NOT NULL DEFAULT 'ALL',"
                    + "kuota_total INTEGER NOT NULL DEFAULT 1,"
                    + "kuota_terpakai INTEGER NOT NULL DEFAULT 0,"
                    + "status VARCHAR(20) NOT NULL DEFAULT 'TERSEDIA',"
                    + "earned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                    + "claimed_at TIMESTAMP,"
                    + "used_at TIMESTAMP,"
                    + "order_id INTEGER)");
            // Kolom tambahan sistem 10/15/20: stamp ke berapa reward didapat, dan penanda free upsize. Aman untuk tabel lama (ditambah kalau belum ada).
            st.execute("ALTER TABLE reward_history ADD COLUMN IF NOT EXISTS milestone INTEGER NOT NULL DEFAULT 0");
            st.execute("ALTER TABLE reward_history ADD COLUMN IF NOT EXISTS upsize BOOLEAN NOT NULL DEFAULT FALSE");
            st.execute("CREATE INDEX IF NOT EXISTS idx_reward_history_member ON reward_history(member_id)");
        }
        schemaReady = true;
    }

    // ---------- Stamp card (tabel reward) ----------
    // Ubah satu baris hasil query jadi objek Reward.
    private Reward map(ResultSet r) throws SQLException { return new Reward(r.getInt("id"), r.getInt("member_id"), r.getInt("level"), r.getInt("stamp")); }
    // Ambil reward milik member. Kalau datanya nggak ada, dibalikin Reward baru dengan nilai default (Level 1, stamp 0).
    public Reward findByMemberId(int memberId) throws SQLException {
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement("SELECT id,member_id,level,stamp FROM reward WHERE member_id=? ORDER BY id LIMIT 1")) {
            p.setInt(1, memberId);
            try (ResultSet r = p.executeQuery()) { if (r.next()) return map(r); }
        }
        Reward baru = new Reward(); baru.setMemberId(memberId); return baru;
    }
    // Tambah data reward baru, id dari database diset ke objek.
    public void create(Reward x) throws SQLException {
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement("INSERT INTO reward(member_id,level,stamp) VALUES (?,?,?) RETURNING id")) {
            p.setInt(1, x.getMemberId()); p.setInt(2, x.getLevel()); p.setInt(3, x.getStamp());
            try (ResultSet r = p.executeQuery()) { r.next(); x.setId(r.getInt(1)); }
        }
    }
    // Simpan perubahan level dan stamp berdasarkan member_id.
    public void update(Reward x) throws SQLException {
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement("UPDATE reward SET level=?,stamp=? WHERE member_id=?")) {
            p.setInt(1, x.getLevel()); p.setInt(2, x.getStamp()); p.setInt(3, x.getMemberId()); p.executeUpdate();
        }
    }
    // Hapus reward milik satu member (stamp card dan riwayat reward-nya).
    public void deleteByMember(int memberId) throws SQLException {
        ensureSchema();
        try (Connection c = getConnection()) {
            try (PreparedStatement p = c.prepareStatement("DELETE FROM reward_history WHERE member_id=?")) { p.setInt(1, memberId); p.executeUpdate(); }
            try (PreparedStatement p = c.prepareStatement("DELETE FROM reward WHERE member_id=?")) { p.setInt(1, memberId); p.executeUpdate(); }
        }
    }

    // ---------- Stamp otomatis saat transaksi berhasil ----------
    // Tambah stamp untuk member (1 stamp per cup berbayar). WAJIB dipanggil di dalam transaksi database yang sama dengan penyimpanan order,
    // jadi kalau order gagal/dibatalkan (rollback) stamp juga tidak bertambah.
    // Baris reward dikunci (FOR UPDATE) supaya dua transaksi bersamaan tidak saling menimpa.
    // Hasilnya daftar reward baru yang didapat dari stamp ini (kosong kalau belum ada).
    public List<RewardHistory> awardStampInTx(Connection c, int memberId, int jumlahStamp) throws SQLException {
        if (jumlahStamp <= 0) return new ArrayList<>();
        // Pastikan member punya baris reward (member lama yang datanya belum ada dibuatkan Level 1, stamp 0).
        try (PreparedStatement p = c.prepareStatement("INSERT INTO reward(member_id,level,stamp) SELECT CAST(? AS INTEGER),1,0 WHERE NOT EXISTS (SELECT 1 FROM reward WHERE member_id=?)")) {
            p.setInt(1, memberId); p.setInt(2, memberId); p.executeUpdate();
        }
        Reward rw;
        try (PreparedStatement p = c.prepareStatement("SELECT id,member_id,level,stamp FROM reward WHERE member_id=? ORDER BY id LIMIT 1 FOR UPDATE")) {
            p.setInt(1, memberId);
            try (ResultSet r = p.executeQuery()) { if (!r.next()) throw new SQLException("Data reward member tidak ditemukan."); rw = map(r); }
        }
        // Hitung stamp, level, dan reward baru lewat model Reward (aturan level ada di sana).
        List<RewardHistory> baru = rw.tambahStamp(jumlahStamp);
        try (PreparedStatement p = c.prepareStatement("UPDATE reward SET level=?,stamp=? WHERE id=?")) {
            p.setInt(1, rw.getLevel()); p.setInt(2, rw.getStamp()); p.setInt(3, rw.getId()); p.executeUpdate();
        }
        for (RewardHistory h : baru) insertHistory(c, h);
        return baru;
    }

    // Simpan satu reward baru ke riwayat (status TERSEDIA), id dari database diset ke objek.
    private void insertHistory(Connection c, RewardHistory h) throws SQLException {
        String q = "INSERT INTO reward_history(member_id,level,tipe,tahap,judul,deskripsi,kategori_berlaku,kuota_total,kuota_terpakai,status,milestone,upsize) VALUES (?,?,?,?,?,?,?,?,0,?,?,?) RETURNING id";
        try (PreparedStatement p = c.prepareStatement(q)) {
            p.setInt(1, h.getMemberId()); p.setInt(2, h.getLevel()); p.setString(3, h.getTipe()); p.setString(4, h.getTahap());
            p.setString(5, h.getJudul()); p.setString(6, h.getDeskripsi()); p.setString(7, h.getKategoriBerlaku());
            p.setInt(8, h.getKuotaTotal()); p.setString(9, RewardHistory.STATUS_TERSEDIA);
            p.setInt(10, h.getMilestone()); p.setBoolean(11, h.isUpsize());
            try (ResultSet r = p.executeQuery()) { r.next(); h.setId(r.getInt(1)); h.setStatus(RewardHistory.STATUS_TERSEDIA); }
        }
    }

    // ---------- Klaim dan pemakaian reward ----------
    // Klaim reward. Cuma bisa SATU kali: update hanya berhasil kalau statusnya masih TERSEDIA.
    public void claim(int rewardId, int memberId) throws SQLException {
        ensureSchema();
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement("UPDATE reward_history SET status='DIKLAIM',claimed_at=CURRENT_TIMESTAMP WHERE id=? AND member_id=? AND status='TERSEDIA'")) {
            p.setInt(1, rewardId); p.setInt(2, memberId);
            if (p.executeUpdate() == 0) throw new SQLException("Reward tidak bisa diklaim (sudah diklaim sebelumnya atau tidak tersedia).");
        }
    }
    // Pakai reward di transaksi (kurangi kuota). Dipanggil di dalam transaksi yang sama dengan penyimpanan order.
    // Ditolak kalau reward belum diklaim, bukan milik member ini, atau kuotanya tidak cukup. Kuota habis -> status DIGUNAKAN.
    public void useInTx(Connection c, int rewardId, int memberId, int jumlah, int orderId) throws SQLException {
        int total, terpakai; String status; int pemilik;
        try (PreparedStatement p = c.prepareStatement("SELECT member_id,kuota_total,kuota_terpakai,status FROM reward_history WHERE id=? FOR UPDATE")) {
            p.setInt(1, rewardId);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) throw new SQLException("Reward tidak ditemukan.");
                pemilik = r.getInt(1); total = r.getInt(2); terpakai = r.getInt(3); status = r.getString(4);
            }
        }
        if (pemilik != memberId) throw new SQLException("Reward ini bukan milik member yang dipilih.");
        if (!RewardHistory.STATUS_DIKLAIM.equals(status)) throw new SQLException("Reward belum diklaim atau sudah habis digunakan.");
        if (jumlah <= 0 || terpakai + jumlah > total) throw new SQLException("Kuota reward tidak cukup.");
        int terpakaiBaru = terpakai + jumlah;
        String statusBaru = terpakaiBaru >= total ? RewardHistory.STATUS_DIGUNAKAN : RewardHistory.STATUS_DIKLAIM;
        try (PreparedStatement p = c.prepareStatement("UPDATE reward_history SET kuota_terpakai=?,status=?,used_at=CURRENT_TIMESTAMP,order_id=? WHERE id=?")) {
            p.setInt(1, terpakaiBaru); p.setString(2, statusBaru); p.setInt(3, orderId); p.setInt(4, rewardId); p.executeUpdate();
        }
    }

    // ---------- Riwayat reward ----------
    // Ubah satu baris reward_history jadi objek RewardHistory.
    private RewardHistory mapHistory(ResultSet r) throws SQLException {
        RewardHistory h = new RewardHistory();
        h.setId(r.getInt("id")); h.setMemberId(r.getInt("member_id")); h.setLevel(r.getInt("level"));
        h.setTipe(r.getString("tipe")); h.setTahap(r.getString("tahap")); h.setJudul(r.getString("judul")); h.setDeskripsi(r.getString("deskripsi"));
        h.setKategoriBerlaku(r.getString("kategori_berlaku")); h.setKuotaTotal(r.getInt("kuota_total")); h.setKuotaTerpakai(r.getInt("kuota_terpakai"));
        h.setStatus(r.getString("status")); h.setOrderId(r.getInt("order_id"));
        h.setMilestone(r.getInt("milestone")); h.setUpsize(r.getBoolean("upsize"));
        Timestamp e = r.getTimestamp("earned_at"), cl = r.getTimestamp("claimed_at"), u = r.getTimestamp("used_at");
        h.setEarnedAt(e == null ? "" : e.toLocalDateTime().format(FMT));
        h.setClaimedAt(cl == null ? "" : cl.toLocalDateTime().format(FMT));
        h.setUsedAt(u == null ? "" : u.toLocalDateTime().format(FMT));
        return h;
    }
    // Method bantu: jalankan query riwayat dengan kondisi WHERE tertentu (memberId <= 0 berarti semua member).
    private List<RewardHistory> queryHistory(String where, int memberId) throws SQLException {
        ensureSchema();
        List<RewardHistory> out = new ArrayList<>();
        boolean pakaiMember = memberId > 0;
        String q = "SELECT " + HIST_COLS + " FROM reward_history WHERE " + (pakaiMember ? "member_id=? AND " : "") + where + " ORDER BY earned_at DESC, id DESC";
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement(q)) {
            if (pakaiMember) p.setInt(1, memberId);
            try (ResultSet r = p.executeQuery()) { while (r.next()) out.add(mapHistory(r)); }
        }
        return out;
    }
    // Seluruh riwayat reward satu member (terbaru di atas).
    public List<RewardHistory> findByMember(int memberId) throws SQLException { return queryHistory("1=1", memberId); }
    // Seluruh riwayat reward semua member.
    public List<RewardHistory> findAllHistory() throws SQLException { return queryHistory("1=1", 0); }
    // Reward yang sudah didapat tapi belum diklaim (tombol Klaim aktif).
    public List<RewardHistory> findClaimable(int memberId) throws SQLException { return queryHistory("status='TERSEDIA'", memberId); }
    // Reward yang sudah diklaim dan masih punya kuota (bisa dipakai di transaksi).
    public List<RewardHistory> findUsable(int memberId) throws SQLException { return queryHistory("status='DIKLAIM' AND kuota_terpakai<kuota_total", memberId); }
    // Jumlah reward siap klaim per member, dipakai di tabel progress member.
    public Map<Integer, Integer> countClaimableByMember() throws SQLException {
        ensureSchema();
        Map<Integer, Integer> out = new HashMap<>();
        try (Connection c = getConnection(); PreparedStatement p = c.prepareStatement("SELECT member_id,COUNT(*) FROM reward_history WHERE status='TERSEDIA' GROUP BY member_id"); ResultSet r = p.executeQuery()) {
            while (r.next()) out.put(r.getInt(1), r.getInt(2));
        }
        return out;
    }
}
