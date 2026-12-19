package com.lzh.dao;

import com.lzh.model.Notice;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class NoticeDao extends BaseDao {
    private static final String COLS="id,title,content,status,publisher_id,published_at,created_at,updated_at";
    public long insert(Connection c,Notice n) throws SQLException { return insert(c,"INSERT INTO notice(title,content,status,publisher_id,published_at) VALUES(?,?,?,?,CASE WHEN ?='published' THEN NOW(3) ELSE NULL END)",n.getTitle(),n.getContent(),n.getStatus(),n.getPublisherId(),n.getStatus()); }
    public int update(Connection c,Notice n) throws SQLException { return update(c,"UPDATE notice SET title=?,content=?,status=?,published_at=CASE WHEN ?='published' AND published_at IS NULL THEN NOW(3) ELSE published_at END WHERE id=?",n.getTitle(),n.getContent(),n.getStatus(),n.getStatus(),n.getId()); }
    public int updateStatus(Connection c,long id,String status) throws SQLException { return update(c,"UPDATE notice SET status=?,published_at=CASE WHEN ?='published' AND published_at IS NULL THEN NOW(3) ELSE published_at END WHERE id=?",status,status,id); }
    public int delete(Connection c,long id) throws SQLException { return update(c,"DELETE FROM notice WHERE id=?",id); }
    public Notice findById(Connection c,long id) throws SQLException { return queryOne(c,"SELECT "+COLS+" FROM notice WHERE id=?",this::map,id); }
    public List<Notice> listPublished(Connection c,int offset,int size) throws SQLException { return query(c,"SELECT "+COLS+" FROM notice WHERE status='published' ORDER BY published_at DESC LIMIT ?,?",this::map,offset,size); }
    public long countPublished(Connection c) throws SQLException { Long n=queryOne(c,"SELECT COUNT(*) FROM notice WHERE status='published'",r->r.getLong(1)); return n==null?0:n; }
    public List<Notice> listAll(Connection c,int offset,int size) throws SQLException { return query(c,"SELECT "+COLS+" FROM notice ORDER BY created_at DESC LIMIT ?,?",this::map,offset,size); }
    public long countAll(Connection c) throws SQLException { Long n=queryOne(c,"SELECT COUNT(*) FROM notice",r->r.getLong(1)); return n==null?0:n; }
    private Notice map(ResultSet r) throws SQLException { Notice v=new Notice(); v.setId(r.getLong("id")); v.setTitle(r.getString("title")); v.setContent(r.getString("content")); v.setStatus(r.getString("status")); v.setPublisherId(r.getLong("publisher_id")); v.setPublishedAt(dateTime(r,"published_at")); v.setCreatedAt(dateTime(r,"created_at")); v.setUpdatedAt(dateTime(r,"updated_at")); return v; }
}
