package com.lzh.dao;

import com.lzh.model.Report;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class ReportDao extends BaseDao {
    private static final String COLS="id,reporter_id,item_id,comment_id,reason,description,status,process_result,processed_by,processed_at,created_at";
    public long insert(Connection c,Report r) throws SQLException { return insert(c,"INSERT INTO report(reporter_id,item_id,comment_id,reason,description,status) VALUES(?,?,?,?,?,'pending')",r.getReporterId(),r.getItemId(),r.getCommentId(),r.getReason(),r.getDescription()); }
    public Report findById(Connection c,long id) throws SQLException { return queryOne(c,"SELECT "+COLS+" FROM report WHERE id=?",this::map,id); }
    public List<Report> list(Connection c,String status,int offset,int size) throws SQLException { if(status==null||status.isEmpty()) return query(c,"SELECT "+COLS+" FROM report ORDER BY created_at DESC LIMIT ?,?",this::map,offset,size); return query(c,"SELECT "+COLS+" FROM report WHERE status=? ORDER BY created_at DESC LIMIT ?,?",this::map,status,offset,size); }
    public long count(Connection c,String status) throws SQLException { Long n; if(status==null||status.isEmpty()) n=queryOne(c,"SELECT COUNT(*) FROM report",r->r.getLong(1)); else n=queryOne(c,"SELECT COUNT(*) FROM report WHERE status=?",r->r.getLong(1),status); return n==null?0:n; }
    public int process(Connection c,long id,String status,long adminId,String result) throws SQLException { return update(c,"UPDATE report SET status=?,processed_by=?,process_result=?,processed_at=NOW(3) WHERE id=?",status,adminId,result,id); }
    private Report map(ResultSet r) throws SQLException { Report v=new Report(); v.setId(r.getLong("id")); v.setReporterId(r.getLong("reporter_id")); v.setItemId(nullableLong(r,"item_id")); v.setCommentId(nullableLong(r,"comment_id")); v.setReason(r.getString("reason")); v.setDescription(r.getString("description")); v.setStatus(r.getString("status")); v.setProcessResult(r.getString("process_result")); v.setProcessedBy(nullableLong(r,"processed_by")); v.setProcessedAt(dateTime(r,"processed_at")); v.setCreatedAt(dateTime(r,"created_at")); return v; }
}
