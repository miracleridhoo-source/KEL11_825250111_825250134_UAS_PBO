package main.java.view;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/** Pemuat gambar/ikon untuk antarmuka (hanya urusan tampilan). */
public final class UiAssets {
    // Daftar lokasi yang dicari buat nemuin gambar, dicoba urut dari atas.
    private static final String[] BASES = {"/main/resources/images/", "/images/"};
    // Penyimpan gambar yang sudah dimuat (key = path), biar gambar yang sama nggak dibaca ulang dari file.
    private static final Map<String, Image> CACHE = new HashMap<>();

    // Constructor private, class ini cuma dipakai lewat method static.
    private UiAssets() {}

    /** Memuat gambar dari folder images, mis. "drinks/signature.png". Mengembalikan null jika tidak ditemukan. */
    // Ambil gambar berdasarkan path relatif. Hasilnya null kalau nggak ketemu.
    public static Image image(String relativePath) {
        // Kalau sudah pernah dimuat, langsung dikasih dari cache.
        if (CACHE.containsKey(relativePath)) return CACHE.get(relativePath);
        Image loaded = null;
        // Perulangan: coba tiap lokasi sampai gambarnya ketemu.
        for (String base : BASES) {
            try (InputStream in = UiAssets.class.getResourceAsStream(base + relativePath)) {
                // Kalau file ditemukan, dibuat jadi Image lalu perulangan berhenti.
                if (in != null) { loaded = new Image(in); break; }
            } catch (IOException ignored) { }
        }
        // Simpan hasilnya ke cache (termasuk null kalau nggak ketemu) biar nggak dicari lagi.
        CACHE.put(relativePath, loaded);
        return loaded;
    }

    /** Ikon berwarna: name = dashboard/order/member/..., color = white/green/gold/red/gray. */
    // Bikin ikon dari file "icons/nama_warna.png" dengan ukuran sesuai parameter size.
    public static ImageView icon(String name, String color, double size) {
        ImageView view = new ImageView(image("icons/" + name + "_" + color + ".png"));
        // Atur lebar dan tinggi ikon, dan preserveRatio menjaga perbandingan gambar biar nggak gepeng.
        view.setFitWidth(size);
        view.setFitHeight(size);
        view.setPreserveRatio(true);
        return view;
    }
}
