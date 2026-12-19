package com.lzh.dao;

import com.lzh.model.AiCallLog;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class AiCallLogDao extends BaseDao {
    public long insert(Connection c,AiCallLog l) throws SQLException { return insert(c,"INSERT INTO ai_call_log(user_id,scenario,model_name,duration_ms,status,degraded,error_message) VALUES(?,?,?,?,?,?,?)",l.getUserId(),l.getScenario(),l.getModelName(),l.getDurationMs(),l.getStatus(),Boolean.TRUE.equals(l.getDegraded())?1:0,l.getErrorMessage()); }
    public List<AiCallLog> list(Connection c,int offset,int size) throws SQLException { return query(c,"SELECT id,user_id,scenario,model_name,duration_ms,status,degraded,error_message,created_at FROM ai_call_log ORDER BY created_at DESC LIMIT ?,?",this::map,offset,size); }
    public long count(Connection c) throws SQLException { Long n=queryOne(c,"SELECT COUNT(*) FROM ai_call_log",r->r.getLong(1)); return n==null?0:n; }
    private AiCallLog map(ResultSet r) throws SQLException { AiCallLog v=new AiCallLog(); v.setId(r.getLong("id")); v.setUserId(nullableLong(r,"user_id")); v.setScenario(r.getString("scenario")); v.setModelName(r.getString("model_name")); v.setDurationMs(r.getLong("duration_ms")); v.setStatus(r.getString("status")); v.setDegraded(r.getBoolean("degraded")); v.setErrorMessage(r.getString("error_message")); v.setCreatedAt(dateTime(r,"created_at")); return v; }
}
