package main.java.controller;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;
import main.java.database.MemberDAO;
import main.java.model.Member;
import main.java.model.Reward;
import main.java.model.RewardHistory;
import java.util.List;
import java.util.Map;
// Controller halaman Reward (reward_table.fxml): stamp card member (level, stamp, progress, reward), tombol klaim, dan riwayat reward.
public class RewardFxController {
    // Komponen form dan tampilan status yang tersambung ke FXML.
    @FXML TextField memberIdField,rewardField;
    @FXML Label memberNameLabel,levelLabel,stampLabel,rewardNextLabel,claimInfoLabel,historyTitleLabel;
    @FXML ProgressBar progressBar;
    @FXML FlowPane stampGrid;
    @FXML ComboBox<RewardHistory> claimComboBox;
    @FXML Button claimButton;
    @FXML TableView<MemberRewardRow> progressTable;
    @FXML TableView<RewardHistory> historyTable;
    // Controller reward dipakai buat ambil data dan klaim. memberDAO dipakai buat ambil data member (nama + stamp card).
    private final RewardController service=new RewardController();
    private final MemberDAO memberDAO=new MemberDAO();
    // Member yang statusnya lagi ditampilkan (0 = belum ada).
    private int currentMemberId=0;
    // Penanda supaya perubahan teks di kolom ID karena klik tabel nggak memicu pemuatan dua kali.
    private boolean updatingSelection=false;

    // Otomatis jalan pas halaman dibuka: kosongkan status dan tampilkan tabel.
    @FXML private void initialize(){
        // Kalau baris member di tabel progress diklik, statusnya langsung tampil.
        progressTable.getSelectionModel().selectedItemProperty().addListener((o,a,b)->{
            if(b!=null&&!updatingSelection){memberIdField.setText(""+b.getMemberId());loadStatus();}
        });
        clearStatus();
        refreshTables();
    }
    // Handler tombol Tampilkan Status: ambil member dari ID di form lalu tampilkan level, stamp, progress, dan reward-nya.
    @FXML private void showStatus(){loadStatus();}
    // Handler tombol Klaim: klaim reward yang dipilih di combo box (kalau nggak ada yang dipilih, yang pertama). Satu reward cuma bisa diklaim sekali.
    @FXML private void claim(){
        try{
            if(currentMemberId<=0){info("Tampilkan status member terlebih dahulu.");return;}
            RewardHistory target=claimComboBox.getValue()!=null?claimComboBox.getValue():(claimComboBox.getItems().isEmpty()?null:claimComboBox.getItems().get(0));
            if(target==null){info("Belum ada reward yang bisa diklaim.");return;}
            service.claim(target.getId(),currentMemberId);
            rewardField.setText(target.getJudul());
            info("Reward berhasil diklaim: "+target.getJudul()+"\nReward dipakai di halaman Menu & Pemesanan: cari member, lalu tekan tombol \"Gunakan Reward\".");
            loadStatus();
        }catch(Exception e){error(e);}
    }

    // Ambil data member dari ID di form lalu isi tampilan status.
    private void loadStatus(){
        try{
            int id;
            try{id=Integer.parseInt(memberIdField.getText().trim());}
            catch(NumberFormatException ex){info("Masukkan ID member berupa angka.");return;}
            Member m=memberDAO.findById(id).orElse(null);
            if(m==null){clearStatus();info("Member dengan ID "+id+" tidak ditemukan.");return;}
            currentMemberId=id;
            Reward r=m.getReward();
            // Info level, stamp, progress, dan reward.
            memberNameLabel.setText(m.getNama()+" • "+m.getNomorTelepon());
            levelLabel.setText(r.getLevelText()+"  —  "+r.getSloganLevel());
            stampLabel.setText("Stamp "+r.getProgressText()+"  •  Total "+r.getTotalStamp()+"/"+Reward.totalSiklus());
            progressBar.setProgress(r.getProgress());
            rewardNextLabel.setText("Hadiah "+r.getLevelText()+":\n"+r.getDaftarHadiah()+"\n"+r.getRewardBerikutnya());
            drawStamps(r);
            // Tombol klaim cuma muncul kalau ada reward yang sudah didapat dan belum diklaim.
            List<RewardHistory> claimable=service.getClaimable(id);
            claimComboBox.setItems(FXCollections.observableArrayList(claimable));
            boolean ada=!claimable.isEmpty();
            claimComboBox.setVisible(ada);claimComboBox.setManaged(ada);
            claimButton.setVisible(ada);claimButton.setManaged(ada);
            if(ada)claimComboBox.getSelectionModel().selectFirst();
            claimInfoLabel.setText(ada?claimable.size()+" reward siap diklaim!":"Belum ada reward yang siap diklaim.");
            rewardField.setText(ada?claimable.get(0).getJudul():"-");
            refreshTables();
        }catch(Exception e){error(e);}
    }
    // Gambar kotak-kotak stamp (20 per level): terisi = sudah dapat stamp, kotak emas = stamp hadiah (ke-10, ke-15, ke-20; ke-20 berbintang).
    private void drawStamps(Reward r){
        stampGrid.getChildren().clear();
        int target=r.getStampDibutuhkan();
        for(int i=1;i<=target;i++){
            int idx=-1;
            for(int k=0;k<Reward.MILESTONE.length;k++)if(Reward.MILESTONE[k]==i)idx=k;
            Label dot=new Label(i==target?"★":""+i);
            dot.getStyleClass().add("stamp-dot");
            if(i<=r.getStamp())dot.getStyleClass().add("stamp-dot-filled");
            if(idx>=0){
                dot.getStyleClass().add("stamp-dot-special");
                dot.setTooltip(new Tooltip("Stamp "+i+": "+r.getHadiah(idx)));
            }
            stampGrid.getChildren().add(dot);
        }
    }
    // Kosongkan tampilan status member.
    private void clearStatus(){
        currentMemberId=0;
        memberNameLabel.setText("Belum ada member dipilih");
        levelLabel.setText("-");
        stampLabel.setText("Stamp -");
        progressBar.setProgress(0);
        rewardNextLabel.setText("Masukkan ID member atau pilih member di tabel.");
        stampGrid.getChildren().clear();
        claimComboBox.getItems().clear();
        claimComboBox.setVisible(false);claimComboBox.setManaged(false);
        claimButton.setVisible(false);claimButton.setManaged(false);
        claimInfoLabel.setText("Belum ada reward yang siap diklaim.");
        rewardField.setText("");
    }
    // Muat ulang tabel progress semua member dan tabel riwayat reward (milik member terpilih, atau semua member).
    private void refreshTables(){
        try{
            Map<Integer,Integer> siap=service.countClaimable();
            var rows=FXCollections.<MemberRewardRow>observableArrayList();
            for(Member m:memberDAO.findAll()){
                Reward r=m.getReward();
                rows.add(new MemberRewardRow(m.getId(),m.getNama(),r.getLevelText(),r.getProgressText(),r.getTotalStamp()+"/"+Reward.totalSiklus(),siap.getOrDefault(m.getId(),0)));
            }
            updatingSelection=true;
            progressTable.setItems(rows);
            updatingSelection=false;
            historyTitleLabel.setText(currentMemberId>0?"Riwayat reward member #"+currentMemberId:"Riwayat reward semua member");
            historyTable.setItems(FXCollections.observableArrayList(service.getHistory(currentMemberId)));
        }catch(Exception e){updatingSelection=false;error(e);}
    }
    // Class kecil (inner class static) buat satu baris tabel progress member. Getter-nya dibaca otomatis oleh kolom tabel.
    public static class MemberRewardRow{
        private final int memberId,rewardSiap;
        private final String nama,levelText,progressText,totalText;
        // Constructor: isi data satu baris.
        public MemberRewardRow(int id,String nama,String level,String progress,String total,int siap){memberId=id;this.nama=nama;levelText=level;progressText=progress;totalText=total;rewardSiap=siap;}
        public int getMemberId(){return memberId;}
        public String getNama(){return nama;}
        public String getLevelText(){return levelText;}
        public String getProgressText(){return progressText;}
        public String getTotalText(){return totalText;}
        public int getRewardSiap(){return rewardSiap;}
    }
    // Tampilkan dialog informasi dan dialog error.
    private void info(String m){new Alert(Alert.AlertType.INFORMATION,m).showAndWait();}
    private void error(Exception e){new Alert(Alert.AlertType.ERROR,e.getMessage()).showAndWait();}
}
