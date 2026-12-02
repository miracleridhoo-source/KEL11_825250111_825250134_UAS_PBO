package main.java.model;

// Seller (kasir) turunan Person dan implement interface Login. Ini yang dipakai buat login ke aplikasi.
public class Seller extends Person implements Login {
    // Username dan password buat login.
    private String username;
    private String password;
    // Penanda apakah seller ini sudah berhasil login.
    private boolean authenticated;

    // Constructor kosong, nama defaultnya "Kasir Teaji".
    public Seller() { this(0, "Kasir Teaji", "", ""); }
    // Constructor tanpa id, buat seller baru yang belum disimpan ke database.
    public Seller(String nama, String username, String password) { this(0, nama, username, password); }
    // Constructor utama, id dan nama diteruskan ke Person lewat super.
    public Seller(int id, String nama, String username, String password) {
        // Panggil constructor parent (Person).
        super(id, nama);
        // Kalau username atau password null diganti string kosong.
        this.username = username == null ? "" : username;
        this.password = password == null ? "" : password;
    }

    // Setter username dan password.
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    // Getter username dan password.
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    // Getter-setter status login.
    public boolean isAuthenticated() { return authenticated; }
    public void setAuthenticated(boolean authenticated) { this.authenticated = authenticated; }

    // Belum diimplementasi di sini, pendaftaran seller lewat SellerController dan SellerDAO.
    @Override public void signUp() { throw new UnsupportedOperationException("Gunakan SellerController/DAO untuk sign up."); }
    // Sama, proses login-nya di SellerController dan SellerDAO.
    @Override public void signIn() { throw new UnsupportedOperationException("Gunakan SellerController/DAO untuk sign in."); }
}
