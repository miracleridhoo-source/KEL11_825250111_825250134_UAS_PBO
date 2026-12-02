package main.java.database;

import java.lang.reflect.Method;

/**
 * Adapter BCrypt sesuai materi TM14 tanpa membuat source project bergantung
 * secara compile-time pada jar jbcrypt. Tambahkan jbcrypt-0.4.jar saat runtime.
 */
// Class bantu buat hash dan ngecek password. final artinya nggak bisa diwariskan.
public final class PasswordUtil {
    // Constructor private supaya class ini nggak bisa dibuat objeknya, semua method-nya static.
    private PasswordUtil(){}
    // Ubah password asli jadi hash BCrypt, jadi yang disimpan di database bukan password mentah.
    public static String hash(String password){
        // BCrypt dipanggil lewat reflection (dicari lewat nama class), jadi kode ini nggak langsung bergantung ke jar jbcrypt saat compile.
        try {
            Class<?> bc=Class.forName("org.mindrot.jbcrypt.BCrypt");
            // Ambil method gensalt (bikin salt acak) dan hashpw (hitung hash).
            Method gensalt=bc.getMethod("gensalt", int.class);
            Method hashpw=bc.getMethod("hashpw", String.class,String.class);
            // Salt dibuat dengan cost 10, lalu password di-hash pakai salt itu.
            return (String)hashpw.invoke(null,password,(String)gensalt.invoke(null,10));
        // Kalau jar jbcrypt nggak ada, lempar error dengan pesan yang jelas.
        } catch(Exception e){ throw new IllegalStateException("jBCrypt tidak ditemukan. Tambahkan jbcrypt-0.4.jar.",e); }
    }
    // Cek password yang diketik cocok nggak dengan hash di database.
    public static boolean matches(String raw,String hash){
        try {
            Class<?> bc=Class.forName("org.mindrot.jbcrypt.BCrypt");
            // Pakai method checkpw dari BCrypt buat membandingkan.
            Method check=bc.getMethod("checkpw",String.class,String.class);
            return (Boolean)check.invoke(null,raw,hash);
        // Kalau ada error apa pun, dianggap nggak cocok (false).
        } catch(Exception e){ return false; }
    }
}
