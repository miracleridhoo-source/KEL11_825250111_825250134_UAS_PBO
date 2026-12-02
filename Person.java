package main.java.model;

// Class abstract jadi induk buat semua orang di sistem (Member dan Seller). Nggak bisa dibuat objeknya langsung, cuma bisa diwarisi.
public abstract class Person {
    // id orang, dari tabel person di database.
    private int id;
    // Nama orang.
    private String nama;

    // Constructor protected, artinya cuma bisa dipanggil dari class turunan. Versi kosong ini ngisi id 0 dan nama kosong.
    protected Person() { this(0, ""); }
    // Constructor dengan nama saja, id 0.
    protected Person(String nama) { this(0, nama); }
    // Constructor utama, nama null diganti string kosong biar aman.
    protected Person(int id, String nama) { this.id = id; this.nama = nama == null ? "" : nama; }

    // Getter-setter id.
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    // Getter nama.
    public String getNama() { return nama; }
    // Setter nama, kalau null diganti string kosong.
    public void setNama(String nama) { this.nama = nama == null ? "" : nama; }
}
