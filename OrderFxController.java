package main.java.controller;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.geometry.Insets;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.control.ListCell;
import javafx.util.StringConverter;
import main.java.view.PaymentDialog;
import main.java.view.UiAssets;
import main.java.database.*;
import main.java.model.*;
import main.java.service.*;

// Controller halaman Menu & Pemesanan (order_table.fxml). Isinya katalog menu, form custom minuman, keranjang, dan checkout.
public class OrderFxController {
    // Komponen-komponen yang tersambung ke file FXML lewat @FXML (wadah kartu menu, gambar, pilihan cabang, dan lainnya).
    @FXML private VBox menuCards;
    @FXML private ImageView selectedDrinkImage;
    @FXML private ComboBox<Cabang> branchComboBox;
    @FXML private Label branchInfoLabel;
    @FXML private SplitPane orderContent;
    // DAO cabang, dan cabang yang sedang dipilih.
    private final CabangDAO cabangDAO = new CabangDAO();
    private Cabang selectedBranch;
    // Pilihan-pilihan kustomisasi dan pembayaran (kategori, ukuran, gula, madu, es, cara bayar).
    @FXML private ComboBox<String> categoryComboBox, sizeComboBox, sugarComboBox, honeyComboBox, iceComboBox, paymentComboBox;
    @FXML private VBox toppingBox;
    @FXML private Label selectedDrinkLabel, selectedPriceLabel, recommendationLabel, cartTotalLabel, memberInfoLabel;
    // Input nomor telepon, nama pelanggan, dan uang tunai.
    @FXML private TextField phoneField, customerNameField, cashField;
    // Centang kalau pelanggan adalah member.
    @FXML private CheckBox memberCheckBox;
    // Pemilih jumlah cup.
    @FXML private Spinner<Integer> quantitySpinner;
    // Daftar isi keranjang.
    @FXML private ListView<OrderItem> cartListView;
    // Bagian reward member: info progress, klaim reward yang siap, dan pilihan reward yang mau dipakai di pesanan ini.
    @FXML private VBox rewardBox;
    @FXML private HBox claimRewardBox;
    @FXML private Label rewardInfoLabel, useRewardLabel;
    @FXML private ComboBox<RewardHistory> claimRewardComboBox, useRewardComboBox;
    @FXML private Button useRewardButton;

    // DAO untuk ambil data minuman, topping, member, dan reward, serta controller buat menyimpan order.
    private final MinumanUkuranDAO minumanDAO = new MinumanUkuranDAO();
    private final ToppingDAO toppingDAO = new ToppingDAO();
    private final MemberDAO memberDAO = new MemberDAO();
    private final RewardController rewardService = new RewardController();
    private final OrderController orderService = new OrderController();
    // Daftar menu dan topping yang sudah dimuat dari database.
    private List<MinumanUkuran> drinks = new ArrayList<>();
    private List<Topping> toppings = new ArrayList<>();
    // Isi keranjang. Tiap cup disimpan sebagai satu OrderItem.
    private final List<OrderItem> cart = new ArrayList<>();
    // Minuman yang lagi dipilih, member yang ketemu, dan item keranjang yang lagi diedit.
    private MinumanUkuran selectedDrink;
    private Member selectedMember;
    private OrderItem editingItem;
    // Format angka pakai gaya Indonesia (pemisah ribuan titik).
    private final NumberFormat rupiah = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"));

    // Otomatis jalan pas halaman dibuka: ngisi semua komponen (cabang, menu, topping, pilihan, dan listener).
    @FXML private void initialize() {
        try {
            // Gambar minuman yang dipilih dipotong dengan sudut membulat, dan awalnya pakai logo.
            Rectangle thumbClip = new Rectangle(72, 72); thumbClip.setArcWidth(18); thumbClip.setArcHeight(18);
            selectedDrinkImage.setClip(thumbClip);
            selectedDrinkImage.setImage(UiAssets.image("logo_teaji_light.png"));
            // Pastikan daftar cabang awal sudah ada di database, lalu ambil semuanya buat combo box.
            cabangDAO.seedDefaults();
            List<Cabang> branches = cabangDAO.findAll();
            branchComboBox.setItems(FXCollections.observableArrayList(branches));
            branchComboBox.setVisibleRowCount(7);
            // Atur tampilan tiap baris daftar cabang: cuma nampilin nama cabang.
            branchComboBox.setCellFactory(list -> new ListCell<>() {
                @Override protected void updateItem(Cabang item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : item.getNama());
                }
            });
            // Teks di kotak combo yang terlihat: nama cabang yang dipilih, atau petunjuk kalau belum ada yang dipilih.
            branchComboBox.setButtonCell(new ListCell<>() {
                @Override protected void updateItem(Cabang item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? "Pilih lokasi cabang Teazzi" : item.getNama());
                }
            });
            // Event handler: saat cabang dipilih, simpan cabangnya, aktifkan form pemesanan, dan tampilkan alamat. Kalau belum ada pilihan, form dikunci.
            branchComboBox.setOnAction(e -> {
                selectedBranch = branchComboBox.getValue();
                boolean ready = selectedBranch != null;
                orderContent.setDisable(!ready);
                branchInfoLabel.setText(ready ? selectedBranch.getAlamat() : "Cabang wajib dipilih sebelum memesan.");
            });
            // Isi menu dan topping awal kalau database masih kosong, lalu ambil datanya.
            new MenuSeeder().seed();
            drinks = minumanDAO.findAll();
            toppings = toppingDAO.findAll();
            // Susun daftar topping di form. Bagian pertama: topping "Handmade".
            toppingBox.getChildren().clear();
            Label handmadeTitle = new Label("Handmade Topping");
            handmadeTitle.getStyleClass().add("field-heading");
            toppingBox.getChildren().add(handmadeTitle);
            // Perulangan: bikin checkbox buat topping handmade saja (nama ada di daftar), lainnya dilewati.
            for (Topping topping : toppings) {
                boolean handmade = List.of("Tea Jelly", "Soya Bean Curd", "Grass Jelly", "Oats").contains(topping.getNama());
                if (!handmade) continue;
                // Objek topping disimpan di userData checkbox, biar nanti gampang diambil lagi saat checkbox dicentang.
                CheckBox check = new CheckBox(topping.getNama() + "  •  Rp " + money(topping.getHarga()));
                check.setUserData(topping);
                check.getStyleClass().add("topping-option");
                toppingBox.getChildren().add(check);
            }
            // Bagian kedua: topping biasa, dibuat dengan cara yang sama.
            Label regularTitle = new Label("Topping");
            regularTitle.getStyleClass().add("field-heading");
            toppingBox.getChildren().add(regularTitle);
            for (Topping topping : toppings) {
                boolean regular = List.of("Pearl", "Coconut Jelly", "Konjac Jelly").contains(topping.getNama());
                if (!regular) continue;
                CheckBox check = new CheckBox(topping.getNama() + "  •  Rp " + money(topping.getHarga()));
                check.setUserData(topping);
                check.getStyleClass().add("topping-option");
                toppingBox.getChildren().add(check);
            }
            // Isi pilihan kategori, dan kalau kategori diganti, daftar menu digambar ulang.
            categoryComboBox.setItems(FXCollections.observableArrayList("Semua Kategori", "Signature Selection", "Deep Roast Oolong Tea", "Four Seasons Oolong Tea", "Fruit Tea Series", "Soy Milk Tea Series", "Honey Series"));
            categoryComboBox.getSelectionModel().selectFirst();
            categoryComboBox.setOnAction(e -> renderMenu());
            // Isi pilihan ukuran, gula, madu, es, dan cara bayar beserta nilai awalnya.
            sizeComboBox.setItems(FXCollections.observableArrayList("Medium", "Large"));
            sugarComboBox.setItems(FXCollections.observableArrayList("0%", "30%", "50%", "70%", "100%"));
            sugarComboBox.setValue("100%");
            honeyComboBox.setItems(FXCollections.observableArrayList("30%", "50%", "70%", "100%"));
            honeyComboBox.setValue("100%");
            iceComboBox.setItems(FXCollections.observableArrayList("0%", "30%", "70%"));
            iceComboBox.setValue("0%");
            paymentComboBox.setItems(FXCollections.observableArrayList("Cash", "QRIS"));
            paymentComboBox.setValue("Cash");
            // Kalau bayar pakai QRIS, kolom uang tunai dikunci karena nggak perlu. Pop up pembayaran muncul saat tombol Selesaikan Pesanan ditekan.
            paymentComboBox.setOnAction(e -> cashField.setDisable("QRIS".equals(paymentComboBox.getValue())));
            // Jumlah cup boleh 1 sampai 20, awalnya 1.
            quantitySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 20, 1));
            // Atur tampilan tiap item di keranjang: nama minuman, detailnya, dan harga.
            cartListView.setCellFactory(v -> new ListCell<>() {
                { setPrefWidth(0); }
                @Override protected void updateItem(OrderItem item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) { setText(null); setGraphic(null); return; }
                    setText(null);
                    String drinkName = item.getMinuman() == null ? "" : item.getMinuman().getNama();
                    String detailText = item.getDetail();
                    // Nama minuman dibuang dari awal teks detail biar nggak tampil dua kali.
                    if (detailText.startsWith(drinkName)) detailText = detailText.substring(drinkName.length()).replaceFirst("^\\s*\\|\\s*", "");
                    Label name = new Label(drinkName); name.getStyleClass().add("cart-item-name"); name.setWrapText(true);
                    Label detail = new Label(detailText); detail.getStyleClass().add("cart-item-detail"); detail.setWrapText(true);
                    Label price = new Label("Rp " + money(payable(item)) + (item.isRewardItem() ? "  •  GRATIS (reward)" : "")); price.getStyleClass().add("cart-item-price");
                    VBox box = new VBox(3, name, detail, price);
                    box.setPadding(new Insets(10, 12, 10, 12));
                    box.maxWidthProperty().bind(cartListView.widthProperty().subtract(24));
                    setGraphic(box);
                }
            });
            // Listener: kalau item keranjang diklik, datanya dimuat ke form buat diedit.
            cartListView.getSelectionModel().selectedItemProperty().addListener((obs, oldItem, newItem) -> {
                if (newItem != null) loadCartItemForEdit(newItem);
            });
            // Listener: centang member mengaktifkan kolom telepon. Kalau dicentang lagi (dimatikan), data member dihapus.
            memberCheckBox.selectedProperty().addListener((o, oldV, newV) -> {
                phoneField.setDisable(!newV);
                if (!newV) { selectedMember = null; memberInfoLabel.setText("Pelanggan non-member"); batalkanRewardDiKeranjang(); showMemberReward(); }
                else memberInfoLabel.setText("Masukkan nomor telepon, lalu klik Cari Member.");
            });
            // Combo box reward menampilkan teks ringkas tiap reward. Item dengan id 0 adalah pilihan "Tidak pakai reward".
            StringConverter<RewardHistory> rewardText = new StringConverter<>() {
                @Override public String toString(RewardHistory h) { return h == null ? "" : (h.getId() == 0 ? h.getJudul() : h.toString()); }
                @Override public RewardHistory fromString(String s) { return null; }
            };
            claimRewardComboBox.setConverter(rewardText);
            useRewardComboBox.setConverter(rewardText);
            // Kondisi awal: kolom telepon terkunci, menu ditampilkan, keranjang dikosongkan, dan form pesan terkunci sampai cabang dipilih.
            phoneField.setDisable(true);
            showMemberReward();
            renderMenu();
            updateCart();
            orderContent.setDisable(true);
        // Kalau gagal memuat data, tampilkan pesan error.
        } catch (Exception e) { showError("Gagal memuat menu dari PostgreSQL. Periksa koneksi dan struktur tabel.", e); }
    }

    // Gambar ulang kartu-kartu menu sesuai kategori yang dipilih.
    private void renderMenu() {
        menuCards.getChildren().clear();
        String category = categoryComboBox.getValue();
        // Kelompokkan menu per kategori. LinkedHashMap dipakai biar urutannya tetap.
        Map<String, List<MinumanUkuran>> grouped = new LinkedHashMap<>();
        // Perulangan: masukkan menu ke kelompoknya kalau cocok dengan kategori terpilih ("Semua Kategori" berarti semua).
        for (MinumanUkuran drink : drinks) {
            if (category == null || category.equals("Semua Kategori") || category.equals(drink.getKategori()))
                grouped.computeIfAbsent(drink.getKategori(), k -> new ArrayList<>()).add(drink);
        }
        // Perulangan: tiap kategori dibuat judul dan satu baris kartu.
        for (Map.Entry<String, List<MinumanUkuran>> group : grouped.entrySet()) {
            Label heading = new Label(group.getKey()); heading.getStyleClass().add("menu-category-title");
            FlowPane flow = new FlowPane(14, 14);
            flow.getStyleClass().add("menu-card-container");
            for (MinumanUkuran drink : group.getValue()) flow.getChildren().add(createDrinkCard(drink));
            menuCards.getChildren().addAll(heading, flow);
        }
        // Kalau nggak ada menu di kategori itu, tampilkan pesan.
        if (grouped.isEmpty()) {
            Label empty = new Label("Belum ada menu pada kategori ini."); empty.getStyleClass().add("hint-text");
            menuCards.getChildren().add(empty);
        }
    }

    // Bikin satu kartu menu: foto, nama, harga, rekomendasi topping, dan tombol Pilih.
    private VBox createDrinkCard(MinumanUkuran drink) {
        VBox card = new VBox(8); card.getStyleClass().add("drink-card");
        card.setMinHeight(Region.USE_PREF_SIZE); card.setMaxHeight(Region.USE_PREF_SIZE); card.setPrefHeight(300);
        ImageView photo = new ImageView(UiAssets.image("drinks/" + drinkImageName(drink.getKategori()) + ".png"));
        photo.setFitWidth(194); photo.setFitHeight(116); photo.setPreserveRatio(true);
        Rectangle photoClip = new Rectangle(194, 116); photoClip.setArcWidth(20); photoClip.setArcHeight(20);
        photo.setClip(photoClip);
        VBox body = new VBox(5); body.getStyleClass().add("drink-card-body"); VBox.setVgrow(body, Priority.ALWAYS);
        Label name = new Label(drink.getNama()); name.getStyleClass().add("drink-name"); name.setWrapText(true);
        // Teks harga: kalau menu satu harga tampil satu angka, kalau tidak tampil harga Medium dan Large.
        String price = drink.getHargaSatuan() > 0 ? "Rp " + money(drink.getHargaSatuan()) : "M Rp " + money(drink.getHargaMedium()) + "  |  L Rp " + money(drink.getHargaLarge());
        Label prices = new Label(price); prices.getStyleClass().add("drink-price");
        body.getChildren().addAll(name, prices);
        // Rekomendasi topping cuma ditampilkan kalau ada isinya.
        if (drink.getRekomendasiTopping() != null && !drink.getRekomendasiTopping().isBlank()) {
            Label rec = new Label("Recommended topping: " + drink.getRekomendasiTopping()); rec.getStyleClass().add("drink-recommendation"); rec.setWrapText(true); body.getChildren().add(rec);
        }
        Region spacer = new Region(); VBox.setVgrow(spacer, Priority.ALWAYS); body.getChildren().add(spacer);
        // Tombol "Pilih Minuman", saat diklik memanggil selectDrink.
        Button choose = new Button("Pilih Minuman"); choose.getStyleClass().add("button-primary"); choose.setMaxWidth(Double.MAX_VALUE); choose.setOnAction(e -> selectDrink(drink));
        card.getChildren().addAll(photo, body, choose);
        return card;
    }

    // Menentukan nama file gambar sesuai kategori menu. Kalau kategori nggak dikenali dipakai gambar signature.
    private String drinkImageName(String category) {
        if (category == null) return "signature";
        return switch (category) {
            case "Deep Roast Oolong Tea" -> "deep_roast";
            case "Four Seasons Oolong Tea" -> "four_seasons";
            case "Fruit Tea Series" -> "fruit";
            case "Soy Milk Tea Series" -> "soy";
            case "Honey Series" -> "honey";
            default -> "signature";
        };
    }

    // Dipanggil saat menu dipilih: nampilin nama, gambar, dan harga di form.
    private void selectDrink(MinumanUkuran drink) {
        selectedDrink = drink;
        selectedDrinkLabel.setText(drink.getNama());
        selectedDrinkImage.setImage(UiAssets.image("drinks/" + drinkImageName(drink.getKategori()) + "_thumb.png"));
        // Menu satu harga cuma punya ukuran "Single", yang lain punya Medium dan Large.
        boolean single = drink.getHargaSatuan() > 0;
        sizeComboBox.setItems(FXCollections.observableArrayList(single ? List.of("Single") : List.of("Medium", "Large")));
        sizeComboBox.setValue(single ? "Single" : "Medium");
        selectedPriceLabel.setText("Rp " + money(single ? drink.getHargaSatuan() : drink.getHargaMedium()));
        recommendationLabel.setText(drink.getRekomendasiTopping() == null || drink.getRekomendasiTopping().isBlank() ? "Pilih customisasi minuman kamu." : "Rekomendasi topping: " + drink.getRekomendasiTopping());
        // Menu kategori Honey Series pakai level madu, sedangkan yang lain pakai level gula, jadi salah satunya dikunci.
        boolean honey = "Honey Series".equalsIgnoreCase(drink.getKategori());
        sugarComboBox.setDisable(honey); honeyComboBox.setDisable(!honey);
        // Perulangan: semua centang topping dibersihin tiap pilih menu baru.
        for (var node : toppingBox.getChildren()) {
            if (node instanceof CheckBox check) check.setSelected(false);
        }
        // Kalau ukuran diganti, harga yang tampil ikut diperbarui.
        sizeComboBox.setOnAction(e -> updateSelectedPrice());
        updateSelectedPrice();
    }

    // Hitung dan tampilkan harga sesuai ukuran yang dipilih.
    private void updateSelectedPrice() {
        if (selectedDrink == null) return;
        String size = sizeComboBox.getValue();
        double price = "Single".equals(size) ? selectedDrink.getHargaSatuan() : selectedDrink.getHarga(size);
        selectedPriceLabel.setText("Rp " + money(price));
    }

    // Handler tombol Tambah ke Keranjang.
    @FXML private void addToCart() {
        // Harus pilih minuman dulu.
        if (selectedDrink == null) { info("Pilih minuman dari katalog terlebih dahulu."); return; }
        // Perulangan: tiap cup dibuat jadi item sendiri di keranjang, sebanyak jumlah di spinner.
        for (int cup = 0; cup < quantitySpinner.getValue(); cup++) {
            cart.add(createItemFromForm());
        }
        editingItem = null;
        updateCart();
        info(quantitySpinner.getValue() + " cup berhasil ditambahkan ke keranjang.");
    }

    // Bikin OrderItem dari isi form: ukuran, gula/madu, es, dan topping yang dicentang.
    private OrderItem createItemFromForm() {
        String size = sizeComboBox.getValue();
        boolean honey = "Honey Series".equalsIgnoreCase(selectedDrink.getKategori());
        OrderItem item = new OrderItem();
        item.setMinuman(selectedDrink);
        item.setJumlah(1);
        // Isi ukuran, gula, madu, dan es. Yang nggak berlaku diisi "-".
        item.setUkuran(size);
        item.setSugar(honey ? "-" : sugarComboBox.getValue());
        item.setHoney(honey ? honeyComboBox.getValue() : "-");
        item.setIce(iceComboBox.getValue());
        // Perulangan: ambil topping yang dicentang saja, lalu ditambahkan ke item (nggak gratis).
        for (var node : toppingBox.getChildren()) {
            if (node instanceof CheckBox check && check.isSelected()) {
                item.addTopping((Topping) check.getUserData(), false);
            }
        }
        return item;
    }

    // Muat item keranjang ke form supaya bisa diedit.
    private void loadCartItemForEdit(OrderItem item) {
        editingItem = item;
        // Cari data menu aslinya di daftar menu berdasarkan id.
        MinumanUkuran menuItem = drinks.stream()
                .filter(d -> d.getId() == item.getMinuman().getId())
                .findFirst().orElse(item.getMinuman());
        selectDrink(menuItem);
        // Isi form pakai pilihan item tadi. Gula dan madu diisi cuma kalau nggak "-".
        sizeComboBox.setValue(item.getUkuran());
        if (!"-".equals(item.getSugar())) sugarComboBox.setValue(item.getSugar());
        if (!"-".equals(item.getHoney())) honeyComboBox.setValue(item.getHoney());
        iceComboBox.setValue(item.getIce());
        // Perulangan: centang lagi topping yang ada di item.
        for (var node : toppingBox.getChildren()) {
            if (node instanceof CheckBox check) {
                Topping topping = (Topping) check.getUserData();
                boolean selected = item.getListTopping().stream().anyMatch(t -> t.getTopping().getId() == topping.getId());
                check.setSelected(selected);
            }
        }
        quantitySpinner.getValueFactory().setValue(1);
        updateSelectedPrice();
    }

    // Handler tombol Ubah: ganti item di keranjang dengan isi form yang baru.
    @FXML private void updateCartItem() {
        OrderItem selected = cartListView.getSelectionModel().getSelectedItem();
        // Harus ada item terpilih yang lagi diedit.
        if (selected == null || editingItem == null) {
            info("Pilih item di keranjang yang ingin diubah terlebih dahulu.");
            return;
        }
        // Item hasil reward (minuman gratis atau yang punya topping gratis) tidak diubah lewat form supaya reward tidak hilang/tertukar.
        if (selected.isLockedByReward()) {
            info("Item ini memakai reward, jadi tidak bisa diubah.\nHapus item lalu pakai reward lagi kalau ingin mengganti pilihan.");
            return;
        }
        // Cari posisi item lama di keranjang, lalu diganti item baru di posisi yang sama.
        int index = cart.indexOf(editingItem);
        if (index < 0) { info("Item yang akan diubah tidak ditemukan di keranjang."); return; }
        OrderItem updated = createItemFromForm();
        cart.set(index, updated);
        editingItem = null;
        updateCart();
        cartListView.getSelectionModel().clearSelection();
        info("Perubahan minuman berhasil diperbarui.");
    }

    // Handler tombol Hapus: buang item yang dipilih dari keranjang.
    @FXML private void removeFromCart() {
        OrderItem selected = cartListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            cart.remove(selected);
            editingItem = null;
            updateCart();
        } else {
            info("Pilih item yang ingin dihapus dari keranjang.");
        }
    }

    // Handler tombol Cari Member berdasarkan nomor telepon.
    @FXML private void findMember() {
        String phone = phoneField.getText().trim();
        // Validasi: nomor harus berupa angka 9 sampai 15 digit.
        if (!phone.matches("[0-9]{9,15}")) { info("Masukkan nomor telepon 9–15 digit."); return; }
        try {
            // Cari member. Kalau nggak ketemu hasilnya null. Reward yang sudah dipasang di keranjang milik member sebelumnya dibatalkan.
            Member sebelumnya = selectedMember;
            selectedMember = memberDAO.findByPhone(phone).orElse(null);
            if (sebelumnya != null && (selectedMember == null || selectedMember.getId() != sebelumnya.getId())) batalkanRewardDiKeranjang();
            // Nomor belum terdaftar: tanya kasir mau didaftarkan jadi member baru atau nggak.
            if (selectedMember == null) {
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Nomor belum terdaftar. Daftarkan sebagai member baru?", ButtonType.YES, ButtonType.NO);
                confirm.setHeaderText("Registrasi Member");
                if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
                    // Kalau setuju, member baru dibuat dengan nama "Member" dan nomor tersebut.
                    selectedMember = memberDAO.create(new Member("Member", phone));
                } else memberInfoLabel.setText("Nomor belum terdaftar.");
            }
            // Kalau member ketemu/terdaftar, tampilkan level, stamp, progress, dan reward-nya.
            showMemberReward();
        } catch (Exception e) { showError("Gagal mencari/menyimpan member.", e); }
    }

    // Daftar pilihan level gula, madu, dan es untuk minuman reward (sama dengan form custom minuman).
    private static final List<String> SUGAR_LEVELS = List.of("0%", "30%", "50%", "70%", "100%");
    private static final List<String> HONEY_LEVELS = List.of("30%", "50%", "70%", "100%");
    private static final List<String> ICE_LEVELS = List.of("0%", "30%", "70%");

    // Tampilkan level, stamp, progress, dan reward member yang dipilih. Tombol klaim muncul kalau ada reward yang siap diklaim,
    // dan pilihan "Gunakan reward" muncul kalau ada reward yang sudah diklaim dan masih bisa dipakai.
    private void showMemberReward() {
        boolean adaMember = selectedMember != null && selectedMember.getId() > 0;
        rewardBox.setVisible(adaMember); rewardBox.setManaged(adaMember);
        if (!adaMember) return;
        try {
            Reward r = selectedMember.getReward();
            memberInfoLabel.setText(selectedMember.getNama() + " • " + r.getLevelText() + " • Stamp " + r.getProgressText() + " • Total " + r.getTotalStamp() + "/" + Reward.totalSiklus());
            rewardInfoLabel.setText("Hadiah " + r.getLevelText() + ":\n" + r.getDaftarHadiah() + "\n" + r.getRewardBerikutnya());
            // Reward yang siap diklaim (klaim bersifat pilihan: tidak diklaim sekarang pun reward tetap tersimpan).
            List<RewardHistory> claimable = rewardService.getClaimable(selectedMember.getId());
            claimRewardComboBox.setItems(FXCollections.observableArrayList(claimable));
            claimRewardComboBox.getSelectionModel().selectFirst();
            claimRewardBox.setVisible(!claimable.isEmpty()); claimRewardBox.setManaged(!claimable.isEmpty());
            // Reward yang sudah diklaim dan bisa dipakai di pesanan ini.
            List<RewardHistory> usable = rewardService.getUsable(selectedMember.getId());
            useRewardComboBox.setItems(FXCollections.observableArrayList(usable));
            useRewardComboBox.getSelectionModel().selectFirst();
            boolean adaUsable = !usable.isEmpty();
            useRewardLabel.setVisible(adaUsable); useRewardLabel.setManaged(adaUsable);
            useRewardComboBox.setVisible(adaUsable); useRewardComboBox.setManaged(adaUsable);
            useRewardButton.setVisible(adaUsable); useRewardButton.setManaged(adaUsable);
        } catch (Exception e) { showError("Gagal memuat reward member.", e); }
    }

    // Handler tombol Klaim di bagian reward member: klaim reward yang dipilih (satu reward cuma bisa diklaim sekali).
    @FXML private void claimMemberReward() {
        if (selectedMember == null) { info("Cari member terlebih dahulu."); return; }
        RewardHistory target = claimRewardComboBox.getValue();
        if (target == null) { info("Belum ada reward yang siap diklaim."); return; }
        try {
            rewardService.claim(target.getId(), selectedMember.getId());
            showMemberReward();
            // Reward yang baru diklaim langsung dipilih supaya bisa dipakai di pesanan ini.
            for (RewardHistory h : useRewardComboBox.getItems()) if (h.getId() == target.getId()) useRewardComboBox.getSelectionModel().select(h);
            info("Reward berhasil diklaim: " + target.getJudul() + "\nTekan tombol \"Gunakan Reward\" untuk memilih " + (target.isTopping() ? "topping dan minuman tujuannya." : "minuman gratisnya."));
        } catch (Exception e) { showError("Gagal mengklaim reward.", e); }
    }

    // Handler tombol Gunakan Reward: buka pilihan sesuai jenis reward (topping gratis, atau pilih minuman gratis).
    @FXML private void useMemberReward() {
        if (selectedMember == null) { info("Cari member terlebih dahulu."); return; }
        RewardHistory pilihan = useRewardComboBox.getValue();
        if (pilihan == null) { info("Pilih reward yang ingin dipakai."); return; }
        try {
            // Ambil data reward terbaru dari database, supaya tidak memakai reward yang sudah habis atau belum diklaim.
            RewardHistory reward = null;
            for (RewardHistory h : rewardService.getUsable(selectedMember.getId())) if (h.getId() == pilihan.getId()) reward = h;
            if (reward == null) { info("Reward ini sudah tidak bisa digunakan (belum diklaim atau kuotanya sudah habis)."); showMemberReward(); return; }
            int sisa = reward.getSisaKuota() - jumlahRewardDiKeranjang(reward.getId());
            if (sisa <= 0) { info("Seluruh kuota reward ini sudah dipasang di keranjang.\nHapus item reward dari keranjang kalau ingin mengubah pilihan."); return; }
            if (reward.isTopping()) pakaiRewardTopping(reward, sisa); else pakaiRewardMinuman(reward, sisa);
        } catch (Exception e) { showError("Gagal memakai reward.", e); }
    }

    // Berapa kuota satu reward yang sudah dipasang di keranjang (minuman gratis + topping gratis).
    private int jumlahRewardDiKeranjang(int rewardId) {
        int n = 0;
        for (OrderItem it : cart) {
            if (it.isRewardItem() && it.getRewardId() == rewardId) n += it.getJumlah();
            for (OrderItemTopping t : it.getListTopping()) if (t.getRewardId() == rewardId) n++;
        }
        return n;
    }

    // Apakah di keranjang ada item/topping hasil reward.
    private boolean adaRewardDiKeranjang() {
        for (OrderItem it : cart) if (it.isLockedByReward()) return true;
        return false;
    }

    // Batalkan semua reward yang sudah dipasang di keranjang (minuman reward dibuang, topping gratis dikembalikan jadi berbayar atau dibuang).
    // Dipanggil kalau member diganti atau dilepas, karena reward itu milik member sebelumnya.
    private void batalkanRewardDiKeranjang() {
        if (!adaRewardDiKeranjang()) return;
        cart.removeIf(OrderItem::isRewardItem);
        for (OrderItem it : cart) {
            it.getListTopping().removeIf(t -> t.getRewardId() > 0 && t.isTambahanReward());
            for (OrderItemTopping t : it.getListTopping()) if (t.getRewardId() > 0) { t.setGratis(false); t.setRewardId(0); }
        }
        editingItem = null;
        updateCart();
        info("Member berubah, jadi reward yang sudah dipasang di keranjang dibatalkan.");
    }

    // Dialog dasar: isi dibungkus ScrollPane supaya aman di layar kecil, dengan tombol "Pakai Reward" dan Batal.
    // Tombol Pakai Reward hanya menutup dialog kalau validasi (lambda) mengembalikan null; kalau ada masalah pesannya tampil di label merah.
    private boolean tampilkanDialogReward(String judul, String header, VBox isi, java.util.function.Supplier<String> validasi) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        Label error = new Label();
        error.setWrapText(true);
        error.setStyle("-fx-text-fill: #B3261E; -fx-font-weight: bold;");
        isi.getChildren().add(error);
        ScrollPane scroll = new ScrollPane(isi);
        scroll.setFitToWidth(true);
        scroll.setPrefViewportWidth(470);
        scroll.setPrefViewportHeight(Math.min(430, 120 + isi.getChildren().size() * 70));
        dialog.getDialogPane().setContent(scroll);
        ButtonType pakai = new ButtonType("Pakai Reward", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(pakai, ButtonType.CANCEL);
        Button tombolPakai = (Button) dialog.getDialogPane().lookupButton(pakai);
        tombolPakai.addEventFilter(ActionEvent.ACTION, ev -> {
            String masalah = validasi.get();
            if (masalah != null) { error.setText(masalah); ev.consume(); }
        });
        Optional<ButtonType> hasil = dialog.showAndWait();
        return hasil.isPresent() && hasil.get() == pakai;
    }

    // Teks satu minuman di keranjang untuk pilihan "taruh di minuman mana".
    private String teksCup(OrderItem item) {
        return (cart.indexOf(item) + 1) + ". " + item.getMinuman().getNama() + " (" + item.getUkuran() + ")" + (item.isRewardItem() ? " [reward]" : "");
    }

    // Reward topping: pilih topping gratis, lalu pilih topping itu dipasang di minuman yang mana (kalau beli 2 minuman, tentukan salah satunya).
    private void pakaiRewardTopping(RewardHistory reward, int sisa) {
        if (cart.isEmpty()) { info("Tambahkan minuman ke keranjang terlebih dahulu.\nSetelah itu pilih topping gratis dan minuman tempat topping dipasang."); return; }
        if (toppings.isEmpty()) { info("Daftar topping belum tersedia."); return; }
        StringConverter<Topping> toppingText = new StringConverter<>() {
            @Override public String toString(Topping t) { return t == null ? "" : t.getNama() + "  •  Rp " + money(t.getHarga()) + " (gratis)"; }
            @Override public Topping fromString(String s) { return null; }
        };
        StringConverter<OrderItem> cupText = new StringConverter<>() {
            @Override public String toString(OrderItem i) { return i == null ? "" : teksCup(i); }
            @Override public OrderItem fromString(String s) { return null; }
        };
        VBox isi = new VBox(10);
        isi.setPadding(new Insets(6));
        Label ket = new Label("Reward: " + reward.getJudul() + " (" + reward.getLevelText() + ").\nPilih topping gratis, lalu pilih minuman tempat topping itu dipasang." + (sisa > 1 ? "\nBoleh dipasang di minuman yang berbeda." : ""));
        ket.setWrapText(true);
        isi.getChildren().add(ket);
        List<ComboBox<Topping>> toppingBoxes = new ArrayList<>();
        List<ComboBox<OrderItem>> cupBoxes = new ArrayList<>();
        for (int i = 0; i < sisa; i++) {
            ComboBox<Topping> tc = new ComboBox<>(FXCollections.observableArrayList(toppings));
            tc.setPromptText("Pilih topping gratis"); tc.setConverter(toppingText); tc.setMaxWidth(Double.MAX_VALUE);
            ComboBox<OrderItem> cc = new ComboBox<>(FXCollections.observableArrayList(cart));
            cc.setPromptText("Pasang di minuman mana?"); cc.setConverter(cupText); cc.setMaxWidth(Double.MAX_VALUE);
            if (cart.size() == 1) cc.setValue(cart.get(0));
            toppingBoxes.add(tc); cupBoxes.add(cc);
            Label judul = new Label(sisa > 1 ? "Topping gratis ke-" + (i + 1) + (i == 0 ? "" : " (opsional)") : "Topping gratis");
            judul.getStyleClass().add("field-heading");
            isi.getChildren().addAll(judul, tc, cc);
        }
        boolean ok = tampilkanDialogReward("Gunakan reward topping", reward.getJudul(), isi, () -> {
            Set<String> sudah = new HashSet<>();
            int dipakai = 0;
            for (int i = 0; i < toppingBoxes.size(); i++) {
                Topping t = toppingBoxes.get(i).getValue(); OrderItem c = cupBoxes.get(i).getValue();
                if (t == null && (c == null || sisa > 1 && i > 0)) continue;
                if (t == null || c == null) return "Lengkapi pilihan topping dan minumannya.";
                boolean sudahGratis = c.getListTopping().stream().anyMatch(x -> x.getTopping().getId() == t.getId() && x.getRewardId() > 0);
                if (sudahGratis || !sudah.add(t.getId() + "@" + System.identityHashCode(c))) return "Topping " + t.getNama() + " sudah gratis di minuman itu. Pilih topping atau minuman lain.";
                dipakai++;
            }
            return dipakai == 0 ? "Pilih minimal 1 topping gratis dan minuman tujuannya." : null;
        });
        if (!ok) return;
        StringBuilder ringkas = new StringBuilder();
        for (int i = 0; i < toppingBoxes.size(); i++) {
            Topping t = toppingBoxes.get(i).getValue(); OrderItem c = cupBoxes.get(i).getValue();
            if (t == null || c == null) continue;
            // Kalau topping yang sama sudah ada (berbayar) di minuman itu, topping itu yang digratiskan. Kalau belum ada, ditambahkan sebagai topping gratis.
            OrderItemTopping ada = null;
            for (OrderItemTopping x : c.getListTopping()) if (x.getTopping().getId() == t.getId() && !x.isGratis() && x.getRewardId() == 0) { ada = x; break; }
            if (ada == null) {
                c.addTopping(t, true);
                ada = c.getListTopping().get(c.getListTopping().size() - 1);
                ada.setTambahanReward(true);
            }
            ada.setGratis(true); ada.setRewardId(reward.getId());
            ringkas.append("• ").append(t.getNama()).append(" → ").append(teksCup(c)).append("\n");
        }
        updateCart();
        info("Topping gratis dipasang:\n" + ringkas + "\nReward baru terpakai setelah pesanan diselesaikan.");
    }

    // Satu baris pilihan minuman gratis di dialog: minuman, ukuran, sugar/honey, dan ice.
    private class BarisMinumanReward {
        final ComboBox<MinumanUkuran> drink = new ComboBox<>();
        final ComboBox<String> size = new ComboBox<>(), level = new ComboBox<>(), ice = new ComboBox<>();
        final Label levelLabel = new Label("Sugar level");
        final VBox node = new VBox(6);
        BarisMinumanReward(String judul, RewardHistory reward, List<MinumanUkuran> pilihan) {
            Label heading = new Label(judul); heading.getStyleClass().add("field-heading");
            drink.setItems(FXCollections.observableArrayList(pilihan));
            drink.setPromptText(reward.isMystery() ? "Seller memilih menu mystery" : "Pilih minuman");
            drink.setMaxWidth(Double.MAX_VALUE);
            drink.setConverter(new StringConverter<>() {
                @Override public String toString(MinumanUkuran m) { return m == null ? "" : m.getNama() + "  (" + m.getKategori() + ")"; }
                @Override public MinumanUkuran fromString(String s) { return null; }
            });
            size.setMaxWidth(Double.MAX_VALUE); level.setMaxWidth(Double.MAX_VALUE); ice.setMaxWidth(Double.MAX_VALUE);
            ice.setItems(FXCollections.observableArrayList(ICE_LEVELS)); ice.setValue("0%");
            size.setDisable(true); level.setDisable(true); ice.setDisable(true);
            GridPane grid = new GridPane(); grid.setHgap(8); grid.setVgap(4);
            grid.add(new Label("Ukuran"), 0, 0); grid.add(levelLabel, 1, 0); grid.add(new Label("Ice level"), 2, 0);
            grid.add(size, 0, 1); grid.add(level, 1, 1); grid.add(ice, 2, 1);
            // Pilihan ukuran, sugar/honey menyesuaikan minuman yang dipilih.
            drink.valueProperty().addListener((o, a, d) -> {
                if (d == null) return;
                boolean single = d.getHargaSatuan() > 0;
                String kecil = single ? "Single" : "Medium", besar = single ? "Single" : "Large";
                if (reward.isUpsize()) { size.setItems(FXCollections.observableArrayList(besar)); size.setValue(besar); size.setDisable(true); }
                else if (reward.isMystery()) { size.setItems(FXCollections.observableArrayList(kecil)); size.setValue(kecil); size.setDisable(true); }
                else { size.setItems(FXCollections.observableArrayList(single ? List.of("Single") : List.of("Medium", "Large"))); size.setValue(kecil); size.setDisable(single); }
                boolean honey = "Honey Series".equalsIgnoreCase(d.getKategori());
                levelLabel.setText(honey ? "Honey level" : "Sugar level");
                level.setItems(FXCollections.observableArrayList(honey ? HONEY_LEVELS : SUGAR_LEVELS)); level.setValue("100%");
                level.setDisable(false); ice.setDisable(false);
            });
            node.getChildren().addAll(heading, drink, grid);
        }
        // Bikin item keranjang dari pilihan di baris ini. Null kalau minuman belum dipilih.
        OrderItem buatItem(RewardHistory reward) {
            MinumanUkuran d = drink.getValue();
            if (d == null) return null;
            boolean honey = "Honey Series".equalsIgnoreCase(d.getKategori());
            OrderItem item = new OrderItem();
            item.setMinuman(d); item.setJumlah(1); item.setUkuran(size.getValue());
            item.setSugar(honey ? "-" : level.getValue()); item.setHoney(honey ? level.getValue() : "-"); item.setIce(ice.getValue());
            item.setRewardItem(true); item.setRewardLabel(reward.getJudul()); item.setRewardId(reward.getId());
            return item;
        }
    }

    // Reward minuman: pilih minuman gratisnya. Daftar yang muncul hanya varian yang berlaku untuk reward itu
    // (misal reward Fruit Tea hanya menampilkan Fruit Tea). Topping tambahan tetap dibayar.
    private void pakaiRewardMinuman(RewardHistory reward, int sisa) {
        List<MinumanUkuran> pilihan = new ArrayList<>();
        for (MinumanUkuran d : drinks) if (reward.berlakuUntuk(d)) pilihan.add(d);
        if (pilihan.isEmpty()) { info("Belum ada minuman di katalog yang cocok untuk reward ini (" + reward.getVarianText() + ")."); return; }
        VBox isi = new VBox(10);
        isi.setPadding(new Insets(6));
        String aturan = reward.isMystery() ? "Menu mystery dipilih oleh seller. Pelanggan tidak perlu tahu menunya."
                : "Pilihan: " + reward.getVarianText() + (reward.isUpsize() ? ", ukuran otomatis paling besar (free upsize)." : ", ukuran bebas.");
        Label ket = new Label("Reward: " + reward.getJudul() + " (" + reward.getLevelText() + ").\n" + aturan + "\nTopping tambahan tetap dibayar.");
        ket.setWrapText(true);
        isi.getChildren().add(ket);
        List<BarisMinumanReward> baris = new ArrayList<>();
        for (int i = 0; i < sisa; i++) {
            BarisMinumanReward b = new BarisMinumanReward(sisa > 1 ? "Minuman gratis ke-" + (i + 1) + (i == 0 ? "" : " (opsional)") : "Minuman gratis", reward, pilihan);
            baris.add(b);
            isi.getChildren().add(b.node);
        }
        boolean ok = tampilkanDialogReward("Gunakan reward minuman", reward.getJudul(), isi,
                () -> baris.stream().anyMatch(b -> b.drink.getValue() != null) ? null : "Pilih minimal 1 minuman gratis.");
        if (!ok) return;
        StringBuilder ringkas = new StringBuilder();
        for (BarisMinumanReward b : baris) {
            OrderItem item = b.buatItem(reward);
            if (item == null) continue;
            cart.add(item);
            ringkas.append("• ").append(item.getMinuman().getNama()).append(" (").append(item.getUkuran()).append(")\n");
        }
        updateCart();
        info("Minuman gratis ditambahkan ke keranjang:\n" + ringkas + "\nReward baru terpakai setelah pesanan diselesaikan.");
    }

    // Handler tombol Bayar: bikin order dari keranjang, simpan ke database, dan tampilkan struk.
    @FXML private void checkout() {
        // Validasi: cabang harus dipilih dan keranjang nggak boleh kosong.
        if (selectedBranch == null) { info("Pilih cabang Teazzi terlebih dahulu sebelum memesan."); return; }
        if (cart.isEmpty()) { info("Keranjang masih kosong."); return; }
        try {
            // Member dipakai kalau dicentang. Kalau dicentang tapi belum dicari, minta cari dulu.
            Member member = memberCheckBox.isSelected() ? selectedMember : null;
            if (memberCheckBox.isSelected() && member == null) { info("Cari atau daftarkan member terlebih dahulu."); return; }
            // Nama pelanggan: nama member, atau isian kolom nama, atau "Non Member" kalau kosong.
            String customer = member != null ? member.getNama() : customerNameField.getText().trim();
            if (customer.isBlank()) customer = "Non Member";
            // Kasir diambil dari Session (kalau nggak ada dipakai kasir default dengan id 1).
            Seller seller = Session.seller;
            if (seller == null) { seller = new Seller(); seller.setId(1); }
            // Bikin order baru, tipe order "Takeaway". Cabang yang dipilih ikut disimpan di order, jadi nama dan alamatnya otomatis tercetak di struk.
            Order order = orderService.prepare(seller, selectedBranch, customer, member, "Takeaway", paymentComboBox.getValue(), 0);
            // Perulangan: pindahkan semua item di keranjang ke order.
            for (OrderItem item : cart) order.addItem(item);
            // Reward yang sudah dipasang di keranjang (minuman gratis dan topping gratis) dicatat sebagai diskon dan pemakaian reward.
            // Minuman gratis hanya menggratiskan harga minuman, topping tambahan tetap dibayar.
            String masalahReward = terapkanRewardKeOrder(order, member);
            if (masalahReward != null) { info(masalahReward); return; }
            order.hitungTotal();
            // Pembayaran lewat pop up: QRIS menampilkan QR code, Cash menampilkan ikon uang tunai beserta nominal dan kembalian.
            // Pesanan dengan total Rp 0 (semua tertutup reward) tidak perlu pop up pembayaran.
            double paid = order.getTotal();
            if (order.getTotal() > 0) {
                Pembayaran pembayaran = Pembayaran.buat(paymentComboBox.getValue(), order.getTotal(), order.getOrderID());
                // Kalau kasir sudah mengetik uang di form, nilainya jadi isi awal pop up Cash.
                if (pembayaran instanceof PembayaranCash cash) cash.setUangDiterima(PembayaranCash.parseNominal(cashField.getText()));
                boolean dikonfirmasi = PaymentDialog.tampilkan(cartListView.getScene().getWindow(), pembayaran);
                // Pembayaran dibatalkan: pesanan belum disimpan, keranjang dan reward tetap utuh.
                if (!dikonfirmasi) return;
                paid = pembayaran.getJumlahDibayar();
            } else if (Pembayaran.CASH.equals(paymentComboBox.getValue())) paid = 0;
            // Simpan jumlah bayar lalu simpan order ke database.
            order.setPembayaran(paid);
            // Simpan order. Untuk member, pemakaian reward dan penambahan stamp (1 per cup berbayar) ikut tersimpan di transaksi database yang sama,
            // jadi transaksi yang gagal atau dibatalkan tidak menambah stamp dan tidak memakai reward.
            orderService.save(order);
            // Muat ulang data member supaya struk menampilkan level dan stamp terbaru.
            if (member != null) memberDAO.findById(member.getId()).ifPresent(order::setMember);
            // Tampilkan struk di dialog "Pembayaran Berhasil". Isinya cuma bisa dibaca (nggak bisa diedit).
            TextArea receipt = new TextArea(order.getReceiptText()); receipt.setEditable(false); receipt.setWrapText(false); receipt.setPrefColumnCount(48); receipt.setPrefRowCount(24);
            Alert done = new Alert(Alert.AlertType.INFORMATION); done.setTitle("Pembayaran Berhasil"); done.setHeaderText("Terima kasih sudah memesan di Teaji!"); done.getDialogPane().setContent(receipt); done.showAndWait();
            // Kalau transaksi ini membuat member mendapat reward baru, kasir bisa memilih klaim sekarang atau nanti.
            if (member != null) announceNewRewards(order, member);
            // Setelah selesai, form dan keranjang dikosongkan buat transaksi berikutnya.
            cart.clear(); editingItem = null; updateCart(); selectedMember = null; phoneField.clear(); customerNameField.clear(); memberCheckBox.setSelected(false); memberInfoLabel.setText("Pelanggan non-member"); cashField.clear(); showMemberReward();
        // Kalau gagal menyimpan, tampilkan pesan error. Transaksi gagal tidak mendapat stamp.
        } catch (Exception e) { showError("Transaksi gagal disimpan. Periksa struktur tabel orders dan detail transaksi.", e); }
    }

    // Harga minuman saja (tanpa topping) untuk satu item. Ini nilai yang digratiskan oleh reward minuman.
    private double basePrice(OrderItem item) { return item.getMinuman().getHarga(item.getUkuran()) * item.getJumlah(); }

    // Harga yang benar-benar dibayar untuk satu item di keranjang (minuman reward gratis, topping gratis tidak dihitung).
    private double payable(OrderItem item) { return item.getHarga() - (item.isRewardItem() ? basePrice(item) : 0); }

    // Catat reward yang dipasang di keranjang ke order: diskon sebesar harga minuman gratis, ringkasan reward, dan pemakaian kuota.
    // Hasilnya null kalau berhasil, atau pesan masalah kalau reward tidak bisa dipakai.
    private String terapkanRewardKeOrder(Order order, Member member) throws Exception {
        Map<Integer, Integer> pakai = new LinkedHashMap<>();
        double potongan = 0;
        for (OrderItem it : cart) {
            if (it.isRewardItem() && it.getRewardId() > 0) { pakai.merge(it.getRewardId(), it.getJumlah(), Integer::sum); potongan += basePrice(it); }
            for (OrderItemTopping t : it.getListTopping()) if (t.getRewardId() > 0) pakai.merge(t.getRewardId(), 1, Integer::sum);
        }
        if (pakai.isEmpty()) return null;
        if (member == null) return "Reward hanya bisa dipakai oleh member.\nCentang pelanggan member, atau hapus item reward dari keranjang.";
        // Pastikan semua reward masih bisa dipakai (sudah diklaim dan kuotanya cukup).
        Map<Integer, RewardHistory> bisaDipakai = new LinkedHashMap<>();
        for (RewardHistory h : rewardService.getUsable(member.getId())) bisaDipakai.put(h.getId(), h);
        for (Map.Entry<Integer, Integer> e : pakai.entrySet()) {
            RewardHistory h = bisaDipakai.get(e.getKey());
            if (h == null) return "Ada reward di keranjang yang sudah tidak bisa dipakai (belum diklaim, sudah habis, atau milik member lain).\nHapus item reward dari keranjang lalu coba lagi.";
            if (e.getValue() > h.getSisaKuota()) return "Kuota reward \"" + h.getJudul() + "\" tidak cukup (sisa " + h.getSisaKuota() + ").\nKurangi item reward di keranjang.";
            order.addRewardUsage(h.getId(), e.getValue());
            order.addRewardSummary(h.getJudul() + " x" + e.getValue() + " - " + h.getLevelText());
        }
        order.addDiscount(potongan);
        return null;
    }

    // Setelah transaksi member berhasil: beri tahu stamp bertambah dan ada reward baru. Kasir/pelanggan boleh pilih klaim sekarang atau nanti
    // (reward yang tidak diklaim tetap tersimpan dan bisa diklaim kapan saja). Juga info kalau level selesai.
    private void announceNewRewards(Order order, Member member) {
        if (order.getRewardBaru().isEmpty()) return;
        StringBuilder msg = new StringBuilder("Selamat! Transaksi ini menambah " + order.getStampDidapat() + " stamp dan membuka reward baru:\n");
        for (RewardHistory h : order.getRewardBaru()) {
            msg.append("• Stamp ").append(h.getMilestone()).append(": ").append(h.getJudul()).append(" (").append(h.getLevelText()).append(")\n");
            if (h.getMilestone() == Reward.STAMP_PER_LEVEL) {
                msg.append(h.getLevel() == Reward.LEVEL_MAKS
                        ? "  Level 4 (Trendsetter) selesai, stamp card kembali ke Level 1.\n"
                        : "  Level " + h.getLevel() + " (" + Reward.namaLevel(h.getLevel()) + ") selesai, naik ke Level " + (h.getLevel() + 1) + ".\n");
            }
        }
        msg.append("\nKlaim reward sekarang? Kalau memilih \"Nanti Saja\", reward tetap tersimpan dan bisa diklaim kapan saja.");
        ButtonType klaim = new ButtonType("Klaim Sekarang", ButtonBar.ButtonData.YES);
        ButtonType nanti = new ButtonType("Nanti Saja", ButtonBar.ButtonData.NO);
        Alert tanya = new Alert(Alert.AlertType.CONFIRMATION, msg.toString(), klaim, nanti);
        tanya.setTitle("Reward Baru"); tanya.setHeaderText("Reward baru untuk " + member.getNama());
        if (tanya.showAndWait().orElse(nanti) != klaim) return;
        try {
            for (RewardHistory h : order.getRewardBaru()) rewardService.claim(h.getId(), member.getId());
            info("Reward berhasil diklaim. Pakai di transaksi berikutnya lewat tombol \"Gunakan Reward\" setelah member dicari.");
        } catch (Exception e) { showError("Gagal mengklaim reward.", e); }
    }

    // Perbarui tampilan keranjang dan total harganya.
    private void updateCart() {
        cartListView.setItems(FXCollections.observableArrayList(cart));
        double total = cart.stream().mapToDouble(this::payable).sum();
        cartTotalLabel.setText("Rp " + money(total) + "  •  " + cart.size() + " cup");
    }
    // Method bantu: format angka ke gaya Indonesia (titik pemisah ribuan).
    private String money(double value) { return rupiah.format(value); }
    // Tampilkan dialog informasi.
    private void info(String message) { new Alert(Alert.AlertType.INFORMATION, message).showAndWait(); }
    // Tampilkan dialog error beserta detail pesannya.
    private void showError(String message, Exception e) { new Alert(Alert.AlertType.ERROR, message + "\n\nDetail: " + e.getMessage()).showAndWait(); }
}
