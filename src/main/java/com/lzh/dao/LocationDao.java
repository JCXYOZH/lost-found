package com.lzh.dao;

import com.lzh.model.CampusLocation;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class LocationDao extends BaseDao {
    public List<CampusLocation> list(Connection connection, boolean activeOnly) throws SQLException {
        String sql = "SELECT id,name,description,status,sort_no,created_at,updated_at FROM campus_location" + (activeOnly ? " WHERE status='active'" : "") + " ORDER BY sort_no,id";
        return query(connection, sql, this::map);
    }
    public CampusLocation findById(Connection connection, long id) throws SQLException {
        return queryOne(connection, "SELECT id,name,description,status,sort_no,created_at,updated_at FROM campus_location WHERE id=?", this::map, id);
    }
    public boolean existsActive(Connection connection, long id) throws SQLException {
        CampusLocation location = findById(connection, id);
        return location != null && "active".equals(location.getStatus());
    }
    public long insert(Connection connection, CampusLocation location) throws SQLException {
        return insert(connection, "INSERT INTO campus_location(name,description,status,sort_no) VALUES(?,?,?,?)", location.getName(), location.getDescription(), location.getStatus(), location.getSortNo());
    }
    public int update(Connection connection, CampusLocation location) throws SQLException {
        return update(connection, "UPDATE campus_location SET name=?,description=?,status=?,sort_no=? WHERE id=?", location.getName(), location.getDescription(), location.getStatus(), location.getSortNo(), location.getId());
    }
    public int updateStatus(Connection connection, long id, String status) throws SQLException {
        return update(connection, "UPDATE campus_location SET status=? WHERE id=?", status, id);
    }
    private CampusLocation map(ResultSet rs) throws SQLException {
        CampusLocation value = new CampusLocation();
        value.setId(rs.getLong("id")); value.setName(rs.getString("name")); value.setDescription(rs.getString("description"));
        value.setStatus(rs.getString("status")); value.setSortNo(rs.getInt("sort_no"));
        value.setCreatedAt(dateTime(rs,"created_at")); value.setUpdatedAt(dateTime(rs,"updated_at")); return value;
    }
}
