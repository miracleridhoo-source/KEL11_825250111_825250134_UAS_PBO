# MinumanTeaji

Project ini mengikuti struktur dan pola project `fxml.zip` yang diberikan sebagai contoh.

```text
src/
  App.java
  main/java/controller/
  main/java/database/
  main/java/model/
  main/java/service/
  main/java/view/
  main/resources/
    *.fxml
    css/style.css
    invoice/invoice.html
lib/
  (kosong; library disediakan/dimasukkan sendiri)
sql/
.vscode/
```

## JDK
Gunakan JDK 25.

## Library
Tidak ada JAR library yang disertakan di ZIP ini dan tidak ada `java.project.referencedLibraries` yang dipaksakan di `.vscode/settings.json`.
Silakan masukkan/atur library sendiri sesuai SDK dan driver yang kamu gunakan.

## JavaFX
`.vscode/launch.json` mengikuti pola contoh dan memakai JavaFX SDK 27. Jika lokasi SDK berbeda, ubah `--module-path` di file tersebut.

## PostgreSQL
Koneksi database ada di:

`src/main/java/database/PostgreSQLConnection.java`

Isi `URL`, `USER`, dan `PASSWORD` sesuai PostgreSQL milikmu.

## Menjalankan
1. Masukkan library JavaFX dan PostgreSQL milikmu sendiri.
2. Sesuaikan `--module-path` pada `.vscode/launch.json`.
3. Jalankan konfigurasi **Run JavaFX App**.

Tidak menggunakan Maven.

## Katalog dan pemesanan Teaji

Halaman **Menu Minuman** dan **Order** sekarang membuka katalog/pemesanan. Saat halaman dibuka, `MenuSeeder` akan memasukkan katalog awal minuman dan topping dari data CLI jika kombinasi nama + kategori belum tersedia di database. Seeder tidak menghapus data yang sudah ada.

Katalog mengikuti kategori Signature Selection, Deep Roast Oolong Tea, Four Seasons Oolong Tea, Fruit Tea Series, Soy Milk Tea Series, dan Honey Series. Halaman pemesanan menyediakan pilihan ukuran, sugar/honey level, ice level, topping, jumlah cup, keranjang, pencarian/registrasi member menggunakan nomor telepon, pembayaran Cash/QRIS, serta tampilan struk.

Catatan: database PostgreSQL harus sudah memiliki tabel `minuman_teaji`, `minuman_ukuran`, `topping`, `person`, `member`, `reward`, `orders`, `order_item`, dan `order_item_topping` sesuai kolom yang digunakan DAO. ID menu dibuat otomatis oleh database dan memang tidak diketik manual.


## Revisi keranjang dan struk (20 November 2026)
- Pilih item pada keranjang untuk memuat kembali ukuran, sugar/honey level, ice level, dan topping ke form customisasi.
- Tekan **Update Item Terpilih** untuk menyimpan perubahan; tombol Hapus tetap tersedia. Setiap cup pada keranjang ditampilkan sebagai item tersendiri.
- **Preview Invoice** menampilkan isi struk berdasarkan Order ID.
- **Cetak Invoice** membuat file HTML struk pada folder `invoice`, membuka tampilan cetak, lalu menampilkan dialog printer melalui JavaFX `PrinterJob`.
- Struk memuat nomor receipt, Order ID, tanggal, nomor antrean, cabang dan alamat, pelanggan/member, rincian minuman dan customisasi, subtotal, diskon/reward, total, pembayaran, serta kembalian.


## Pembaruan tampilan (November 2026)
Tampilan GUI didesain ulang (tema hijau-krem, ikon gambar, ilustrasi, tata letak responsif) tanpa mengubah fitur, database, maupun logika program. Lihat:
- `docs/RINGKASAN_PERUBAHAN_TAMPILAN.md` — daftar perubahan.
- `docs/DAFTAR_ASET_GAMBAR.md` — daftar gambar, lokasi, dan fungsinya.

Gambar berada di `src/main/resources/images/`. Jika `--module-path` di `.vscode/launch.json` belum sesuai, ubah ke lokasi JavaFX SDK di komputer Anda.


## Sistem Member Reward (Stamp Card) — revisi 21 November 2026
Reward member mengikuti stamp card ala Teazzi. Tampilan dan fitur lain tidak diubah.

Ada 4 level, **setiap level = 20 stamp**, dan hadiah didapat di stamp ke-10, ke-15, dan ke-20.

| Level | Stamp 10 | Stamp 15 | Stamp 20 |
|---|---|---|---|
| 1 Rookie | Gratis 1 topping | Gratis 1 Pure Tea (bebas size) | Gratis 1 minuman semua varian + free upsize |
| 2 Addict | Gratis 2 topping | Gratis 1 Milk Tea (bebas size) | Gratis 2 minuman semua varian + free upsize |
| 3 Fanatic | Gratis 1 mystery menu (dipilih seller) | Gratis 1 Fruit Tea (bebas size) | Gratis 3 minuman semua varian + free upsize |
| 4 Trendsetter | Gratis 1 Honey Series | Gratis 1 House Special Milk Tea (bebas size) | Gratis 4 minuman semua varian + free upsize |

Aturan:
- **Stamp**: 1 cup minuman berbayar pada transaksi member yang berhasil = 1 stamp (beli 2 cup = 2 stamp). Stamp ditambah di dalam transaksi database yang sama dengan penyimpanan order, jadi transaksi gagal/dibatalkan tidak mendapat stamp. Cup gratis hasil reward tidak menambah stamp.
- **Naik level**: stamp ke-20 menyelesaikan level, level naik, stamp mulai dari 0 (sisa stamp dari pembelian banyak cup dibawa ke level berikutnya). Setelah Level 4 selesai, level otomatis kembali ke Level 1. Riwayat reward tidak dihapus.
- **Klaim itu pilihan**: reward yang didapat berstatus TERSEDIA. Setelah transaksi, kasir ditanya *Klaim Sekarang* atau *Nanti Saja*; reward juga bisa diklaim dari halaman Reward atau dari halaman Menu & Pemesanan (saat member dicari). Satu reward hanya bisa diklaim satu kali. Status: TERSEDIA -> DIKLAIM -> DIGUNAKAN, semuanya tersimpan di riwayat reward.
- **Memakai reward** (halaman Menu & Pemesanan, cari member, tombol *Gunakan Reward*):
  - *Free topping*: pilih topping gratis, lalu pilih topping itu dipasang di minuman yang mana (misal pelanggan beli 2 minuman). Reward 2 topping boleh dipasang di minuman berbeda.
  - *Free minuman*: muncul pilihan minuman yang sesuai reward saja (reward Fruit Tea hanya menampilkan Fruit Tea, Pure Tea hanya Pure Tea, Honey Series hanya Honey Series, dst). Reward stamp ke-20 boleh memilih semua varian dan ukuran otomatis paling besar (free upsize). Reward "bebas size" boleh memilih Medium/Large. **Topping tambahan pada minuman gratis tetap dibayar.**
  - *Mystery menu*: seller yang memilih menunya.
  - Minuman gratis masuk keranjang sebagai item reward. Kuota baru benar-benar terpakai saat pesanan diselesaikan. Reward multi-minuman boleh dipakai bertahap sampai kuota habis. Item reward tidak bisa diedit (hapus lalu pakai ulang), dan kalau member diganti, reward di keranjang dibatalkan.
  - Menu kolaborasi (kata "kolaborasi"/"collab" di nama atau kategori) tidak bisa ditukar reward minuman.
- Halaman **Reward** menampilkan level, jumlah stamp, progress bar, 20 kotak stamp (kotak emas = stamp hadiah ke-10/15/20), daftar hadiah level, tombol klaim, tabel progress semua member, dan riwayat reward.
- Tabel `reward_history` dibuat/diperbarui otomatis oleh aplikasi (kolom `milestone` dan `upsize` ditambahkan kalau belum ada; lihat juga `sql/reward_schema.sql`). Kolom lama `reward10_claimed`, `reward15_claimed`, `reward20_claimed` di tabel `reward` tidak dipakai.
- Data lama: reward dari sistem sebelumnya tetap terbaca di riwayat dan masih bisa dipakai.

File utama: `model/Reward.java` (level dan stamp), `model/RewardHistory.java` (daftar hadiah dan aturan varian), `database/RewardDAO.java`, `database/OrderDAO.java` (stamp dan pemakaian reward dalam transaksi), `controller/RewardFxController.java`, `controller/OrderFxController.java`.


## Mekanisme Pembayaran (Pop Up Cash / QRIS) — revisi 21 November 2026
Saat tombol **Selesaikan Pesanan & Tampilkan Struk** ditekan, aplikasi membuka pop up sesuai metode pembayaran yang dipilih:

| Metode | Isi pop up |
|---|---|
| **QRIS** | QR code asli (bisa dipindai), total pembayaran, kode order, tombol *Pembayaran Diterima* / *Batal* |
| **Cash** | Ikon uang tunai, nominal total, kolom uang diterima, tombol pintas (Uang Pas, 50.000, 100.000), kembalian otomatis, tombol *Terima Pembayaran* / *Batal* |

Aturan:
- Pesanan baru disimpan ke database **setelah** pembayaran dikonfirmasi. Kalau pop up dibatalkan, pesanan tidak disimpan, keranjang dan reward tetap utuh, dan tidak ada stamp yang ditambahkan.
- Cash: tombol *Terima Pembayaran* baru aktif kalau uang diterima ≥ total. Input boleh memakai titik pemisah (misal `100.000`). Kolom "Uang diterima" di form bersifat opsional dan menjadi isi awal pop up.
- QRIS selalu uang pas (dibayar sebesar total, tanpa kembalian).
- Pesanan dengan total Rp 0 (tertutup reward penuh) tidak memunculkan pop up.
- Isi QR mengikuti format EMV QR Code (TLV + CRC16) dan memuat nominal serta kode order. Identitas merchant hanya simulasi untuk keperluan tugas, bukan merchant QRIS resmi.

Rancangan berorientasi objek:
- `service/Pembayaran` (abstract) — data dan aturan umum: total, kode order, `getMetode()`, `getJumlahDibayar()`, `isLunas()`, `getKembalian()`, factory `Pembayaran.buat(...)`.
- `service/PembayaranCash` dan `service/PembayaranQris` — turunan dengan aturan masing-masing (polymorphism). `PembayaranQris.buatPayload()` menyusun isi QR.
- `view/PaymentDialog` — pop up JavaFX; hanya mengurus tampilan.
- `view/QrCodeGenerator` — pembuat QR code murni Java, tanpa library tambahan.
- `controller/OrderFxController.checkout()` — hanya memanggil `Pembayaran.buat(...)` dan `PaymentDialog.tampilkan(...)`.

Aset baru: `images/illustrations/cash.png`, `illustrations/qris.png`, `icons/cash_green.png`, `icons/cash_white.png`, `icons/qris_green.png`. Gaya pop up ada di akhir `css/style.css` (kelas `payment-*` dan `qris-frame`).


## Kesesuaian dengan Class Diagram — revisi 26 November 2026
Atribut dan method seluruh kelas di `model/` disamakan dengan `Class_Diagram_Teaji.pdf`:
urutan atribut `Order` dan `OrderItem`, satu atribut per deklarasi, dan nama parameter setter (`setId(int id)`, bukan `v`).
Perilaku program tidak berubah. Rincian ada di `docs/KESESUAIAN_CLASS_DIAGRAM.md`.

Cek otomatis (cukup JDK):
```text
javac -parameters -d out src/main/java/model/*.java test/ClassDiagramCheck.java
java -cp out ClassDiagramCheck
```
