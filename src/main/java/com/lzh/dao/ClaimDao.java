package com.lzh.dao;

import com.lzh.model.Claim;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class ClaimDao extends BaseDao {
    private static final String COLS="id,item_id,claimant_id,claim_reason,proof_text,risk_level,risk_reason,status,review_reason,reviewed_by,reviewed_at,active_marker,created_at,updated_at";
    public long insert(Connection c, Claim claim) throws SQLException { return insert(c,"INSERT INTO claim(item_id,claimant_id,claim_reason,proof_text,status) VALUES(?,?,?,?,'pending')",claim.getItemId(),claim.getClaimantId(),claim.getClaimReason(),claim.getProofText()); }
    public Claim findById(Connection c,long id) throws SQLException { return queryOne(c,"SELECT "+COLS+" FROM claim WHERE id=?",this::map,id); }
    public Claim findActive(Connection c,long itemId,long claimantId) throws SQLException { return queryOne(c,"SELECT "+COLS+" FROM claim WHERE item_id=? AND claimant_id=? AND status IN ('pending','approved')",this::map,itemId,claimantId); }
    public List<Claim> listByClaimant(Connection c,long userId,int offset,int size) throws SQLException { return query(c,"SELECT "+COLS+" FROM claim WHERE claimant_id=? ORDER BY created_at DESC LIMIT ?,?",this::map,userId,offset,size); }
    public long countByClaimant(Connection c,long userId) throws SQLException { Long n=queryOne(c,"SELECT COUNT(*) FROM claim WHERE claimant_id=?",r->r.getLong(1),userId); return n==null?0:n; }
    public List<Claim> listAll(Connection c,String status,int offset,int size) throws SQLException {
        if(status==null||status.isEmpty()) return query(c,"SELECT "+COLS+" FROM claim ORDER BY created_at DESC LIMIT ?,?",this::map,offset,size);
        return query(c,"SELECT "+COLS+" FROM claim WHERE status=? ORDER BY created_at DESC LIMIT ?,?",this::map,status,offset,size);
    }
    public long countAll(Connection c,String status) throws SQLException {
        Long n;
        if(status==null||status.isEmpty()) n=queryOne(c,"SELECT COUNT(*) FROM claim",r->r.getLong(1));
        else n=queryOne(c,"SELECT COUNT(*) FROM claim WHERE status=?",r->r.getLong(1),status);
        return n==null?0:n;
    }
    public List<Claim> listPendingForItem(Connection c,long itemId,long excludedId) throws SQLException { return query(c,"SELECT "+COLS+" FROM claim WHERE item_id=? AND status='pending' AND id<>?",this::map,itemId,excludedId); }
    public int updateStatus(Connection c,long id,String status,long reviewerId,String reason) throws SQLException { return update(c,"UPDATE claim SET status=?,reviewed_by=?,review_reason=?,reviewed_at=NOW(3) WHERE id=?",status,reviewerId,reason,id); }
    public int cancel(Connection c,long id,long claimantId) throws SQLException { return update(c,"UPDATE claim SET status='canceled',reviewed_at=NOW(3) WHERE id=? AND claimant_id=? AND status='pending'",id,claimantId); }
    public int updateRisk(Connection c,long id,String level,String reason) throws SQLException { return update(c,"UPDATE claim SET risk_level=?,risk_reason=? WHERE id=?",level,reason,id); }
    private Claim map(ResultSet r) throws SQLException {
        Claim v=new Claim(); v.setId(r.getLong("id")); v.setItemId(r.getLong("item_id")); v.setClaimantId(r.getLong("claimant_id")); v.setClaimReason(r.getString("claim_reason")); v.setProofText(r.getString("proof_text"));
        v.setRiskLevel(r.getString("risk_level")); v.setRiskReason(r.getString("risk_reason")); v.setStatus(r.getString("status")); v.setReviewReason(r.getString("review_reason")); v.setReviewedBy(nullableLong(r,"reviewed_by"));
        v.setReviewedAt(dateTime(r,"reviewed_at")); v.setActiveMarker(nullableInt(r,"active_marker")); v.setCreatedAt(dateTime(r,"created_at")); v.setUpdatedAt(dateTime(r,"updated_at")); return v;
    }
}
