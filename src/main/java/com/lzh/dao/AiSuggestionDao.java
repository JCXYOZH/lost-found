package com.lzh.dao;

import com.lzh.model.AiSuggestion;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class AiSuggestionDao extends BaseDao {
    private static final String COLS="id,scenario,target_type,target_id,category_suggestions,keywords,match_score,match_reason,risk_level,risk_reason,missing_fields,sensitive_words,recommendations,status,model_name,degraded,reviewer_id,review_reason,reviewed_at,created_at,updated_at";
    public long insert(Connection c,AiSuggestion s) throws SQLException { return insert(c,"INSERT INTO ai_suggestion(scenario,target_type,target_id,category_suggestions,keywords,match_score,match_reason,risk_level,risk_reason,missing_fields,sensitive_words,recommendations,status,model_name,degraded) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",s.getScenario(),s.getTargetType(),s.getTargetId(),s.getCategorySuggestions(),s.getKeywords(),s.getMatchScore(),s.getMatchReason(),s.getRiskLevel(),s.getRiskReason(),s.getMissingFields(),s.getSensitiveWords(),s.getRecommendations(),s.getStatus(),s.getModelName(),Boolean.TRUE.equals(s.getDegraded())?1:0); }
    public AiSuggestion findById(Connection c,long id) throws SQLException { return queryOne(c,"SELECT "+COLS+" FROM ai_suggestion WHERE id=?",this::map,id); }
    public List<AiSuggestion> list(Connection c,String status,int offset,int size) throws SQLException { if(status==null||status.isEmpty()) return query(c,"SELECT "+COLS+" FROM ai_suggestion ORDER BY created_at DESC LIMIT ?,?",this::map,offset,size); return query(c,"SELECT "+COLS+" FROM ai_suggestion WHERE status=? ORDER BY created_at DESC LIMIT ?,?",this::map,status,offset,size); }
    public long count(Connection c,String status) throws SQLException { Long n; if(status==null||status.isEmpty()) n=queryOne(c,"SELECT COUNT(*) FROM ai_suggestion",r->r.getLong(1)); else n=queryOne(c,"SELECT COUNT(*) FROM ai_suggestion WHERE status=?",r->r.getLong(1),status); return n==null?0:n; }
    public int review(Connection c,long id,long reviewerId,String status,String reason) throws SQLException { return update(c,"UPDATE ai_suggestion SET status=?,reviewer_id=?,review_reason=?,reviewed_at=NOW(3) WHERE id=? AND status IN ('pending','informational')",status,reviewerId,reason,id); }
    public int markReviewed(Connection c,long id,long reviewerId,String status,String reason) throws SQLException { return update(c,"UPDATE ai_suggestion SET status=?,reviewer_id=?,review_reason=?,reviewed_at=NOW(3) WHERE id=?",status,reviewerId,reason,id); }
    private AiSuggestion map(ResultSet r) throws SQLException { AiSuggestion v=new AiSuggestion(); v.setId(r.getLong("id")); v.setScenario(r.getString("scenario")); v.setTargetType(r.getString("target_type")); v.setTargetId(r.getLong("target_id")); v.setCategorySuggestions(r.getString("category_suggestions")); v.setKeywords(r.getString("keywords")); v.setMatchScore(r.getBigDecimal("match_score")); v.setMatchReason(r.getString("match_reason")); v.setRiskLevel(r.getString("risk_level")); v.setRiskReason(r.getString("risk_reason")); v.setMissingFields(r.getString("missing_fields")); v.setSensitiveWords(r.getString("sensitive_words")); v.setRecommendations(r.getString("recommendations")); v.setStatus(r.getString("status")); v.setModelName(r.getString("model_name")); v.setDegraded(r.getBoolean("degraded")); v.setReviewerId(nullableLong(r,"reviewer_id")); v.setReviewReason(r.getString("review_reason")); v.setReviewedAt(dateTime(r,"reviewed_at")); v.setCreatedAt(dateTime(r,"created_at")); v.setUpdatedAt(dateTime(r,"updated_at")); return v; }
}
