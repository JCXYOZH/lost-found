package com.lzh.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class BrowseHistoryDao extends BaseDao {
    public void record(Connection connection, long userId, long itemId) throws SQLException {
        update(connection, "INSERT INTO user_browse_history(user_id,item_id,view_count,last_viewed_at) VALUES(?,?,1,NOW(3)) ON DUPLICATE KEY UPDATE view_count=view_count+1,last_viewed_at=NOW(3)", userId, itemId);
    }
    public List<Long> recentViewedItemIds(Connection connection, long userId, int limit) throws SQLException {
        return query(connection, "SELECT item_id FROM user_browse_history WHERE user_id=? ORDER BY last_viewed_at DESC LIMIT ?", rs -> rs.getLong(1), userId, limit);
    }
    public long countByUser(Connection connection, long userId) throws SQLException {
        Long count = queryOne(connection, "SELECT COUNT(*) FROM user_browse_history WHERE user_id=?", rs -> rs.getLong(1), userId);
        return count == null ? 0 : count;
    }
}
