package main.java.model;

// Class induk buat produk Teaji: nama, kategori, topping yang direkomendasikan, dan harga Medium/Large.
// Class MinumanUkuran dan Topping mewarisi class ini.
public class MinumanTeaji {
    // id dari database.
    private int id;
    // Nama menu, kategori (misal Honey Series), dan topping yang disarankan.
    private String nama;
    private String kategori;
    private String rekomendasiTopping;
    // Harga ukuran Medium dan Large.
    private double hargaMedium;
    private double hargaLarge;

    // Constructor kosong, semua diisi nilai default (0 dan string kosong).
    public MinumanTeaji(){this(0,"","","",0,0);}
    // Constructor tanpa id, buat menu baru yang belum disimpan ke database.
    public MinumanTeaji(String nama,String kategori,String rekomendasiTopping,double hargaMedium,double hargaLarge){
        // id diisi 0 karena belum punya id dari database.
        this(0,nama,kategori,rekomendasiTopping,hargaMedium,hargaLarge);
    }
    // Constructor lengkap dengan id, dipakai pas data dibaca dari database.
    public MinumanTeaji(int id,String nama,String kategori,String rekomendasiTopping,double hargaMedium,double hargaLarge){
        // Simpan semua parameter ke atribut objek (this = objek yang lagi dibuat).
        this.id=id;this.nama=nama;this.kategori=kategori;this.rekomendasiTopping=rekomendasiTopping;
        this.hargaMedium=hargaMedium;this.hargaLarge=hargaLarge;
    }
    // Getter-setter id.
    public int getId(){return id;} public void setId(int id){this.id=id;}
    // Setter nama dan kategori.
    public void setNama(String nama){this.nama=nama;} public void setKategori(String kategori){this.kategori=kategori;}
    // Setter rekomendasi topping.
    public void setRekomendasiTopping(String rekomendasiTopping){this.rekomendasiTopping=rekomendasiTopping;}
    // Setter harga Medium dan Large.
    public void setHargaMedium(double hargaMedium){this.hargaMedium=hargaMedium;} public void setHargaLarge(double hargaLarge){this.hargaLarge=hargaLarge;}
    // Getter nama dan kategori.
    public String getNama(){return nama;} public String getKategori(){return kategori;}
    // Getter rekomendasi topping, harga Medium, dan harga Large.
    public String getRekomendasiTopping(){return rekomendasiTopping;} public double getHargaMedium(){return hargaMedium;} public double getHargaLarge(){return hargaLarge;}
    // Ambil harga sesuai ukuran: kalau "Medium" (huruf besar/kecil nggak masalah) pakai harga Medium, selain itu harga Large.
    public double getHarga(String ukuran){return "Medium".equalsIgnoreCase(ukuran)?hargaMedium:hargaLarge;}
}
