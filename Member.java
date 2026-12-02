package main.java.model;

// Member turunan dari Person (inheritance), jadi id dan nama diwarisi. Di sini tinggal nambah nomor telepon dan reward.
public class Member extends Person {
    // Nomor telepon member, dipakai buat nyari member pas transaksi.
    private String nomorTelepon;
    // Reward (level dan stamp) milik member ini. Member "punya" satu Reward (relasi has-a).
    private Reward reward;

    // Constructor kosong, meneruskan ke constructor 3 parameter dengan id 0 dan data kosong.
    public Member() { this(0, "", ""); }
    // Constructor tanpa id, buat member baru yang belum disimpan ke database (id masih 0).
    public Member(String nama, String nomorTelepon) { this(0, nama, nomorTelepon); }
    // Constructor utama, constructor lain ujungnya manggil yang ini.
    public Member(int id, String nama, String nomorTelepon) {
        // Panggil constructor Person (parent) buat ngisi id dan nama.
        super(id, nama);
        // Kalau nomor telepon null diganti string kosong, biar nggak bikin error di tempat lain.
        this.nomorTelepon = nomorTelepon == null ? "" : nomorTelepon;
        // Tiap member baru otomatis dapat Reward baru (default level 1, stamp 0).
        this.reward = new Reward();
    }
    // Constructor yang sekalian nerima objek reward, dipakai kalau datanya sudah ada.
    public Member(int id, String nama, String nomorTelepon, Reward reward) {
        this(id, nama, nomorTelepon);
        // Kalau reward yang dikirim null, tetap dibuatkan Reward baru supaya reward nggak pernah null.
        this.reward = reward == null ? new Reward() : reward;
    }

    // Getter-setter nomor telepon.
    public void setNomorTelepon(String nomorTelepon) { this.nomorTelepon = nomorTelepon; }
    public String getNomorTelepon() { return nomorTelepon; }
    // Ambil objek reward milik member.
    public Reward getReward() { return reward; }
    // Ganti reward member, kalau null diganti Reward baru.
    public void setReward(Reward reward) { this.reward = reward == null ? new Reward() : reward; }
    // Jalan pintas buat ambil level reward, hasilnya 0 kalau reward null.
    public int getRewardLevel() { return reward == null ? 0 : reward.getLevel(); }
    // Jalan pintas buat ambil jumlah stamp, hasilnya 0 kalau reward null.
    public int getRewardStamp() { return reward == null ? 0 : reward.getStamp(); }
    // Jalan pintas buat teks progress stamp (misal "7/20") dan nama level, dipakai di tabel member.
    public String getRewardProgress() { return reward == null ? "0/20" : reward.getProgressText(); }
    public String getRewardLevelText() { return reward == null ? "Level 1 - Rookie" : reward.getLevelText(); }
}
