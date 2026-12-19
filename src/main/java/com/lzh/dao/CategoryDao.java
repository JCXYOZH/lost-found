package com.lzh.dao;

import com.lzh.model.Category;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class CategoryDao extends BaseDao {
    public List<Category> list(Connection connection, boolean activeOnly) throws SQLException {
        String sql = "SELECT id,name,description,status,sort_no,created_at,updated_at FROM category" + (activeOnly ? " WHERE status='active'" : "") + " ORDER BY sort_no,id";
        return query(connection, sql, this::map);
    }
    public Category findById(Connection connection, long id) throws SQLException {
        return queryOne(connection, "SELECT id,name,description,status,sort_no,created_at,updated_at FROM category WHERE id=?", this::map, id);
    }
    public boolean existsActive(Connection connection, long id) throws SQLException {
        Category category = findById(connection, id);
        return category != null && "active".equals(category.getStatus());
    }
    public long insert(Connection connection, Category category) throws SQLException {
        return insert(connection, "INSERT INTO category(name,description,status,sort_no) VALUES(?,?,?,?)", category.getName(), category.getDescription(), category.getStatus(), category.getSortNo());
    }
    public int update(Connection connection, Category category) throws SQLException {
        return update(connection, "UPDATE category SET name=?,description=?,status=?,sort_no=? WHERE id=?", category.getName(), category.getDescription(), category.getStatus(), category.getSortNo(), category.getId());
    }
    public int updateStatus(Connection connection, long id, String status) throws SQLException {
        return update(connection, "UPDATE category SET status=? WHERE id=?", status, id);
    }
    private Category map(ResultSet rs) throws SQLException {
        Category value = new Category();
        value.setId(rs.getLong("id")); value.setName(rs.getString("name")); value.setDescription(rs.getString("description"));
        value.setStatus(rs.getString("status")); value.setSortNo(rs.getInt("sort_no"));
        value.setCreatedAt(dateTime(rs,"created_at")); value.setUpdatedAt(dateTime(rs,"updated_at")); return value;
    }
}
