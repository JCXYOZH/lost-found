package com.lzh.dao;

import com.lzh.model.Favorite;
import com.lzh.vo.ItemListVO;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class FavoriteDao extends BaseDao {
    public boolean exists(Connection connection, long userId, long itemId) throws SQLException {
        Long count = queryOne(connection, "SELECT COUNT(*) FROM favorite WHERE user_id=? AND item_id=?", rs -> rs.getLong(1), userId, itemId);
        return count != null && count > 0;
    }
    public int insert(Connection connection, long userId, long itemId) throws SQLException {
        return (int) insert(connection, "INSERT INTO favorite(user_id,item_id) VALUES(?,?)", userId, itemId);
    }
    public int delete(Connection connection, long userId, long itemId) throws SQLException {
        return update(connection, "DELETE FROM favorite WHERE user_id=? AND item_id=?", userId, itemId);
    }
    public long countByUser(Connection connection, long userId) throws SQLException {
        Long count = queryOne(connection, "SELECT COUNT(*) FROM favorite WHERE user_id=?", rs -> rs.getLong(1), userId);
        return count == null ? 0 : count;
    }
    public List<ItemListVO> listByUser(Connection connection, long userId, int offset, int size) throws SQLException {
        return query(connection, "SELECT i.id,i.item_type,i.title,i.description,i.location_detail,i.event_time,i.status,i.created_at,c.name AS category_name,l.name AS location_name," +
                        "(SELECT im.relative_path FROM item_image im WHERE im.item_id=i.id AND im.deleted=0 ORDER BY im.sort_no LIMIT 1) AS cover_image " +
                        "FROM favorite f JOIN item i ON i.id=f.item_id JOIN category c ON c.id=i.category_id JOIN campus_location l ON l.id=i.location_id WHERE f.user_id=? AND i.deleted=0 ORDER BY f.created_at DESC LIMIT ?,?",
                rs -> {
                    ItemListVO v = new ItemListVO(); v.setId(rs.getLong("id")); v.setItemType(rs.getString("item_type")); v.setTitle(rs.getString("title"));
                    String description=rs.getString("description"); v.setSummary(description == null ? "" : (description.length()>100 ? description.substring(0,100)+"…" : description));
                    v.setCategoryName(rs.getString("category_name")); v.setLocationName(rs.getString("location_name")); v.setLocationDetail(rs.getString("location_detail"));
                    v.setEventTime(dateTime(rs,"event_time")); v.setStatus(rs.getString("status")); v.setCoverImage(rs.getString("cover_image")); v.setCreatedAt(dateTime(rs,"created_at")); return v;
                }, userId, offset, size);
    }
}
