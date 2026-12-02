package main.java.model;

// Turunan MinumanTeaji yang nambah harga satuan, buat menu yang cuma punya satu harga (nggak ada pilihan Medium/Large).
// Harga Medium dan Large nggak didefinisikan ulang di sini, karena sudah diwarisi dari MinumanTeaji.
public class MinumanUkuran extends MinumanTeaji {
    // Atribut harga di class ini sendiri. Kalau hargaSatuan > 0 berarti menunya berharga tunggal.
    private double hargaSatuan;
    // Constructor kosong, langsung manggil constructor kosong parent.
    public MinumanUkuran(){super();}
    // Constructor buat menu dua ukuran (Medium dan Large). Harganya langsung disimpan di parent lewat super.
    public MinumanUkuran(String nama,String kategori,String rekomendasiTopping,double hm,double hl){
        super(nama,kategori,rekomendasiTopping,hm,hl);
    }
    // Constructor buat menu satu harga: harga Medium/Large di parent diisi 0, harga aslinya disimpan di hargaSatuan.
    public MinumanUkuran(String nama,String kategori,double hs){super(nama,kategori,"",0,0);hargaSatuan=hs;}
    // Constructor lengkap dengan id dan semua harga, dipakai pas data dibaca dari database.
    public MinumanUkuran(int id,String nama,String kategori,String rekomendasiTopping,double hm,double hl,double hs){
        super(id,nama,kategori,rekomendasiTopping,hm,hl);hargaSatuan=hs;
    }
    // Setter dan getter harga satuan.
    public void setHargaSatuan(double hargaSatuan){this.hargaSatuan=hargaSatuan;}
    public double getHargaSatuan(){return hargaSatuan;}
    // Selalu ngembaliin teks "Satuan".
    public String getUkuran(){return "Satuan";}
    // Harga tanpa milih ukuran: pakai harga satuan kalau ada, kalau nggak pakai harga Medium (dari parent).
    public double getHarga(){return hargaSatuan > 0 ? hargaSatuan : getHargaMedium();}
    // Override getHarga(ukuran) milik parent (polymorphism): kalau menu satuan selalu pakai harga satuan,
    // kalau bukan, pilih harga Medium atau Large sesuai ukuran (diambil dari parent).
    @Override public double getHarga(String ukuran){if(hargaSatuan>0)return hargaSatuan;return "Medium".equalsIgnoreCase(ukuran)?getHargaMedium():getHargaLarge();}
}
