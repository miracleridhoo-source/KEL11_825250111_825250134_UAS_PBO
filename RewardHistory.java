package main.java.model;

// Satu reward yang pernah didapat member (riwayat reward). Tersimpan permanen di tabel reward_history,
// jadi tidak hilang walaupun level member sudah reset ke Level 1.
// Alur status: TERSEDIA (sudah didapat, belum diklaim) -> DIKLAIM (boleh dipakai) -> DIGUNAKAN (kuota habis).
public class RewardHistory {
    // Jenis reward: gratis topping, gratis minuman (varian tertentu / semua), atau mystery menu (dipilih seller).
    public static final String TIPE_MINUMAN = "DRINK";
    public static final String TIPE_TOPPING = "TOPPING";
    public static final String TIPE_MYSTERY = "MYSTERY";
    // Tahap reward lama (sebelum sistem 10/15/20) dipertahankan supaya data lama tetap terbaca.
    public static final String TAHAP_BONUS = "BONUS";
    public static final String TAHAP_UTAMA = "UTAMA";
    // Status reward.
    public static final String STATUS_TERSEDIA = "TERSEDIA";
    public static final String STATUS_DIKLAIM = "DIKLAIM";
    public static final String STATUS_DIGUNAKAN = "DIGUNAKAN";
    // Penanda reward berlaku untuk semua minuman.
    public static final String SEMUA_KATEGORI = "ALL";
    // Awalan aturan varian di kolom kategoriBerlaku: "NAME:pure tea" (nama mengandung teks) atau "CAT:Fruit Tea Series" (kategori sama persis).
    public static final String PREFIX_NAMA = "NAME:";
    public static final String PREFIX_KATEGORI = "CAT:";

    private int id;
    private int memberId;
    // Level saat reward ini didapat dan milestone-nya (10, 15, atau 20). Milestone 0 = reward lama.
    private int level;
    private int milestone;
    private String tipe = TIPE_MINUMAN;
    private String tahap = TAHAP_UTAMA;
    private String judul = "";
    private String deskripsi = "";
    // Aturan varian minuman yang boleh dipilih: "ALL", "NAME:...", "CAT:...", atau daftar kategori dipisah koma (data lama).
    private String kategoriBerlaku = SEMUA_KATEGORI;
    // Free upsize: minuman reward otomatis dibuat ukuran terbesar tanpa tambahan biaya.
    private boolean upsize;
    // Banyak minuman/topping gratis, dan berapa yang sudah dipakai.
    private int kuotaTotal = 1;
    private int kuotaTerpakai = 0;
    private String status = STATUS_TERSEDIA;
    // Waktu (sudah diformat) reward didapat, diklaim, dan terakhir dipakai. Kosong kalau belum.
    private String earnedAt = "", claimedAt = "", usedAt = "";
    // id order terakhir yang memakai reward ini (0 kalau belum dipakai).
    private int orderId;

    public RewardHistory() {}

    // Bikin reward baru (status TERSEDIA) sesuai level dan milestone (10/15/20).
    public static RewardHistory buat(int memberId, int level, int milestone) {
        int lv = Reward.normalisasiLevel(level);
        RewardHistory r = new RewardHistory();
        r.memberId = memberId; r.level = lv; r.milestone = milestone; r.status = STATUS_TERSEDIA;
        r.tahap = "POIN" + milestone;
        String lvl = "Level " + lv + " (" + Reward.namaLevel(lv) + ")";
        if (milestone == 10) {
            switch (lv) {
                case 1 -> r.atur(TIPE_TOPPING, 1, SEMUA_KATEGORI, false, "Gratis 1 topping");
                case 2 -> r.atur(TIPE_TOPPING, 2, SEMUA_KATEGORI, false, "Gratis 2 topping");
                case 3 -> r.atur(TIPE_MYSTERY, 1, SEMUA_KATEGORI, false, "Gratis 1 mystery menu");
                default -> r.atur(TIPE_MINUMAN, 1, PREFIX_KATEGORI + "Honey Series", false, "Gratis 1 Honey Series");
            }
        } else if (milestone == 15) {
            switch (lv) {
                case 1 -> r.atur(TIPE_MINUMAN, 1, PREFIX_NAMA + "pure tea", false, "Gratis 1 Pure Tea (bebas size)");
                case 2 -> r.atur(TIPE_MINUMAN, 1, PREFIX_NAMA + "milk tea", false, "Gratis 1 Milk Tea (bebas size)");
                case 3 -> r.atur(TIPE_MINUMAN, 1, PREFIX_KATEGORI + "Fruit Tea Series", false, "Gratis 1 Fruit Tea (bebas size)");
                default -> r.atur(TIPE_MINUMAN, 1, PREFIX_NAMA + "house special milk tea", false, "Gratis 1 House Special Milk Tea (bebas size)");
            }
        } else {
            r.atur(TIPE_MINUMAN, lv, SEMUA_KATEGORI, true, "Gratis " + lv + " minuman semua varian (free upsize)");
        }
        String isi = switch (r.tipe) {
            case TIPE_TOPPING -> "Pilih topping gratis lalu tentukan di minuman mana topping dipasang.";
            case TIPE_MYSTERY -> "Menu dipilih oleh seller (pelanggan tidak tahu menunya).";
            default -> r.upsize ? "Boleh memilih semua varian minuman, ukuran otomatis jadi paling besar (free upsize)." : "Pilih varian yang sesuai, ukuran bebas.";
        };
        r.deskripsi = "Hadiah stamp ke-" + milestone + " di " + lvl + ". " + isi
                + (TIPE_TOPPING.equals(r.tipe) ? "" : " Topping tambahan tetap dibayar.");
        return r;
    }
    // Method bantu buat mengisi aturan reward.
    private void atur(String tipe, int kuota, String aturan, boolean upsize, String judul) {
        this.tipe = tipe; this.kuotaTotal = kuota; this.kategoriBerlaku = aturan; this.upsize = upsize; this.judul = judul;
    }

    // Menu kolaborasi tidak boleh dipakai untuk reward minuman. Dikenali dari kata "kolaborasi"/"collab" di kategori atau nama menu.
    public static boolean isKolaborasi(String teks) {
        if (teks == null) return false;
        String t = teks.toLowerCase();
        return t.contains("kolaborasi") || t.contains("collab");
    }

    // ---------- Aturan pemakaian ----------
    // Reward yang berupa minuman (termasuk mystery menu).
    public boolean isMinuman() { return TIPE_MINUMAN.equals(tipe) || TIPE_MYSTERY.equals(tipe); }
    public boolean isMystery() { return TIPE_MYSTERY.equals(tipe); }
    public boolean isTopping() { return TIPE_TOPPING.equals(tipe); }
    // Sisa kuota gratis yang belum dipakai.
    public int getSisaKuota() { return Math.max(0, kuotaTotal - kuotaTerpakai); }
    // Tombol klaim aktif kalau reward sudah didapat tapi belum diklaim (cuma bisa diklaim satu kali).
    public boolean isBisaDiklaim() { return STATUS_TERSEDIA.equals(status); }
    // Boleh dipakai di transaksi kalau sudah diklaim dan kuota masih ada.
    public boolean isBisaDipakai() { return STATUS_DIKLAIM.equals(status) && getSisaKuota() > 0; }
    // Apakah minuman ini termasuk varian yang boleh dipilih untuk reward ini (bukan kolaborasi dan sesuai aturan varian).
    public boolean berlakuUntuk(MinumanTeaji minuman) {
        if (!isMinuman() || minuman == null) return false;
        if (isKolaborasi(minuman.getKategori()) || isKolaborasi(minuman.getNama())) return false;
        // Mystery menu dipilih seller dari semua menu, jadi aturan varian tidak membatasi.
        if (isMystery() || SEMUA_KATEGORI.equalsIgnoreCase(kategoriBerlaku)) return true;
        String nama = minuman.getNama() == null ? "" : minuman.getNama().trim().toLowerCase();
        String kategori = minuman.getKategori() == null ? "" : minuman.getKategori().trim();
        if (kategoriBerlaku.startsWith(PREFIX_NAMA)) return nama.contains(kategoriBerlaku.substring(PREFIX_NAMA.length()).trim().toLowerCase());
        if (kategoriBerlaku.startsWith(PREFIX_KATEGORI)) return kategoriBerlaku.substring(PREFIX_KATEGORI.length()).trim().equalsIgnoreCase(kategori);
        // Format lama: daftar kategori dipisah koma.
        for (String k : kategoriBerlaku.split(",")) if (k.trim().equalsIgnoreCase(kategori)) return true;
        return false;
    }
    // Teks varian yang berlaku, untuk pesan ke kasir.
    public String getVarianText() {
        if (isMystery()) return "mystery menu (dipilih seller)";
        if (SEMUA_KATEGORI.equalsIgnoreCase(kategoriBerlaku)) return "semua varian";
        if (kategoriBerlaku.startsWith(PREFIX_NAMA)) return "menu \"" + kategoriBerlaku.substring(PREFIX_NAMA.length()) + "\"";
        if (kategoriBerlaku.startsWith(PREFIX_KATEGORI)) return kategoriBerlaku.substring(PREFIX_KATEGORI.length());
        return kategoriBerlaku.replace(",", ", ");
    }

    // ---------- Teks untuk tabel dan combo box ----------
    public String getStatusText() {
        if (STATUS_TERSEDIA.equals(status)) return "Siap diklaim";
        if (STATUS_DIKLAIM.equals(status)) return kuotaTerpakai > 0 ? "Diklaim - sisa " + getSisaKuota() + " dari " + kuotaTotal : "Diklaim - belum dipakai";
        return "Sudah digunakan";
    }
    public String getLevelText() { return "Level " + level + " (" + Reward.namaLevel(level) + ")"; }
    // Stamp ke berapa reward ini didapat, misal "10/20". Kosong untuk reward lama.
    public String getMilestoneText() { return milestone > 0 ? milestone + "/" + Reward.STAMP_PER_LEVEL : "-"; }
    public String getKuotaText() { return getSisaKuota() + "/" + kuotaTotal; }
    // Tampilan di combo box pilihan reward.
    @Override public String toString() { return judul + " - " + getLevelText() + " - stamp " + milestone + " - sisa " + getSisaKuota() + "/" + kuotaTotal; }

    // ---------- Getter-setter ----------
    public int getId() { return id; } public void setId(int id) { this.id = id; }
    public int getMemberId() { return memberId; } public void setMemberId(int memberId) { this.memberId = memberId; }
    public int getLevel() { return level; } public void setLevel(int level) { this.level = level; }
    public int getMilestone() { return milestone; } public void setMilestone(int milestone) { this.milestone = milestone; }
    public String getTipe() { return tipe; } public void setTipe(String tipe) { this.tipe = tipe; }
    public String getTahap() { return tahap; } public void setTahap(String tahap) { this.tahap = tahap; }
    public String getJudul() { return judul; } public void setJudul(String judul) { this.judul = judul == null ? "" : judul; }
    public String getDeskripsi() { return deskripsi; } public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi == null ? "" : deskripsi; }
    public String getKategoriBerlaku() { return kategoriBerlaku; } public void setKategoriBerlaku(String kategoriBerlaku) { this.kategoriBerlaku = kategoriBerlaku == null || kategoriBerlaku.isBlank() ? SEMUA_KATEGORI : kategoriBerlaku; }
    public boolean isUpsize() { return upsize; } public void setUpsize(boolean upsize) { this.upsize = upsize; }
    public int getKuotaTotal() { return kuotaTotal; } public void setKuotaTotal(int kuotaTotal) { this.kuotaTotal = kuotaTotal; }
    public int getKuotaTerpakai() { return kuotaTerpakai; } public void setKuotaTerpakai(int kuotaTerpakai) { this.kuotaTerpakai = kuotaTerpakai; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public String getEarnedAt() { return earnedAt; } public void setEarnedAt(String earnedAt) { this.earnedAt = earnedAt == null ? "" : earnedAt; }
    public String getClaimedAt() { return claimedAt; } public void setClaimedAt(String claimedAt) { this.claimedAt = claimedAt == null ? "" : claimedAt; }
    public String getUsedAt() { return usedAt; } public void setUsedAt(String usedAt) { this.usedAt = usedAt == null ? "" : usedAt; }
    public int getOrderId() { return orderId; } public void setOrderId(int orderId) { this.orderId = orderId; }
}
