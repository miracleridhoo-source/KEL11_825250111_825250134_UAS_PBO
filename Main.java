package main.java.view;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

// Class utama JavaFX. Turunan Application, jadi punya siklus hidup start().
public class Main extends Application {
    // Dipanggil otomatis JavaFX setelah aplikasi diluncurkan. Di sini jendela pertama (login) dibuat.
    @Override public void start(Stage stage) throws Exception {
        // Muat tampilan login dari file FXML.
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/main/resources/login_form.fxml"));
        // Scene (isi jendela) dibuat dari tampilan tadi, ukuran 1000x650.
        Scene scene = new Scene(loader.load(), 1000, 650);
        stage.setTitle("MinumanTeaji - Login");
        // Pasang ikon aplikasi kalau gambarnya ada.
        if (UiAssets.image("app_icon.png") != null) stage.getIcons().add(UiAssets.image("app_icon.png"));
        stage.setScene(scene);
        // Batas ukuran minimal jendela biar tampilan nggak berantakan.
        stage.setMinWidth(900); stage.setMinHeight(600);
        // Tampilkan jendela.
        stage.show();
    }
    // launch() menjalankan aplikasi JavaFX, yang lalu memanggil start().
    public static void main(String[] args) { launch(args); }
}
