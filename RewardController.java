package main.java.controller;
import main.java.database.RewardDAO;
import main.java.model.Reward;
import main.java.model.RewardHistory;
import java.sql.SQLException;
import java.util.*;

// Controller buat reward member.
public class RewardController {
    // DAO yang dipakai buat akses data reward.
    private final RewardDAO dao=new RewardDAO();
    // Ambil stamp card (level dan stamp) milik satu member.
    public Reward getReward(int memberId)throws SQLException{return dao.findByMemberId(memberId);}
    // Reward yang siap diklaim (sudah didapat tapi belum diklaim).
    public List<RewardHistory> getClaimable(int memberId)throws SQLException{return dao.findClaimable(memberId);}
    // Reward yang sudah diklaim dan masih bisa dipakai di transaksi.
    public List<RewardHistory> getUsable(int memberId)throws SQLException{return dao.findUsable(memberId);}
    // Riwayat reward satu member, atau semua member kalau memberId <= 0.
    public List<RewardHistory> getHistory(int memberId)throws SQLException{return memberId>0?dao.findByMember(memberId):dao.findAllHistory();}
    // Jumlah reward siap klaim per member.
    public Map<Integer,Integer> countClaimable()throws SQLException{return dao.countClaimableByMember();}
    // Klaim satu reward. Hanya bisa satu kali per reward.
    public void claim(int rewardId,int memberId)throws SQLException{dao.claim(rewardId,memberId);}
}
