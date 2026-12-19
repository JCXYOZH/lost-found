package com.lzh.dao;

import com.lzh.model.MatchRecord;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class MatchDao extends BaseDao {
    private static final String COLS="id,lost_item_id,found_item_id,match_score,match_reason,source,status,confirmed_by,confirmed_at,created_at,updated_at";
    public long upsert(Connection c, MatchRecord m) throws SQLException {
        update(c,"INSERT INTO match_record(lost_item_id,found_item_id,match_score,match_reason,source,status) VALUES(?,?,?,?,?,'pending') ON DUPLICATE KEY UPDATE match_score=IF(status='confirmed',match_score,VALUES(match_score)),match_reason=IF(status='confirmed',match_reason,VALUES(match_reason)),source=IF(status='confirmed',source,VALUES(source)),status=IF(status='confirmed',status,'pending'),updated_at=NOW(3)",
                m.getLostItemId(),m.getFoundItemId(),m.getMatchScore(),m.getMatchReason(),m.getSource());
        MatchRecord saved=queryOne(c,"SELECT "+COLS+" FROM match_record WHERE lost_item_id=? AND found_item_id=?",this::map,m.getLostItemId(),m.getFoundItemId());
        return saved==null?-1:saved.getId();
    }
    public MatchRecord findById(Connection c,long id) throws SQLException { return queryOne(c,"SELECT "+COLS+" FROM match_record WHERE id=?",this::map,id); }
    public MatchRecord findConfirmedForItem(Connection c,long itemId) throws SQLException { return queryOne(c,"SELECT "+COLS+" FROM match_record WHERE status='confirmed' AND (lost_item_id=? OR found_item_id=?) LIMIT 1",this::map,itemId,itemId); }
    public List<MatchRecord> list(Connection c,String status,int offset,int size) throws SQLException {
        if(status==null||status.isEmpty()) return query(c,"SELECT "+COLS+" FROM match_record ORDER BY created_at DESC LIMIT ?,?",this::map,offset,size);
        return query(c,"SELECT "+COLS+" FROM match_record WHERE status=? ORDER BY match_score DESC,created_at DESC LIMIT ?,?",this::map,status,offset,size);
    }
    public long count(Connection c,String status) throws SQLException { Long n; if(status==null||status.isEmpty()) n=queryOne(c,"SELECT COUNT(*) FROM match_record",r->r.getLong(1)); else n=queryOne(c,"SELECT COUNT(*) FROM match_record WHERE status=?",r->r.getLong(1),status); return n==null?0:n; }
    public int applyAiRecommendation(Connection c,long id,java.math.BigDecimal score,String reason) throws SQLException { return update(c,"UPDATE match_record SET match_score=COALESCE(?,match_score),match_reason=COALESCE(?,match_reason),source='ai' WHERE id=? AND status='pending'",score,reason,id); }
    public int confirm(Connection c,long id,long adminId) throws SQLException { return update(c,"UPDATE match_record SET status='confirmed',confirmed_by=?,confirmed_at=NOW(3) WHERE id=? AND status='pending'",adminId,id); }
    public int updateStatus(Connection c,long id,String status,long adminId) throws SQLException { return update(c,"UPDATE match_record SET status=?,confirmed_by=?,confirmed_at=CASE WHEN ?='confirmed' THEN NOW(3) ELSE confirmed_at END WHERE id=?",status,adminId,status,id); }
    public int supersedeOtherPending(Connection c,long lostId,long foundId,long keepId) throws SQLException { return update(c,"UPDATE match_record SET status='superseded' WHERE id<>? AND status='pending' AND ((lost_item_id=? AND found_item_id=?) OR lost_item_id=? OR found_item_id=?)",keepId,lostId,foundId,lostId,foundId); }
    private MatchRecord map(ResultSet r) throws SQLException {
        MatchRecord v=new MatchRecord(); v.setId(r.getLong("id")); v.setLostItemId(r.getLong("lost_item_id")); v.setFoundItemId(r.getLong("found_item_id")); v.setMatchScore(r.getBigDecimal("match_score")); v.setMatchReason(r.getString("match_reason")); v.setSource(r.getString("source")); v.setStatus(r.getString("status")); v.setConfirmedBy(nullableLong(r,"confirmed_by")); v.setConfirmedAt(dateTime(r,"confirmed_at")); v.setCreatedAt(dateTime(r,"created_at")); v.setUpdatedAt(dateTime(r,"updated_at")); return v;
    }
}
