package main.java.database;

import java.sql.SQLException;
import java.util.List;
import main.java.model.MinumanUkuran;
import main.java.model.Topping;

/** Memasukkan katalog awal Teaji sekali saja jika belum ada di database. */
// Ngisi menu dan topping awal ke database kalau belum ada, jadi aplikasi langsung punya katalog pas pertama dijalankan.
public class MenuSeeder {
    // DAO yang dipakai buat baca dan simpan data.
    private final MinumanUkuranDAO minumanDAO = new MinumanUkuranDAO();
    private final ToppingDAO toppingDAO = new ToppingDAO();

    // Method utama: daftarin semua minuman dan topping bawaan.
    public void seed() throws SQLException {
        // Ambil dulu menu yang sudah ada di database biar nggak ke-insert dua kali.
        List<MinumanUkuran> existing = minumanDAO.findAll();
        // Menu yang punya dua ukuran: nama, kategori, topping rekomendasi, harga Medium, harga Large.
        addTwoSize(existing, "House Special Milk Tea", "Signature Selection", "Soya Bean Curd", 40000, 44000);
        addTwoSize(existing, "Deep Roast Oolong Milk Tea", "Signature Selection", "Soya Bean Curd", 28000, 34000);
        addTwoSize(existing, "Jasmine Green Pure Tea", "Signature Selection", "Grass Jelly", 21000, 23000);
        addTwoSize(existing, "Four Season Oolong Pure Tea", "Signature Selection", "Tea Jelly", 25000, 28000);
        addTwoSize(existing, "Deep Roast Oolong Pure Tea", "Deep Roast Oolong Tea", "", 21000, 23000);
        addTwoSize(existing, "Deep Roast Oolong Milk Tea", "Deep Roast Oolong Tea", "", 28000, 34000);
        addTwoSize(existing, "Four Seasons Oolong Pure Tea", "Four Seasons Oolong Tea", "", 25000, 28000);
        addTwoSize(existing, "Four Seasons Oolong Milk Tea", "Four Seasons Oolong Tea", "", 33000, 40000);
        // Menu satu harga: nama, kategori, harga.
        addSingle(existing, "White Peach Four Seasons Oolong Milk Tea", "Fruit Tea Series", 44000);
        addSingle(existing, "White Peach Jasmine Green Milk Tea", "Fruit Tea Series", 44000);
        addTwoSize(existing, "Apple Green Tea", "Fruit Tea Series", "", 43000, 46000);
        addTwoSize(existing, "Passion Fruit Orange Green Tea", "Fruit Tea Series", "", 52000, 55000);
        addTwoSize(existing, "Lemon Green Tea", "Fruit Tea Series", "", 30000, 32000);
        addSingle(existing, "Deep Roast Oolong Soy Milk Tea", "Soy Milk Tea Series", 38000);
        addSingle(existing, "Jasmine Soy Green Milk Tea", "Soy Milk Tea Series", 38000);
        addSingle(existing, "Four Seasons Soy Milk Tea", "Soy Milk Tea Series", 42000);
        addTwoSize(existing, "Honey Oolong Milk Tea", "Honey Series", "", 41000, 46000);
        addTwoSize(existing, "Honey Lemonade", "Honey Series", "", 30000, 35000);
        addTwoSize(existing, "Honey Four Seasons Oolong Tea", "Honey Series", "", 30000, 35000);
        addTwoSize(existing, "Honey Jasmine Green Tea", "Honey Series", "", 27000, 32000);
        addTwoSize(existing, "Honey Deep Roast Oolong Tea", "Honey Series", "", 27000, 32000);
        addTwoSize(existing, "Honey Oolong Lemonade", "Honey Series", "", 40000, 45000);

        // Sama seperti menu, ambil topping yang sudah ada dulu.
        List<Topping> toppings = toppingDAO.findAll();
        // Topping bawaan, semuanya dihargai 8000.
        addTopping(toppings, "Tea Jelly");
        addTopping(toppings, "Soya Bean Curd");
        addTopping(toppings, "Grass Jelly");
        addTopping(toppings, "Oats");
        addTopping(toppings, "Pearl");
        addTopping(toppings, "Coconut Jelly");
        addTopping(toppings, "Konjac Jelly");
    }

    // Simpan menu dua ukuran kalau belum ada, lalu tambahkan juga ke list lokal supaya nggak dobel di proses yang sama.
    private void addTwoSize(List<MinumanUkuran> list, String name, String category, String recommendation, double medium, double large) throws SQLException {
        // Kalau sudah ada (nama dan kategori sama), langsung berhenti.
        if (exists(list, name, category)) return;
        minumanDAO.create(new MinumanUkuran(name, category, recommendation, medium, large));
        list.add(new MinumanUkuran(name, category, recommendation, medium, large));
    }
    // Sama kayak addTwoSize, tapi buat menu satu harga.
    private void addSingle(List<MinumanUkuran> list, String name, String category, double price) throws SQLException {
        if (exists(list, name, category)) return;
        minumanDAO.create(new MinumanUkuran(name, category, price));
        list.add(new MinumanUkuran(name, category, price));
    }
    // Cek apakah menu dengan nama dan kategori yang sama sudah ada (huruf besar/kecil diabaikan).
    private boolean exists(List<MinumanUkuran> list, String name, String category) {
        return list.stream().anyMatch(x -> x.getNama().equalsIgnoreCase(name) && x.getKategori().equalsIgnoreCase(category));
    }
    // Simpan topping kalau namanya belum ada (huruf besar/kecil diabaikan), harga tetap 8000.
    private void addTopping(List<Topping> list, String name) throws SQLException {
        if (list.stream().anyMatch(x -> x.getNama().equalsIgnoreCase(name))) return;
        toppingDAO.create(new Topping(name, 8000));
        list.add(new Topping(name, 8000));
    }
}
