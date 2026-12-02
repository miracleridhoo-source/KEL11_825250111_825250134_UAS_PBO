package main.java.model;

// Catatan pemakaian satu reward di satu transaksi (reward mana dan berapa kuota yang dipakai).
// Disimpan ke database bersamaan dengan order, jadi kalau order gagal tersimpan reward juga tidak terpakai.
public class RewardUsage {
    private final int rewardId;
    private final int jumlah;
    public RewardUsage(int rewardId, int jumlah) { this.rewardId = rewardId; this.jumlah = jumlah; }
    public int getRewardId() { return rewardId; }
    public int getJumlah() { return jumlah; }
}
