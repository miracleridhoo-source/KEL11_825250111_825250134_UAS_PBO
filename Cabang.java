package main.java.model;

// Class buat nyimpen data satu cabang/outlet Teaji (id, nama, alamat), dipakai pas kasir milih lokasi cabang.
public class Cabang {
    // Atribut dibuat private (enkapsulasi), aksesnya lewat getter dan setter di bawah.
    // id cabang, sama dengan kolom id di tabel cabang.
    private int id;
    // Nama cabang.
    private String nama;
    // Alamat lengkap cabang, ikut dicetak di struk.
    private String alamat;
    // Constructor kosong, otomatis ngisi nilai awal: id 0, nama dan alamat string kosong.
    public Cabang(){this(0,"","");}
    // Constructor lengkap, dipakai buat bikin objek dari data yang sudah ada (misalnya hasil baca database).
    public Cabang(int id,String nama,String alamat){this.id=id;this.nama=nama;this.alamat=alamat;}
    // Getter-setter id.
    public int getId(){return id;} public void setId(int id){this.id=id;}
    // Getter-setter nama.
    public String getNama(){return nama;} public void setNama(String nama){this.nama=nama;}
    // Getter-setter alamat.
    public String getAlamat(){return alamat;} public void setAlamat(String alamat){this.alamat=alamat;}
    // toString nentuin teks yang muncul kalau objek Cabang ditampilkan langsung, hasilnya "nama - alamat".
    @Override public String toString(){return nama+" - "+alamat;}
}
