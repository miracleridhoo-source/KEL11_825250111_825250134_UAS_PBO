package main.java.controller;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import main.java.model.Order;
// Controller halaman Riwayat Transaksi (riwayat_table.fxml): nampilin daftar order dan bisa dicari berdasarkan kode order.
public class HistoryFxController {
    // Komponen yang tersambung ke file FXML: kolom pencarian, tabel riwayat, dan kolom total.
    @FXML TextField searchField;
    @FXML TableView<Order> historyTable;
    @FXML TableColumn<Order, Double> totalColumn;
    // Controller order dipakai buat ambil data riwayat dari database.
    private final OrderController service=new OrderController();
    // Otomatis jalan pas halaman dibuka.
    @FXML private void initialize(){
        // Atur tampilan kolom total: angkanya diformat jadi "Rp 25.000" (gaya Indonesia), dan sel kosong dibiarin kosong.
        totalColumn.setCellFactory(c->new TableCell<Order,Double>(){
            @Override protected void updateItem(Double v,boolean empty){
                super.updateItem(v,empty);
                setText(empty||v==null?null:"Rp "+java.text.NumberFormat.getNumberInstance(java.util.Locale.forLanguageTag("id-ID")).format(v));
            }
        });
        // Langsung tampilkan riwayat saat halaman dibuka.
        refresh();
    }
    // Handler tombol Cari: cari order berdasarkan kode order.
    @FXML private void search(){
        try{
            // Ambil teks pencarian, spasi di pinggir dibuang.
            String s=searchField.getText().trim();
            // Kalau kosong, tampilkan lagi semua riwayat.
            if(s.isBlank()){refresh();return;}
            // Cari order dengan kode tersebut (hasilnya Optional karena bisa nggak ketemu).
            var o=service.findByCode(s);
            // Kalau ketemu, tabel diisi satu order itu. Kalau nggak, tabel dikosongkan.
            historyTable.setItems(FXCollections.observableArrayList(o.map(java.util.List::of).orElseGet(java.util.List::of)));
        }catch(Exception e){error(e);}
    }
    // Handler tombol Refresh: muat ulang 100 transaksi terbaru ke tabel.
    @FXML private void refresh(){
        try{
            historyTable.setItems(FXCollections.observableArrayList(service.history(100)));
        }catch(Exception e){error(e);}
    }
    // Tampilkan dialog error.
    private void error(Exception e){new Alert(Alert.AlertType.ERROR,e.getMessage()).showAndWait();}
}
