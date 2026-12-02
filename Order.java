package main.java.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Order = satu transaksi pembelian. Implement interface Struk, jadi wajib punya getReceiptText dan cetak.
public class Order implements Struk {
    // ===== Atribut (urutan dan nama sama persis dengan Class Diagram) =====
    // Daftar item yang dipesan. "final" artinya list-nya nggak bisa diganti, tapi isinya tetap boleh ditambah.
    private final ArrayList<OrderItem> listItem = new ArrayList<>();
    // id order dari database.
    private int id;
    // Member yang beli, null kalau pelanggannya non-member.
    private Member member;
    // Kasir yang melayani dan cabang tempat transaksi. Berupa objek (relasi ke Seller dan Cabang), di database disimpan sebagai seller_id dan cabang_id.
    private Seller seller;
    private Cabang cabang;
    // Data transaksi: nama pelanggan, tanggal, nomor struk, kode order.
    private String namaPelanggan = "";
    private String tanggal = "";
    private String receiptNo = "";
    private String orderID = "";
    // Tipe order (default Dine In).
    private String typeOrder = "Dine In";
    // Nomor antrian.
    private int queueNo;
    // subtotal = jumlah harga item, total = hasil akhir, discount = potongan, pembayaran = uang yang dibayar.
    private double subtotal;
    private double total;
    private double discount;
    private double pembayaran;
    // Ringkasan reward yang dipakai dan metode pembayaran (default Cash).
    private String rewardSummary = "";
    private String metodePembayaran = "Cash";
    // Reward yang dipakai di transaksi ini (disimpan bareng order), dan reward baru yang didapat member dari transaksi ini.
    private final List<RewardUsage> rewardUsages = new ArrayList<>();
    private final List<RewardHistory> rewardBaru = new ArrayList<>();
    // Jumlah stamp yang didapat member dari order ini (diisi saat order disimpan).
    private int stampDidapat;

    // Constructor kosong.
    public Order(){}
    // Constructor yang langsung nerima daftar item dan member, kalau daftar item null dilewati.
    public Order(ArrayList<OrderItem> items,Member member){if(items!=null)listItem.addAll(items);this.member=member;}

    // Getter-setter id.
    public int getId(){return id;} public void setId(int id){this.id=id;}
    // Ambil daftar item pesanan.
    public ArrayList<OrderItem> getListItem(){return listItem;}
    // Getter-setter member (null kalau pelanggannya non-member).
    public Member getMember(){return member;} public void setMember(Member member){this.member=member;}
    // Getter-setter kasir dan cabang. Nama dan alamat cabang diambil lewat objek Cabang.
    public Seller getSeller(){return seller;} public void setSeller(Seller seller){this.seller=seller;}
    public Cabang getCabang(){return cabang;} public void setCabang(Cabang cabang){this.cabang=cabang;}
    // Getter-setter data pelanggan dan identitas transaksi (nama, antrian, tanggal, nomor struk, kode order, tipe order).
    public void setNamaPelanggan(String namaPelanggan){this.namaPelanggan=namaPelanggan;} public String getNamaPelanggan(){return namaPelanggan;}
    public void setQueueNo(int queueNo){this.queueNo=queueNo;} public int getQueueNo(){return queueNo;}
    public void setTanggal(String tanggal){this.tanggal=tanggal;} public String getTanggal(){return tanggal;}
    public void setReceiptNo(String receiptNo){this.receiptNo=receiptNo;} public String getReceiptNo(){return receiptNo;}
    public void setOrderID(String orderID){this.orderID=orderID;} public String getOrderID(){return orderID;}
    public void setTypeOrder(String typeOrder){this.typeOrder=typeOrder;} public String getTypeOrder(){return typeOrder;}
    // setDiscount menimpa nilai diskon.
    public void setDiscount(double discount){this.discount=discount;} public double getDiscount(){return discount;}
    // addDiscount menambah ke diskon yang sudah ada (diakumulasi).
    public void addDiscount(double v){discount+=v;}
    // Getter-setter ringkasan reward.
    public void setRewardSummary(String rewardSummary){this.rewardSummary=rewardSummary==null?"":rewardSummary;} public String getRewardSummary(){return rewardSummary;}
    // Nambah teks reward, kalau sudah ada isinya dipisah pakai "; " supaya beberapa reward bisa digabung.
    public void addRewardSummary(String v){if(v!=null&&!v.isBlank()){if(!rewardSummary.isBlank())rewardSummary+="; ";rewardSummary+=v;}}
    // Daftar reward yang dipakai di order ini dan reward baru yang didapat dari order ini (diisi saat order disimpan).
    public List<RewardUsage> getRewardUsages(){return rewardUsages;}
    public void addRewardUsage(int rewardId,int jumlah){if(rewardId>0&&jumlah>0)rewardUsages.add(new RewardUsage(rewardId,jumlah));}
    public List<RewardHistory> getRewardBaru(){return rewardBaru;}
    public int getStampDidapat(){return stampDidapat;} public void setStampDidapat(int stampDidapat){this.stampDidapat=stampDidapat;}
    // Getter-setter uang yang dibayar.
    public void setPembayaran(double pembayaran){this.pembayaran=pembayaran;} public double getPembayaran(){return pembayaran;}
    // Getter-setter metode pembayaran.
    public void setMetodePembayaran(String metodePembayaran){this.metodePembayaran=metodePembayaran;} public String getMetodePembayaran(){return metodePembayaran;}
    // Getter subtotal dan total. Nilainya baru benar setelah hitungTotal dipanggil.
    public double getSubtotal(){return subtotal;} public double getTotal(){return total;}
    // Tambah item ke pesanan, item null diabaikan.
    public void addItem(OrderItem item){if(item!=null)listItem.add(item);}
    // Subtotal = jumlah harga semua item (stream ngambil harga tiap item terus dijumlahkan).
    public void hitungSubtotal(){subtotal=listItem.stream().mapToDouble(OrderItem::getHarga).sum();}
    // Hitung subtotal dulu, lalu total = subtotal dikurangi diskon. Math.max biar total nggak pernah minus.
    public void hitungTotal(){hitungSubtotal();total=Math.max(0,subtotal-discount);}
    // Kembalian = uang yang dibayar dikurangi total.
    public double hitungJumlahKembalian(){return pembayaran-total;}
    // Banyaknya item di pesanan, dalam bentuk teks.
    public String hitungJumlahItem(){return String.valueOf(listItem.size());}
    // Teks nama kasir buat struk, kalau nama kosong ditulis "Seller #id" dan kalau kasir belum diisi ditulis "-".
    public String getKasirText(){return seller==null?"-":(seller.getNama().isBlank()?"Seller #"+seller.getId():seller.getNama());}
    // Teks info member buat ditampilkan, kalau nggak ada member tulisannya "Non Member".
    public String getMemberText(){return member==null?"Non Member":member.getNama()+" | "+member.getNomorTelepon()+" | Level "+member.getReward().getLevel()+" ("+member.getReward().getNamaLevel()+") | Stamp "+member.getReward().getProgressText();}
    // Nyusun teks struk lengkap (gaya monospace, lebar 34 karakter), dipakai buat preview dan cetak.
    @Override public String getReceiptText(){
        // Pastikan total sudah dihitung ulang sebelum dicetak.
        hitungTotal();
        // Lebar struk 34 karakter.
        final int width = 34;
        // Garis pemisah antar bagian struk.
        String line = "-".repeat(width);
        // StringBuilder dipakai buat nyusun teks struk sepotong-sepotong.
        StringBuilder r = new StringBuilder();
        // dateText dan timeText buat tanggal dan jam. Awalnya dateText diisi tanggal mentah.
        String dateText = tanggal;
        String timeText = "";
        // Coba pecah tanggal "yyyy-MM-dd HH:mm:ss" jadi tanggal dan jam yang lebih rapi.
        try {
            java.time.LocalDateTime dt = java.time.LocalDateTime.parse(tanggal.replace(' ', 'T'));
            dateText = dt.format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy"));
            timeText = dt.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
        // Kalau formatnya nggak cocok, dibiarkan dan tetap pakai teks tanggal aslinya.
        } catch (Exception ignored) { }

        // Bagian atas struk: nama toko dan tagline di tengah.
        r.append(center("TEAJI", width)).append("\n")
         .append(center("TEA • ORDER • EXPERIENCE", width)).append("\n")
         .append(line).append("\n");
        // Nama dan alamat cabang (otomatis pindah baris kalau kepanjangan).
        appendWrapped(r, cabang == null ? "" : cabang.getNama(), width);
        appendWrapped(r, cabang == null ? "" : cabang.getAlamat(), width);
        // Nomor antrian.
        r.append(line).append("\n")
         .append(center("Queue No: " + queueNo, width)).append("\n")
         .append(line).append("\n");
        // Tanggal dan jam transaksi.
        appendWrapped(r, dateText + (timeText.isBlank() ? "" : "  " + timeText), width);
        // Nomor struk dan kode order.
        appendKeyValue(r, "Receipt No", receiptNo, width);
        appendKeyValue(r, "Order ID", orderID, width);
        // Nama kasir, kalau kosong ditulis "Seller #id".
        appendKeyValue(r, "Collected By", getKasirText(), width);
        r.append(line).append("\n");
        // Tipe order (Dine In atau Takeaway).
        appendWrapped(r, "1. " + ("Take Away".equalsIgnoreCase(typeOrder) ? "Take Away" : typeOrder), width);
        r.append(line).append("\n");

        // Perulangan buat nulis tiap item pesanan.
        for (OrderItem item : listItem) {
            // Kalau data minumannya nggak ada, ditulis "Menu" biar nggak error.
            String drinkName = item.getMinuman() == null ? "Menu" : item.getMinuman().getNama();
            // Nama minuman dan jumlahnya.
            appendWrapped(r, drinkName + " x" + item.getJumlah(), width);
            // Harga item.
            appendKeyValue(r, "Harga", "Rp " + formatRupiah(item.getHarga()), width);
            // Ukuran minuman.
            appendWrapped(r, "  " + item.getUkuran(), width);
            // Minuman gratis dari reward diberi keterangan.
            if (item.isRewardItem()) appendWrapped(r, "  REWARD - " + item.getRewardLabel() + " (FREE)", width);
            // Level es, gula, dan madu cuma ditulis kalau ada isinya dan bukan "-" (tanda tidak dipilih).
            if (!item.getIce().isBlank() && !"-".equals(item.getIce())) appendWrapped(r, "  ICE LEVEL - " + item.getIce(), width);
            if (!item.getSugar().isBlank() && !"-".equals(item.getSugar())) appendWrapped(r, "  SUGAR LEVEL - " + item.getSugar(), width);
            if (!item.getHoney().isBlank() && !"-".equals(item.getHoney())) appendWrapped(r, "  HONEY LEVEL - " + item.getHoney(), width);
            // Perulangan buat nulis semua topping di item ini.
            for (OrderItemTopping ot : item.getListTopping()) {
                String topping = "  TOPPING - " + ot.getTopping().getNama();
                // Kalau topping gratis (hasil tukar reward) ditambah tulisan "(FREE)".
                if (ot.isGratis()) topping += " (FREE)";
                appendWrapped(r, topping, width);
            }
        }

        // Bagian ringkasan pembayaran.
        r.append(line).append("\n");
        appendKeyValue(r, "Subtotal", "Rp " + formatRupiah(subtotal), width);
        // Baris diskon cuma muncul kalau ada diskon.
        if (discount > 0) appendKeyValue(r, "Discount / Reward", "-Rp " + formatRupiah(discount), width);
        appendKeyValue(r, "TOTAL", "Rp " + formatRupiah(total), width);
        // Metode bayar dan uang yang dibayarkan.
        appendKeyValue(r, metodePembayaran, "Rp " + formatRupiah(pembayaran), width);
        // Kembalian cuma ditampilkan buat pembayaran Cash.
        if ("Cash".equalsIgnoreCase(metodePembayaran))
            appendKeyValue(r, "Change", "Rp " + formatRupiah(hitungJumlahKembalian()), width);
        // Info reward kalau ada.
        if (!rewardSummary.isBlank()) appendWrapped(r, "Reward: " + rewardSummary, width);
        // Info member kalau transaksi ini pakai member.
        if (member != null) {
            appendWrapped(r, "Member: " + member.getNama(), width);
            appendWrapped(r, "Level: " + member.getReward().getLevel() + " (" + member.getReward().getNamaLevel() + ") | Stamp: " + member.getReward().getProgressText(), width);
        }
        // Bagian bawah struk: ucapan terima kasih.
        r.append(line).append("\n")
         .append(center("THANK YOU FOR ORDERING!", width)).append("\n")
         .append(center("SEE YOU AGAIN", width)).append("\n");
        // Hasil akhirnya satu String penuh.
        return r.toString();
    }

    // Taruh teks di tengah dengan nambah spasi di kiri. Kalau teksnya kepanjangan dipotong.
    private String center(String value, int width) {
        if (value == null) value = "";
        if (value.length() >= width) return value.substring(0, width);
        int left = (width - value.length()) / 2;
        return " ".repeat(left) + value;
    }

    // Nulis teks ke struk, kalau lebih panjang dari lebar struk dipecah jadi beberapa baris (dipotong di spasi).
    private void appendWrapped(StringBuilder out, String value, int width) {
        // Teks kosong atau null diabaikan.
        if (value == null || value.isBlank()) return;
        String remaining = value.trim();
        // Selama sisa teks masih kepanjangan, terus dipotong per baris.
        while (remaining.length() > width) {
            // Cari spasi terakhir sebelum batas lebar biar kata nggak terpotong di tengah.
            int cut = remaining.lastIndexOf(' ', width);
            // Kalau nggak ada spasi, terpaksa dipotong tepat di batas lebar.
            if (cut <= 0) cut = width;
            out.append(remaining, 0, cut).append("\n");
            remaining = remaining.substring(cut).trim();
        }
        out.append(remaining).append("\n");
    }

    // Nulis satu baris "label ...... nilai" dengan nilai rata kanan.
    private void appendKeyValue(StringBuilder out, String key, String value, int width) {
        String right = value == null ? "" : value;
        // Sisa ruang yang diisi spasi di antara label dan nilai.
        int spaces = width - key.length() - right.length();
        if (spaces >= 1) out.append(key).append(" ".repeat(spaces)).append(right).append("\n");
        // Kalau nggak muat dalam satu baris, label dan nilai ditulis di baris terpisah.
        else {
            appendWrapped(out, key, width);
            appendWrapped(out, right, width);
        }
    }
    // Format angka jadi gaya rupiah pakai titik pemisah ribuan, misal 25000 jadi 25.000.
    private String formatRupiah(double n){return String.format(Locale.US,"%,.0f",n).replace(',','.');}
    // Implementasi interface Struk: cetak menampilkan teks struk ke console (getReceiptText sudah ada di atas).
    @Override public void cetak(){System.out.println(getReceiptText());}
}
