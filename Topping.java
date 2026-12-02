package main.java.model;

// Topping turunan MinumanTeaji, jadi punya nama, id, dan seterusnya dari parent, ditambah harga topping sendiri.
public class Topping extends MinumanTeaji {
    // Harga topping.
    private double harga;
    // Constructor kosong, harga 0.
    public Topping(){super();harga=0;}
    // Constructor tanpa id, kategori otomatis diisi "Topping".
    public Topping(String nama,double harga){super(nama,"Topping","",0,0);this.harga=harga;}
    // Constructor dengan id, dipakai pas data dibaca dari database.
    public Topping(int id,String nama,double harga){super(id,nama,"Topping","",0,0);this.harga=harga;}
    // Getter-setter harga topping.
    public void setHarga(double harga){this.harga=harga;} public double getHarga(){return harga;}
}
