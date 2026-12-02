package main.java.controller;
import main.java.database.MinumanUkuranDAO;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import main.java.model.MinumanUkuran;
// Controller halaman Data Menu (minuman_table.fxml): CRUD minuman lewat tabel dan form.
public class MenuFxController {
    // Komponen form (id, nama, ukuran, harga), kolom harga, dan tabel minuman yang tersambung ke FXML.
    @FXML TextField idField,minumanField,ukuranField,hargaField;
    @FXML TableColumn<MinumanUkuran, Double> hargaColumn;
    @FXML TableView<MinumanUkuran> minumanTable;
    // DAO buat akses data minuman.
    private final MinumanUkuranDAO dao=new MinumanUkuranDAO();
    // Otomatis jalan pas halaman dibuka.
    @FXML private void initialize(){
        // Atur tampilan kolom harga: diformat jadi "Rp 25.000" (gaya Indonesia), sel kosong dibiarin kosong.
        hargaColumn.setCellFactory(c->new TableCell<MinumanUkuran,Double>(){
            @Override protected void updateItem(Double v,boolean empty){
                super.updateItem(v,empty);
                setText(empty||v==null?null:"Rp "+java.text.NumberFormat.getNumberInstance(java.util.Locale.forLanguageTag("id-ID")).format(v));
            }
        });
        // Tampilkan semua minuman di tabel.
        refresh();
        // Listener: kalau baris diklik, datanya masuk ke form. Ukuran ditulis "Satuan" dan harga diambil dari harga satuan.
        minumanTable.getSelectionModel().selectedItemProperty().addListener((o,a,b)->{
            if(b!=null){
                idField.setText(""+b.getId());
                minumanField.setText(b.getNama());
                ukuranField.setText("Satuan");
                hargaField.setText(""+b.getHargaSatuan());
            }
        });
    }
    // Handler tombol Simpan: bikin minuman baru dengan kategori "Tea" dan satu harga (harga satuan) dari isi form.
    @FXML private void submit(){
        try{
            MinumanUkuran m=new MinumanUkuran(minumanField.getText(),"Tea",Double.parseDouble(hargaField.getText()));
            dao.create(m);
            refresh();
            clear();
        }catch(Exception e){error(e);}
    }
    // Handler tombol Ubah: ambil minuman berdasarkan id, ganti nama dan harga satuannya, lalu simpan.
    @FXML private void update(){
        try{
            MinumanUkuran m=dao.findById(Integer.parseInt(idField.getText())).orElseThrow();
            m.setNama(minumanField.getText());
            m.setHargaSatuan(Double.parseDouble(hargaField.getText()));
            dao.update(m);
            refresh();
        }catch(Exception e){error(e);}
    }
    // Handler tombol Hapus: hapus minuman berdasarkan id di form.
    @FXML private void delete(){
        try{
            dao.delete(Integer.parseInt(idField.getText()));
            refresh();
            clear();
        }catch(Exception e){error(e);}
    }
    // Muat ulang semua minuman dari database ke tabel.
    private void refresh(){
        try{
            minumanTable.setItems(FXCollections.observableArrayList(dao.findAll()));
        }catch(Exception e){error(e);}
    }
    // Kosongkan semua kolom form.
    private void clear(){idField.clear();minumanField.clear();ukuranField.clear();hargaField.clear();}
    // Tampilkan dialog error.
    private void error(Exception e){new Alert(Alert.AlertType.ERROR,e.getMessage()).showAndWait();}
}
