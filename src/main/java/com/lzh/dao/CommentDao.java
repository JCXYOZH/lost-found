package com.lzh.dao;

import com.lzh.model.Comment;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class CommentDao extends BaseDao {
    public long insert(Connection connection, Comment comment) throws SQLException {
        return insert(connection, "INSERT INTO comment(item_id,user_id,content,sensitive_words,status) VALUES(?,?,?,?,'visible')", comment.getItemId(), comment.getUserId(), comment.getContent(), comment.getSensitiveWords());
    }
    public Comment findById(Connection connection, long id) throws SQLException {
        return queryOne(connection, "SELECT id,item_id,user_id,content,sensitive_words,status,created_at,updated_at FROM comment WHERE id=?", this::map, id);
    }
    public List<Comment> listVisibleByItem(Connection connection, long itemId, int offset, int size) throws SQLException {
        return query(connection, "SELECT id,item_id,user_id,content,sensitive_words,status,created_at,updated_at FROM comment WHERE item_id=? AND status='visible' ORDER BY created_at DESC LIMIT ?,?", this::map, itemId, offset, size);
    }
    public long countVisibleByItem(Connection connection, long itemId) throws SQLException {
        Long count=queryOne(connection,"SELECT COUNT(*) FROM comment WHERE item_id=? AND status='visible'",rs->rs.getLong(1),itemId); return count==null?0:count;
    }
    public List<Comment> listByUser(Connection connection, long userId, int offset, int size) throws SQLException {
        return query(connection, "SELECT id,item_id,user_id,content,sensitive_words,status,created_at,updated_at FROM comment WHERE user_id=? ORDER BY created_at DESC LIMIT ?,?", this::map, userId, offset, size);
    }
    public long countByUser(Connection connection, long userId) throws SQLException { Long c=queryOne(connection,"SELECT COUNT(*) FROM comment WHERE user_id=?",rs->rs.getLong(1),userId); return c==null?0:c; }
    public List<Comment> listAll(Connection connection, int offset, int size) throws SQLException {
        return query(connection, "SELECT id,item_id,user_id,content,sensitive_words,status,created_at,updated_at FROM comment ORDER BY created_at DESC LIMIT ?,?", this::map, offset, size);
    }
    public long countAll(Connection connection) throws SQLException { Long c=queryOne(connection,"SELECT COUNT(*) FROM comment",rs->rs.getLong(1)); return c==null?0:c; }
    public int markDeleted(Connection connection, long id) throws SQLException { return update(connection, "UPDATE comment SET status='deleted' WHERE id=?", id); }
    private Comment map(ResultSet rs) throws SQLException {
        Comment v=new Comment(); v.setId(rs.getLong("id")); v.setItemId(rs.getLong("item_id")); v.setUserId(rs.getLong("user_id")); v.setContent(rs.getString("content"));
        v.setSensitiveWords(rs.getString("sensitive_words")); v.setStatus(rs.getString("status")); v.setCreatedAt(dateTime(rs,"created_at")); v.setUpdatedAt(dateTime(rs,"updated_at")); return v;
    }
}
