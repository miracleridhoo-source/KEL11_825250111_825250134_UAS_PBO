package main.java.model;

import java.util.ArrayList;

// Satu item di pesanan: satu minuman lengkap dengan ukuran, level gula/madu/es, dan topping.
public class OrderItem {
    // ===== Atribut (urutan dan nama sama persis dengan Class Diagram) =====
    // id item dan id order induknya (kolom order_id di tabel order_item).
    private int id;
    private int orderId;
    // Minuman yang dipesan.
    private MinumanUkuran minuman;
    // Jumlah cup.
    private int jumlah;
    // Pilihan customisasi, sama dengan kolom ukuran, sugar, honey, ice di tabel order_item. Yang nggak berlaku diisi "-".
    private String ukuran = "";
    private String sugar = "-";
    private String honey = "-";
    private String ice = "-";
    // Penanda item ini hasil tukar reward, plus keterangannya.
    private boolean rewardItem;
    private String rewardLabel = "";
    // id reward (reward_history) yang dipakai untuk item ini, 0 kalau bukan item reward. Tidak disimpan ke database, hanya dipakai saat checkout.
    private int rewardId;
    // Topping yang dipilih. Tiap OrderItemTopping menyimpan topping, status gratis, dan harga saat transaksi.
    private final ArrayList<OrderItemTopping> listTopping = new ArrayList<>();

    // Constructor kosong.
    public OrderItem(){}
    // Getter-setter id dan id order.
    public int getId(){return id;} public void setId(int id){this.id=id;}
    public int getOrderId(){return orderId;} public void setOrderId(int orderId){this.orderId=orderId;}
    // Getter-setter minuman.
    public void setMinuman(MinumanUkuran minuman){this.minuman=minuman;} public MinumanUkuran getMinuman(){return minuman;}
    // Getter-setter jumlah.
    public void setJumlah(int jumlah){this.jumlah=jumlah;} public int getJumlah(){return jumlah;}
    // Getter-setter ukuran. Kalau null diganti string kosong.
    public void setUkuran(String ukuran){this.ukuran=ukuran==null?"":ukuran;} public String getUkuran(){return ukuran;}
    // Getter-setter sugar, honey, dan ice. Kalau null diganti "-" (artinya nggak dipilih).
    public void setSugar(String sugar){this.sugar=sugar==null?"-":sugar;} public String getSugar(){return sugar;}
    public void setHoney(String honey){this.honey=honey==null?"-":honey;} public String getHoney(){return honey;}
    public void setIce(String ice){this.ice=ice==null?"-":ice;} public String getIce(){return ice;}
    // Ambil daftar topping yang dipilih.
    public ArrayList<OrderItemTopping> getListTopping(){return listTopping;}
    // Tambah topping beserta status gratisnya. Harga topping saat ini langsung dicatat di OrderItemTopping.
    public void addTopping(Topping topping,boolean gratis){if(topping!=null)listTopping.add(new OrderItemTopping(topping,gratis,topping.getHarga()));}
    // Tambah OrderItemTopping yang sudah jadi, dipakai pas data dibaca dari database (harganya sudah tersimpan).
    public void addTopping(OrderItemTopping orderItemTopping){if(orderItemTopping!=null)listTopping.add(orderItemTopping);}
    // Getter-setter penanda item reward.
    public void setRewardItem(boolean rewardItem){this.rewardItem=rewardItem;} public boolean isRewardItem(){return rewardItem;}
    // Getter-setter keterangan reward.
    public void setRewardLabel(String rewardLabel){this.rewardLabel=rewardLabel==null?"":rewardLabel;} public String getRewardLabel(){return rewardLabel;}
    // Getter-setter id reward yang dipakai item ini.
    public void setRewardId(int rewardId){this.rewardId=rewardId;} public int getRewardId(){return rewardId;}
    // Apakah item ini punya topping gratis hasil reward.
    public boolean hasFreeTopping(){for(OrderItemTopping t:listTopping)if(t.getRewardId()>0)return true;return false;}
    // Item hasil reward (minuman gratis atau topping gratis) tidak boleh diubah lewat form, harus dihapus lalu reward dipakai ulang.
    public boolean isLockedByReward(){return rewardId>0||hasFreeTopping();}

    // Hitung harga item ini.
    public double getHarga(){
        // Kalau minuman belum diisi atau ukuran belum dipilih, harganya 0.
        if(minuman==null||ukuran.isEmpty())return 0;
        // Harga minuman sesuai ukuran dikali jumlah.
        double total=minuman.getHarga(ukuran)*jumlah;
        // Tambah harga topping, tapi yang gratis nggak dihitung.
        for(OrderItemTopping t:listTopping) if(!t.isGratis()) total+=t.getHarga();
        return total;
    }
    // Nyusun teks ringkas item buat ditampilkan di keranjang dan struk.
    public String getDetail(){
        // Kalau minuman kosong, teksnya kosong.
        if(minuman==null)return "";
        // Mulai dari nama minuman dan ukuran.
        StringBuilder d=new StringBuilder(minuman.getNama()).append(" | Size: ").append(getUkuran());
        // Gula, madu, dan es cuma ditambahkan kalau ada isinya (bukan "-").
        if(!"-".equals(getSugar())&&!getSugar().isEmpty())d.append(" | Sugar: ").append(getSugar());
        if(!"-".equals(getHoney())&&!getHoney().isEmpty())d.append(" | Honey: ").append(getHoney());
        if(!"-".equals(getIce())&&!getIce().isEmpty())d.append(" | Ice: ").append(getIce());
        // Jumlah cup.
        d.append(" | Qty: ").append(jumlah);
        // Kalau ada topping, ditulis dipisah koma, dan ditambah "(FREE)" kalau gratis.
        if(!listTopping.isEmpty()){
            d.append(" | Topping: ");
            for(int i=0;i<listTopping.size();i++){if(i>0)d.append(", ");d.append(listTopping.get(i).getTopping().getNama());if(listTopping.get(i).isGratis())d.append(" (FREE)");}
        }
        // Kalau item ini hasil reward, keterangannya ikut ditambahkan.
        if(rewardItem&&!rewardLabel.isEmpty())d.append(" | Reward: ").append(rewardLabel);
        return d.toString();
    }
}
