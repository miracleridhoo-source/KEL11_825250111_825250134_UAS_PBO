package main.java.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import main.java.model.Seller;
import main.java.view.UiAssets;

// Controller jendela utama setelah login (main_window.fxml). Ngatur tab-tab halaman dan dashboard.
public class MainFxController {
    // TabPane tempat semua halaman dibuka sebagai tab.
    @FXML private TabPane mainTabPane;
    // Label yang nampilin nama kasir yang lagi login.
    @FXML private Label loggedUser;
    // Nama kasir buat sapaan di dashboard, defaultnya "Seller".
    private String sellerName = "Seller";

    // Dipanggil dari halaman login buat ngirim data kasir yang baru login.
    public void setSeller(Seller seller) {
        // Kalau datanya ada, simpan nama dan tampilkan nama serta username di label.
        if (seller != null) {
            sellerName = seller.getNama();
            if (loggedUser != null) loggedUser.setText(seller.getNama() + " (@" + seller.getUsername() + ")");
        }
        // Setelah itu langsung buka tab Dashboard.
        openDashboard();
    }

    // Handler navigasi menu. Tiap handler membuka halaman tertentu lewat show(judul tab, file FXML).
    @FXML private void showDashboard() { openDashboard(); }
    @FXML private void showSeller() { show("Data Seller", "/seller_table.fxml"); }
    @FXML private void showMember() { show("Member", "/member_table.fxml"); }
    @FXML private void showMenu() { show("Data Menu", "/minuman_table.fxml"); }
    @FXML private void showOrder() { show("Menu & Pemesanan", "/order_table.fxml"); }
    @FXML private void showReward() { show("Reward", "/reward_table.fxml"); }
    @FXML private void showHistory() { show("Riwayat Transaksi", "/riwayat_table.fxml"); }
    @FXML private void showInvoice() { show("Invoice / Struk", "/invoice_form.fxml"); }
    @FXML private void showSalesReport() { show("Laporan Penjualan", "/sales_report.fxml"); }

    // Handler tombol Logout: balik ke halaman login.
    @FXML private void logout() {
        try {
            // Muat lagi tampilan login lalu ganti isi jendela dengan itu.
            Parent root = FXMLLoader.load(getClass().getResource("/main/resources/login_form.fxml"));
            Stage stage = (Stage) mainTabPane.getScene().getWindow();
            stage.setTitle("MinumanTeaji - Login");
            stage.setScene(new javafx.scene.Scene(root, 1000, 650));
            stage.centerOnScreen();
        // Kalau gagal, tampilkan pesan error.
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Gagal kembali ke halaman login: " + e.getMessage()).showAndWait();
        }
    }

    // Buka tab Dashboard. Kalau sudah ada cukup dipilih, kalau belum dibuat dulu.
    private void openDashboard() {
        // Cari tab bernama "Dashboard" di antara tab yang terbuka.
        Tab dashboard = mainTabPane.getTabs().stream().filter(t -> "Dashboard".equals(t.getText())).findFirst().orElse(null);
        if (dashboard == null) {
            // Belum ada, jadi dibuat dari createDashboard() lalu ditaruh di posisi paling kiri dan nggak bisa ditutup.
            dashboard = new Tab("Dashboard", createDashboard());
            dashboard.setClosable(false);
            mainTabPane.getTabs().add(0, dashboard);
        }
        // Pilih tab dashboard supaya tampil.
        mainTabPane.getSelectionModel().select(dashboard);
    }

    // Bikin tampilan dashboard lewat kode (bukan FXML): banner sambutan, ringkasan, dan akses cepat.
    private Parent createDashboard() {
        // Wadah utama yang menyusun isi dashboard dari atas ke bawah.
        VBox page = new VBox(22);
        page.getStyleClass().add("dashboard-page");
        page.setPadding(new Insets(26));

        // Banner sambutan: latar gambar + gelas teh, sudut membulat mengikuti lebar jendela
        HBox banner = new HBox(20);
        banner.getStyleClass().add("dashboard-banner");
        banner.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        // Pemotong biar sudut banner membulat, ukurannya ngikutin ukuran banner.
        Rectangle bannerClip = new Rectangle();
        bannerClip.setArcWidth(36); bannerClip.setArcHeight(36);
        bannerClip.widthProperty().bind(banner.widthProperty());
        bannerClip.heightProperty().bind(banner.heightProperty());
        banner.setClip(bannerClip);
        VBox welcome = new VBox(8);
        welcome.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        // Judul sapaan memakai nama kasir.
        Label title = new Label("Selamat datang, " + sellerName + "!"); title.getStyleClass().add("dashboard-banner-title"); title.setWrapText(true);
        Label desc = new Label("Kelola pesanan, pelanggan, dan pengalaman minum teh dalam satu tempat."); desc.getStyleClass().add("dashboard-banner-text"); desc.setWrapText(true);
        // Tombol "Buat Pesanan", kalau diklik langsung membuka halaman pemesanan.
        Button orderButton = new Button("Buat Pesanan", UiAssets.icon("plus", "white", 16));
        orderButton.getStyleClass().add("button-checkout"); orderButton.setOnAction(e -> showOrder());
        VBox.setMargin(orderButton, new Insets(8, 0, 0, 0));
        welcome.getChildren().addAll(title, desc, orderButton);
        HBox.setHgrow(welcome, Priority.ALWAYS);
        // Gambar gelas di sisi kanan banner.
        ImageView cup = new ImageView(UiAssets.image("banner_cup.png"));
        cup.setFitHeight(170); cup.setPreserveRatio(true);
        banner.getChildren().addAll(welcome, cup);

        // Bagian "Ringkasan Sistem": tiga kartu info disusun dalam grid.
        Label statHeading = new Label("Ringkasan Sistem"); statHeading.getStyleClass().add("section-title");
        GridPane stats = new GridPane(); stats.setHgap(14); stats.setVgap(14);
        stats.add(statCard("order", "Pemesanan", "Kelola transaksi pelanggan"), 0, 0);
        stats.add(statCard("member", "Member", "Pantau pelanggan terdaftar"), 1, 0);
        stats.add(statCard("reward", "Reward", "Stamp dan penukaran hadiah"), 2, 0);
        // Perulangan: atur tiga kolom grid supaya lebarnya sama rata.
        for (int i = 0; i < 3; i++) { ColumnConstraints cc = new ColumnConstraints(); cc.setPercentWidth(33.333); cc.setHgrow(Priority.ALWAYS); stats.getColumnConstraints().add(cc); }

        // Bagian "Akses Cepat": kartu-kartu yang membuka halaman lain. Parameter terakhir (this::showOrder dst.) adalah aksi yang dijalankan saat diklik.
        Label quickHeading = new Label("Akses Cepat"); quickHeading.getStyleClass().add("section-title");
        GridPane quick = new GridPane(); quick.setHgap(14); quick.setVgap(14);
        quick.add(quickCard("Menu & Pemesanan", "Pilih minuman dan buat transaksi", "order", this::showOrder), 0, 0);
        quick.add(quickCard("Data Menu", "Kelola daftar minuman", "menu", this::showMenu), 1, 0);
        quick.add(quickCard("Member", "Cari dan kelola pelanggan", "member", this::showMember), 2, 0);
        quick.add(quickCard("Reward", "Kelola stamp dan reward", "reward", this::showReward), 0, 1);
        quick.add(quickCard("Riwayat Transaksi", "Lihat transaksi yang tersimpan", "history", this::showHistory), 1, 1);
        quick.add(quickCard("Invoice / Struk", "Lihat dan cetak struk transaksi", "invoice", this::showInvoice), 2, 1);
        quick.add(quickCard("Laporan Penjualan", "Rekap dan cetak penjualan harian", "report", this::showSalesReport), 0, 2);
        // Sama, tiga kolom sama rata.
        for (int i = 0; i < 3; i++) { ColumnConstraints cc = new ColumnConstraints(); cc.setPercentWidth(33.333); cc.setHgrow(Priority.ALWAYS); quick.getColumnConstraints().add(cc); }

        // Teks footer.
        Label footer = new Label("MinumanTeaji • Tea Ordering & Management System"); footer.getStyleClass().add("page-subtitle");
        page.getChildren().addAll(banner, statHeading, stats, quickHeading, quick, footer);
        // Dashboard dibungkus ScrollPane biar bisa discroll kalau layarnya kecil.
        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("dashboard-scroll");
        return scroll;
    }

    // Bikin satu kartu ringkasan: ikon, judul, dan deskripsi.
    private HBox statCard(String icon, String title, String description) {
        StackPane badge = new StackPane(UiAssets.icon(icon, "gold", 26));
        badge.getStyleClass().add("icon-badge-gold");
        VBox text = new VBox(3);
        Label t = new Label(title); t.getStyleClass().add("stat-value");
        Label d = new Label(description); d.getStyleClass().add("stat-label"); d.setWrapText(true);
        text.getChildren().addAll(t, d);
        HBox.setHgrow(text, Priority.ALWAYS);
        HBox card = new HBox(14, badge, text);
        card.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        card.getStyleClass().add("stat-card");
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }

    // Bikin satu tombol kartu akses cepat. Parameter action (Runnable) berisi aksi yang dijalankan saat diklik.
    private Button quickCard(String title, String description, String icon, Runnable action) {
        Button button = new Button(); button.setMaxWidth(Double.MAX_VALUE); button.setMinHeight(84);
        button.getStyleClass().add("quick-card");
        VBox text = new VBox(4);
        Label t = new Label(title); t.getStyleClass().add("quick-title");
        Label d = new Label(description); d.getStyleClass().add("quick-desc"); d.setWrapText(true);
        text.getChildren().addAll(t, d);
        StackPane badge = new StackPane(UiAssets.icon(icon, "green", 24));
        badge.getStyleClass().add("icon-badge");
        HBox content = new HBox(14, badge, text); content.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        // Isi kartu dipasang jadi tampilan tombol, lalu klik tombol menjalankan action.
        button.setGraphic(content); button.setOnAction(e -> action.run()); return button;
    }

    // Method umum buat buka halaman sebagai tab baru: muat file FXML dari folder resources.
    private void show(String title, String resource) {
        try {
            Parent content = FXMLLoader.load(getClass().getResource("/main/resources" + resource));
            // Bikin tab dengan judul yang diberikan, bisa ditutup.
            Tab tab = new Tab(title, content); tab.setClosable(true);
            // Kalau tab dengan judul yang sama sudah ada, dihapus dulu supaya nggak dobel dan datanya segar.
            mainTabPane.getTabs().removeIf(t -> t.getText().equals(title));
            mainTabPane.getTabs().add(tab); mainTabPane.getSelectionModel().select(tab);
        // Kalau halaman gagal dimuat, tampilkan pesan error.
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Gagal membuka halaman: " + e.getMessage()).showAndWait();
        }
    }
}
