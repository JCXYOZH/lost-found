package com.lzh.dao;

import com.lzh.model.User;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class UserDao extends BaseDao {
    private static final String COLUMNS = "id, username, password_hash, nickname, email, phone, avatar_path, role, status, must_change_password, last_login_time, created_at, updated_at";

    public User findById(Connection connection, long id) throws SQLException {
        return queryOne(connection, "SELECT " + COLUMNS + " FROM sys_user WHERE id=?", this::map, id);
    }

    public User findByUsername(Connection connection, String username) throws SQLException {
        return queryOne(connection, "SELECT " + COLUMNS + " FROM sys_user WHERE username=?", this::map, username);
    }

    public long insert(Connection connection, User user) throws SQLException {
        return insert(connection, "INSERT INTO sys_user(username,password_hash,nickname,email,phone,avatar_path,role,status,must_change_password) VALUES(?,?,?,?,?,?,?,?,?)",
                user.getUsername(), user.getPasswordHash(), user.getNickname(), user.getEmail(), user.getPhone(),
                user.getAvatarPath(), user.getRole(), user.getStatus(), Boolean.TRUE.equals(user.getMustChangePassword()) ? 1 : 0);
    }

    public int updateProfile(Connection connection, long userId, String nickname, String email, String phone, String avatarPath) throws SQLException {
        return update(connection, "UPDATE sys_user SET nickname=?, email=?, phone=?, avatar_path=? WHERE id=?",
                nickname, email, phone, avatarPath, userId);
    }

    public int updatePassword(Connection connection, long userId, String passwordHash, boolean mustChangePassword) throws SQLException {
        return update(connection, "UPDATE sys_user SET password_hash=?, must_change_password=? WHERE id=?",
                passwordHash, mustChangePassword ? 1 : 0, userId);
    }

    public int updateLoginTime(Connection connection, long userId) throws SQLException {
        return update(connection, "UPDATE sys_user SET last_login_time=NOW(3) WHERE id=?", userId);
    }

    public int updateStatus(Connection connection, long userId, String status) throws SQLException {
        return update(connection, "UPDATE sys_user SET status=? WHERE id=?", status, userId);
    }

    public int resetPassword(Connection connection, long userId, String passwordHash) throws SQLException {
        return update(connection, "UPDATE sys_user SET password_hash=?, must_change_password=1 WHERE id=?", passwordHash, userId);
    }

    public long countAdmins(Connection connection) throws SQLException {
        Long count = queryOne(connection, "SELECT COUNT(*) FROM sys_user WHERE role='admin'", rs -> rs.getLong(1));
        return count == null ? 0 : count;
    }

    public long count(Connection connection, String keyword, String status) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM sys_user WHERE 1=1");
        java.util.List<Object> args = new java.util.ArrayList<>();
        appendFilters(sql, args, keyword, status);
        Long count = queryOne(connection, sql.toString(), rs -> rs.getLong(1), args.toArray());
        return count == null ? 0 : count;
    }

    public List<User> list(Connection connection, String keyword, String status, int offset, int size) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT " + COLUMNS + " FROM sys_user WHERE 1=1");
        java.util.List<Object> args = new java.util.ArrayList<>();
        appendFilters(sql, args, keyword, status);
        sql.append(" ORDER BY created_at DESC LIMIT ?, ?");
        args.add(offset);
        args.add(size);
        return query(connection, sql.toString(), this::map, args.toArray());
    }

    private void appendFilters(StringBuilder sql, List<Object> args, String keyword, String status) {
        if (status != null && !status.isEmpty()) {
            sql.append(" AND status=?");
            args.add(status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (username LIKE ? OR nickname LIKE ? OR email LIKE ? OR phone LIKE ?)");
            String like = "%" + keyword + "%";
            args.add(like); args.add(like); args.add(like); args.add(like);
        }
    }

    private User map(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setNickname(rs.getString("nickname"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setAvatarPath(rs.getString("avatar_path"));
        user.setRole(rs.getString("role"));
        user.setStatus(rs.getString("status"));
        user.setMustChangePassword(rs.getBoolean("must_change_password"));
        user.setLastLoginTime(dateTime(rs, "last_login_time"));
        user.setCreatedAt(dateTime(rs, "created_at"));
        user.setUpdatedAt(dateTime(rs, "updated_at"));
        return user;
    }
}
