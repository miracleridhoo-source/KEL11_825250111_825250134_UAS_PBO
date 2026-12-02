package main.java.model;

// Satu topping di dalam satu OrderItem. Mewakili satu baris tabel order_item_topping: topping yang dipilih, apakah gratis, dan harga saat transaksi.
public class OrderItemTopping {
    // id baris di tabel order_item_topping.
    private int id;
    // Topping yang dipilih (relasi ke class Topping).
    private Topping topping;
    // Penanda topping ini gratis (misalnya hasil tukar reward).
    private boolean gratis;
    // Harga topping saat transaksi dibuat. Disimpan terpisah supaya riwayat order nggak berubah kalau harga topping diganti.
    private double harga;
    // id reward (reward_history) yang membuat topping ini gratis, 0 kalau bukan hasil reward. Tidak disimpan ke database.
    private int rewardId;
    // True kalau topping ini ditambahkan oleh reward (bukan topping yang sudah dipilih pelanggan). Dipakai kalau reward dibatalkan. Tidak disimpan ke database.
    private boolean tambahanReward;

    // Constructor kosong.
    public OrderItemTopping() {}
    // Constructor tanpa id, buat topping baru di keranjang yang belum disimpan ke database.
    public OrderItemTopping(Topping topping, boolean gratis, double harga) { this(0, topping, gratis, harga); }
    // Constructor lengkap dengan id, dipakai pas data dibaca dari database.
    public OrderItemTopping(int id, Topping topping, boolean gratis, double harga) {
        this.id = id; this.topping = topping; this.gratis = gratis; this.harga = harga;
    }

    // Getter-setter id.
    public int getId() { return id; } public void setId(int id) { this.id = id; }
    // Getter-setter topping.
    public void setTopping(Topping topping) { this.topping = topping; } public Topping getTopping() { return topping; }
    // Getter-setter status gratis.
    public void setGratis(boolean gratis) { this.gratis = gratis; } public boolean isGratis() { return gratis; }
    // Getter-setter id reward yang dipakai topping ini.
    public int getRewardId() { return rewardId; } public void setRewardId(int rewardId) { this.rewardId = rewardId; }
    public boolean isTambahanReward() { return tambahanReward; } public void setTambahanReward(boolean tambahanReward) { this.tambahanReward = tambahanReward; }
    // Getter-setter harga saat transaksi.
    public void setHarga(double harga) { this.harga = harga; } public double getHarga() { return harga; }
}
