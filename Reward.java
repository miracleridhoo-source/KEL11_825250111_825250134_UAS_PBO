package main.java.model;

import java.util.ArrayList;
import java.util.List;

// Data stamp card tiap member: level sekarang dan jumlah stamp di level itu.
// Aturan (stamp card ala Teazzi): tiap level = 20 stamp, dan ada 3 hadiah di stamp ke-10, ke-15, dan ke-20.
//   Level 1 Rookie      : 10 gratis 1 topping | 15 gratis 1 pure tea (bebas size)   | 20 gratis 1 minuman semua varian + free upsize
//   Level 2 Addict      : 10 gratis 2 topping | 15 gratis 1 milk tea (bebas size)   | 20 gratis 2 minuman semua varian + free upsize
//   Level 3 Fanatic     : 10 gratis 1 mystery menu (dipilih seller) | 15 gratis 1 fruit tea (bebas size) | 20 gratis 3 minuman semua varian + free upsize
//   Level 4 Trendsetter : 10 gratis 1 honey series | 15 gratis 1 house special milk tea (bebas size) | 20 gratis 4 minuman semua varian + free upsize
// Setelah stamp ke-20 di Level 4, level otomatis kembali ke Level 1 (riwayat reward tidak dihapus).
public class Reward {
    // Jumlah level dan stamp yang dibutuhkan untuk menyelesaikan SATU level (sama di semua level).
    public static final int LEVEL_MAKS = 4;
    public static final int STAMP_PER_LEVEL = 20;
    // Stamp ke berapa hadiah didapat di tiap level.
    public static final int[] MILESTONE = {10, 15, 20};
    private static final String[] NAMA = {"Rookie", "Addict", "Fanatic", "Trendsetter"};

    // id baris reward, id member pemiliknya, level sekarang (1-4), dan stamp yang terkumpul di level ini (0-19).
    private int id;
    private int memberId;
    private int level;
    private int stamp;

    // Constructor kosong: Level 1, stamp 0.
    public Reward() { this(0, 0, 1, 0); }
    // Constructor lengkap, dipakai pas data dibaca dari database.
    public Reward(int id, int memberId, int level, int stamp) {
        this.id = id; this.memberId = memberId;
        this.level = normalisasiLevel(level);
        // Stamp di level yang belum selesai selalu 0-19 (stamp ke-20 langsung menaikkan level).
        this.stamp = Math.max(0, Math.min(stamp, STAMP_PER_LEVEL - 1));
    }

    // ---------- Aturan level (static) ----------
    // Level di luar 1-4 dirapikan: kurang dari 1 jadi 1, lebih dari 4 diputar balik (5 jadi 1, dst).
    public static int normalisasiLevel(int l) { return l < 1 ? 1 : ((l - 1) % LEVEL_MAKS) + 1; }
    // Nama level (Rookie, Addict, Fanatic, Trendsetter).
    public static String namaLevel(int l) { return NAMA[normalisasiLevel(l) - 1]; }
    // Total stamp satu siklus penuh (Level 1 sampai Level 4) = 80.
    public static int totalSiklus() { return STAMP_PER_LEVEL * LEVEL_MAKS; }
    // Teks hadiah singkat untuk satu level dan milestone (10/15/20).
    public static String teksHadiah(int level, int milestone) { return RewardHistory.buat(0, level, milestone).getJudul(); }

    // ---------- Getter-setter ----------
    public int getId() { return id; } public void setId(int id) { this.id = id; }
    public int getMemberId() { return memberId; } public void setMemberId(int memberId) { this.memberId = memberId; }
    public int getLevel() { return level; } public void setLevel(int level) { this.level = normalisasiLevel(level); }
    public int getStamp() { return stamp; } public void setStamp(int stamp) { this.stamp = Math.max(0, Math.min(stamp, STAMP_PER_LEVEL - 1)); }

    // ---------- Info untuk ditampilkan ----------
    public String getNamaLevel() { return namaLevel(level); }
    // Stamp yang dibutuhkan di level ini (selalu 20).
    public int getStampDibutuhkan() { return STAMP_PER_LEVEL; }
    // Sisa stamp menuju akhir level ini.
    public int getSisaStamp() { return Math.max(0, STAMP_PER_LEVEL - stamp); }
    // Total stamp dalam satu siklus (0-80), dipakai buat progress keseluruhan.
    public int getTotalStamp() { return (level - 1) * STAMP_PER_LEVEL + stamp; }
    // Progress di level ini, nilai 0.0 sampai 1.0 (cocok buat ProgressBar).
    public double getProgress() { return Math.min(1.0, stamp / (double) STAMP_PER_LEVEL); }
    // Teks progress, misal "7/20".
    public String getProgressText() { return stamp + "/" + STAMP_PER_LEVEL; }
    // Teks level singkat, misal "Level 2 - Addict".
    public String getLevelText() { return "Level " + level + " - " + getNamaLevel(); }

    // Slogan sesuai level.
    public String getSloganLevel() {
        if (level == 1) return "keep drinking, rookie!";
        if (level == 2) return "welcome to the addict club!";
        if (level == 3) return "fanatic mode: on!";
        return "certified trendsetter";
    }

    // Hadiah milestone ke-i (0=stamp 10, 1=stamp 15, 2=stamp 20) di level ini.
    public String getHadiah(int indexMilestone) { return teksHadiah(level, MILESTONE[indexMilestone]); }
    // Daftar semua hadiah level ini, satu baris per milestone. Yang sudah dicapai diberi tanda centang.
    public String getDaftarHadiah() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < MILESTONE.length; i++) {
            if (i > 0) sb.append("\n");
            sb.append(stamp >= MILESTONE[i] ? "✔ " : "• ").append("Stamp ").append(MILESTONE[i]).append(": ").append(getHadiah(i));
        }
        return sb.toString();
    }
    // Keterangan hadiah berikutnya yang akan didapat dan sisa stampnya.
    public String getRewardBerikutnya() {
        for (int m : MILESTONE) {
            if (stamp < m) return (m - stamp) + " stamp lagi (stamp ke-" + m + "): " + teksHadiah(level, m);
        }
        return getSisaStamp() + " stamp lagi menuju Level " + (level == LEVEL_MAKS ? 1 : level + 1);
    }

    // ---------- Penambahan stamp ----------
    // Tambah stamp (1 per cup berbayar pada transaksi berhasil). Hasilnya daftar reward BARU yang didapat dari penambahan ini
    // (satu reward untuk tiap milestone 10/15/20 yang terlewati). Stamp ke-20 menyelesaikan level: level naik dan stamp mulai dari 0.
    // Setelah Level 4 selesai, level kembali ke Level 1.
    public List<RewardHistory> tambahStamp(int jumlah) {
        List<RewardHistory> baru = new ArrayList<>();
        for (int i = 0; i < jumlah; i++) {
            stamp++;
            for (int m : MILESTONE) if (stamp == m) baru.add(RewardHistory.buat(memberId, level, m));
            if (stamp >= STAMP_PER_LEVEL) {
                stamp = 0;
                level = level == LEVEL_MAKS ? 1 : level + 1;
            }
        }
        return baru;
    }
}
