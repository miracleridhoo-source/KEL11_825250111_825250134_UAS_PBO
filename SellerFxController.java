package main.java.controller;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import main.java.model.Seller;
import main.java.database.SellerDAO;
// Controller halaman Data Seller (seller_table.fxml): CRUD kasir lewat tabel dan form.
public class SellerFxController {
    // Komponen form (id, nama, username, password) dan tabel seller yang tersambung ke FXML.
    @FXML TextField idField,nameField,usernameField;
    @FXML PasswordField passwordField;
    @FXML TableView<Seller> sellerTable;
    // service buat daftar, ubah, hapus. dao buat ambil data langsung.
    private final SellerController service=new SellerController();
    private final SellerDAO dao=new SellerDAO();
    // Otomatis jalan pas halaman dibuka.
    @FXML private void initialize(){
        // Tampilkan semua seller di tabel.
        refresh();
        // Listener: kalau baris diklik, datanya masuk ke form. Kolom password dikosongkan karena password nggak pernah ditampilkan.
        sellerTable.getSelectionModel().selectedItemProperty().addListener((o,a,b)->{
            if(b!=null){
                idField.setText(""+b.getId());
                nameField.setText(b.getNama());
                usernameField.setText(b.getUsername());
                passwordField.clear();
            }
        });
    }
    // Handler tombol Simpan: daftarin seller baru dari isi form (ada validasi di SellerController), lalu tabel dimuat ulang dan form dikosongkan.
    @FXML private void submit(){
        try{
            service.register(nameField.getText(),usernameField.getText(),passwordField.getText());
            refresh();
            clear();
        }catch(Exception e){error(e);}
    }
    // Handler tombol Ubah: ambil seller berdasarkan id, ganti nama dan username, dan password cuma diganti kalau kolomnya diisi.
    // Catatan: di SellerDAO.update yang disimpan ke database cuma nama.
    @FXML private void update(){
        try{
            int id=Integer.parseInt(idField.getText());
            Seller s=dao.findById(id).orElseThrow();
            s.setNama(nameField.getText());
            s.setUsername(usernameField.getText());
            if(!passwordField.getText().isBlank())s.setPassword(passwordField.getText());
            service.update(s);
            refresh();
        }catch(Exception e){error(e);}
    }
    // Handler tombol Hapus: hapus seller berdasarkan id di form.
    @FXML private void delete(){
        try{
            service.delete(Integer.parseInt(idField.getText()));
            refresh();
            clear();
        }catch(Exception e){error(e);}
    }
    // Muat ulang semua seller dari database ke tabel.
    private void refresh(){
        try{
            sellerTable.setItems(FXCollections.observableArrayList(dao.findAll()));
        }catch(Exception e){error(e);}
    }
    // Kosongkan semua kolom form.
    private void clear(){idField.clear();nameField.clear();usernameField.clear();passwordField.clear();}
    // Tampilkan dialog error.
    private void error(Exception e){
        String pesan=e.getMessage();
        // 23503 = kode PostgreSQL untuk pelanggaran foreign key (seller masih dipakai di tabel orders).
        if(e instanceof java.sql.SQLException se&&"23503".equals(se.getSQLState()))
            pesan="Seller ini tidak bisa dihapus karena sudah memiliki riwayat transaksi.";
        new Alert(Alert.AlertType.ERROR,pesan).showAndWait();
    }
}
