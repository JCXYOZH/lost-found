package com.lzh.service;

import com.lzh.common.Constants;
import com.lzh.common.PageResult;
import com.lzh.common.PasswordUtil;
import com.lzh.common.ServiceException;
import com.lzh.common.TransactionManager;
import com.lzh.common.ValidationUtil;
import com.lzh.dao.UserDao;
import com.lzh.dto.RegisterDTO;
import com.lzh.model.User;

import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

public class UserService {
    private final TransactionManager tx;
    private final UserDao userDao = new UserDao();
    private final OperationLogService logs;

    public UserService(TransactionManager tx, OperationLogService logs) {
        this.tx = tx;
        this.logs = logs;
    }

    public User register(RegisterDTO dto) {
        String username = dto.getUsername() == null ? null : dto.getUsername().trim().toLowerCase();
        ValidationUtil.username(username);
        ValidationUtil.password(dto.getPassword());
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new ServiceException(400, "VALIDATION_ERROR", "两次输入的密码不一致");
        }
        String nickname = ValidationUtil.required(dto.getNickname(), "昵称", 50);
        String email = ValidationUtil.optionalEmail(dto.getEmail());
        String phone = ValidationUtil.optionalPhone(dto.getPhone());
        try {
            return tx.transaction(connection -> {
                if (userDao.findByUsername(connection, username) != null) {
                    throw new ServiceException(409, "USERNAME_EXISTS", "用户名已存在");
                }
                User user = new User();
                user.setUsername(username);
                user.setPasswordHash(PasswordUtil.hash(dto.getPassword()));
                user.setNickname(nickname);
                user.setEmail(email);
                user.setPhone(phone);
                user.setRole(Constants.ROLE_USER);
                user.setStatus(Constants.USER_NORMAL);
                user.setMustChangePassword(false);
                user.setId(userDao.insert(connection, user));
                logs.record(connection, user.getId(), "REGISTER", "USER", user.getId(), "/user/register", null, "success", OperationLogService.detail("username", username));
                user.setPasswordHash(null);
                return user;
            });
        } catch (RuntimeException ex) {
            if (hasConstraintCause(ex)) {
                throw new ServiceException(409, "CONTACT_EXISTS", "邮箱或手机号已被使用");
            }
            throw ex;
        }
    }

    public User login(String username, String rawPassword, String requestUri, String ipAddress) {
        String normalized = username == null ? "" : username.trim().toLowerCase();
        try {
            return tx.transaction(connection -> {
                User user = userDao.findByUsername(connection, normalized);
                if (user == null || !PasswordUtil.matches(rawPassword, user.getPasswordHash())) {
                    throw new ServiceException(401, "LOGIN_FAILED", "用户名或密码错误");
                }
                if (!Constants.USER_NORMAL.equals(user.getStatus())) {
                    throw new ServiceException(403, "USER_DISABLED", "账号已被禁用");
                }
                userDao.updateLoginTime(connection, user.getId());
                user.setPasswordHash(null);
                logs.record(connection, user.getId(), "LOGIN", "USER", user.getId(), requestUri, ipAddress, "success", null);
                return user;
            });
        } catch (ServiceException ex) {
            logs.recordStandalone(null, "LOGIN", "USER", null, requestUri, ipAddress, "failure", OperationLogService.detail("username", normalized));
            throw ex;
        }
    }

    public User findById(long userId) {
        return tx.read(connection -> userDao.findById(connection, userId));
    }

    public User requireById(long userId) {
        User user = findById(userId);
        if (user == null) throw new ServiceException(404, "NOT_FOUND", "用户不存在");
        return user;
    }

    public User updateProfile(long actorId, String nickname, String email, String phone) {
        String validNickname = ValidationUtil.required(nickname, "昵称", 50);
        String validEmail = ValidationUtil.optionalEmail(email);
        String validPhone = ValidationUtil.optionalPhone(phone);
        try {
            return tx.transaction(connection -> {
                User current = userDao.findById(connection, actorId);
                if (current == null) throw new ServiceException(404, "NOT_FOUND", "用户不存在");
                userDao.updateProfile(connection, actorId, validNickname, validEmail, validPhone, current.getAvatarPath());
                logs.record(connection, actorId, "PROFILE_UPDATE", "USER", actorId, "/user/profile/update", null, "success", null);
                return userDao.findById(connection, actorId);
            });
        } catch (RuntimeException ex) {
            if (hasConstraintCause(ex)) throw new ServiceException(409, "CONTACT_EXISTS", "邮箱或手机号已被使用");
            throw ex;
        }
    }

    public void changePassword(long actorId, String currentPassword, String newPassword, String confirmPassword) {
        ValidationUtil.password(newPassword);
        if (!newPassword.equals(confirmPassword)) throw new ServiceException(400, "VALIDATION_ERROR", "两次输入的新密码不一致");
        tx.transaction(connection -> {
            User user = userDao.findById(connection, actorId);
            if (user == null) throw new ServiceException(404, "NOT_FOUND", "用户不存在");
            if (!PasswordUtil.matches(currentPassword, user.getPasswordHash())) throw new ServiceException(400, "PASSWORD_INCORRECT", "当前密码不正确");
            userDao.updatePassword(connection, actorId, PasswordUtil.hash(newPassword), false);
            logs.record(connection, actorId, "PASSWORD_CHANGE", "USER", actorId, "/user/password/update", null, "success", null);
            return null;
        });
    }

    public void changeStatus(long adminId, long targetUserId, String status) {
        String normalized = status == null ? "" : status.trim().toLowerCase();
        if (!Constants.USER_NORMAL.equals(normalized) && !Constants.USER_DISABLED.equals(normalized)) {
            throw new ServiceException(400, "VALIDATION_ERROR", "用户状态不正确");
        }
        if (adminId == targetUserId && Constants.USER_DISABLED.equals(normalized)) {
            throw new ServiceException(400, "INVALID_OPERATION", "不能禁用当前管理员账号");
        }
        tx.transaction(connection -> {
            User target = userDao.findById(connection, targetUserId);
            if (target == null) throw new ServiceException(404, "NOT_FOUND", "用户不存在");
            userDao.updateStatus(connection, targetUserId, normalized);
            logs.record(connection, adminId, "USER_STATUS", "USER", targetUserId, "/admin/user/status", null, "success", OperationLogService.detail("status", normalized));
            return null;
        });
    }

    public String resetPassword(long adminId, long targetUserId) {
        String temporaryPassword = PasswordUtil.randomPassword(18);
        tx.transaction(connection -> {
            User target = userDao.findById(connection, targetUserId);
            if (target == null) throw new ServiceException(404, "NOT_FOUND", "用户不存在");
            userDao.resetPassword(connection, targetUserId, PasswordUtil.hash(temporaryPassword));
            logs.record(connection, adminId, "USER_PASSWORD_RESET", "USER", targetUserId, "/admin/user/reset", null, "success", null);
            return null;
        });
        return temporaryPassword;
    }

    public PageResult<User> list(String keyword, String status, int page, int pageSize) {
        int p = Math.max(1, page); int s = Math.max(1, Math.min(50, pageSize));
        String safeKeyword = ValidationUtil.optional(keyword, 50, "关键词");
        return tx.read(connection -> {
            long total = userDao.count(connection, safeKeyword, status);
            List<User> users = userDao.list(connection, safeKeyword, status, (p - 1) * s, s);
            for (User user : users) user.setPasswordHash(null);
            return new PageResult<>(users, p, s, total);
        });
    }

    public boolean isNormal(long userId) {
        return tx.read(connection -> {
            User user = userDao.findById(connection, userId);
            return user != null && Constants.USER_NORMAL.equals(user.getStatus());
        });
    }

    public boolean mustChangePassword(long userId) {
        return tx.read(connection -> {
            User user = userDao.findById(connection, userId);
            return user != null && Boolean.TRUE.equals(user.getMustChangePassword());
        });
    }

    private boolean hasConstraintCause(Throwable ex) {
        Throwable current = ex;
        while (current != null) {
            if (current instanceof SQLIntegrityConstraintViolationException) return true;
            if (current instanceof ServiceException) return false;
            current = current.getCause();
        }
        return false;
    }
}
