package main.java.controller;

import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import main.java.model.Seller;

// Controller halaman login (login_form.fxml). Ngurus proses masuk kasir dan sedikit tampilan.
public class LoginFxController {
    // Komponen di halaman login yang tersambung ke FXML lewat @FXML.
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Label errorLabel;
    @FXML private HBox loginContainer;
    // Controller seller dipakai buat proses cek login.
    private final SellerController service = new SellerController();

    // Otomatis jalan sekali pas halaman login selesai dimuat.
    @FXML private void initialize() {
        // Tombol login jadi tombol default, jadi tinggal tekan Enter buat login.
        loginButton.setDefaultButton(true);
        // Tampilan: sudut kartu login membulat dan field mendapat highlight saat fokus.
        // Persegi pemotong biar sudut kartu login membulat. Ukurannya di-bind biar selalu ngikutin ukuran kartu.
        Rectangle clip = new Rectangle();
        clip.setArcWidth(44); clip.setArcHeight(44);
        clip.widthProperty().bind(loginContainer.widthProperty());
        clip.heightProperty().bind(loginContainer.heightProperty());
        loginContainer.setClip(clip);
        // Pasang efek highlight ke kolom username dan password.
        highlightOnFocus(usernameField);
        highlightOnFocus(passwordField);
    }

    // Nambahin efek highlight di kolom input waktu lagi difokuskan (diklik).
    private void highlightOnFocus(TextField field) {
        // Pseudo-class "field-focus" ini nanti dipakai CSS buat ngatur tampilannya.
        PseudoClass fieldFocus = PseudoClass.getPseudoClass("field-focus");
        // Listener: tiap fokus berubah, pseudo-class di parent kolom dinyalakan atau dimatikan.
        field.focusedProperty().addListener((obs, was, now) -> field.getParent().pseudoClassStateChanged(fieldFocus, now));
    }

    // Handler tombol Login.
    @FXML private void handleLogin() {
        try {
            // Cek username dan password lewat SellerController. Kalau salah, dia lempar error.
            Seller seller = service.login(usernameField.getText().trim(), passwordField.getText());
            // Simpan seller yang login di Session biar bisa dipakai di halaman lain (misal buat tahu siapa kasirnya).
            Session.seller = seller;
            // Muat tampilan dashboard utama dari file FXML.
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main/resources/main_window.fxml"));
            Parent root = loader.load();
            // Ambil controller dashboard lalu kirim data seller ke situ.
            MainFxController c = loader.getController(); c.setSeller(seller);
            // Ambil jendela yang lagi dipakai, lalu ganti isinya jadi dashboard.
            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setTitle("MinumanTeaji - Dashboard"); stage.setScene(new Scene(root, 1200, 760)); stage.show();
        // Kalau login gagal, pesan errornya ditampilkan di label merah di halaman login.
        } catch (Exception e) { errorLabel.setText(e.getMessage()==null?"Login gagal.":e.getMessage()); }
    }
}
