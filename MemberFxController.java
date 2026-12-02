package main.java.controller;
import main.java.database.MemberDAO;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import main.java.model.Member;
// Controller halaman Member (member_table.fxml): CRUD member (tambah, lihat, ubah, hapus) lewat tabel dan form.
public class MemberFxController {
    // Komponen form (id, nama, telepon) dan tabel member yang tersambung ke FXML.
    @FXML TextField idField,nameField,phoneField;
    @FXML TableView<Member> memberTable;
    // service dipakai buat tambah, ubah, hapus. dao dipakai buat ambil data langsung.
    private final MemberController service=new MemberController();
    private final MemberDAO dao=new MemberDAO();
    // Otomatis jalan pas halaman dibuka.
    @FXML private void initialize(){
        // Tampilkan semua member di tabel.
        refresh();
        // Listener: kalau baris tabel diklik, datanya otomatis muncul di form buat diedit.
        memberTable.getSelectionModel().selectedItemProperty().addListener((o,a,b)->{
            if(b!=null){
                idField.setText(""+b.getId());
                nameField.setText(b.getNama());
                phoneField.setText(b.getNomorTelepon());
            }
        });
    }
    // Handler tombol Simpan: tambah member baru dari isi form, lalu tabel dimuat ulang dan form dikosongkan.
    @FXML private void submit(){
        try{
            service.create(nameField.getText(),phoneField.getText());
            refresh();
            clear();
        }catch(Exception e){error(e);}
    }
    // Handler tombol Ubah: ambil member berdasarkan id di form, ganti nama dan nomor teleponnya, lalu simpan.
    @FXML private void update(){
        try{
            Member m=dao.findById(Integer.parseInt(idField.getText())).orElseThrow();
            m.setNama(nameField.getText());
            m.setNomorTelepon(phoneField.getText());
            service.update(m);
            refresh();
        }catch(Exception e){error(e);}
    }
    // Handler tombol Hapus: hapus member berdasarkan id di form.
    @FXML private void delete(){
        try{
            service.delete(Integer.parseInt(idField.getText()));
            refresh();
            clear();
        }catch(Exception e){error(e);}
    }
    // Muat ulang semua member dari database ke tabel.
    private void refresh(){
        try{
            memberTable.setItems(FXCollections.observableArrayList(dao.findAll()));
        }catch(Exception e){error(e);}
    }
    // Kosongkan semua kolom form.
    private void clear(){idField.clear();nameField.clear();phoneField.clear();}
    // Tampilkan dialog error.
    private void error(Exception e){new Alert(Alert.AlertType.ERROR,e.getMessage()).showAndWait();}
}
