package com.lzh.service;

import com.lzh.common.ServiceException;
import com.lzh.common.TransactionManager;
import com.lzh.common.ValidationUtil;
import com.lzh.dao.CategoryDao;
import com.lzh.dao.LocationDao;
import com.lzh.model.CampusLocation;
import com.lzh.model.Category;

import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

public class ReferenceDataService {
    private final TransactionManager tx;
    private final CategoryDao categoryDao = new CategoryDao();
    private final LocationDao locationDao = new LocationDao();

    public ReferenceDataService(TransactionManager tx) { this.tx = tx; }
    public List<Category> categories(boolean activeOnly) { return tx.read(c -> categoryDao.list(c, activeOnly)); }
    public List<CampusLocation> locations(boolean activeOnly) { return tx.read(c -> locationDao.list(c, activeOnly)); }

    public long saveCategory(Long id, String name, String description, String status, int sortNo) {
        Category category = new Category();
        category.setId(id); category.setName(ValidationUtil.required(name, "分类名称", 80));
        category.setDescription(ValidationUtil.optional(description, 255, "分类说明"));
        category.setStatus(normalizeStatus(status)); category.setSortNo(Math.max(0, sortNo));
        try {
            return tx.transaction(c -> {
                if (id == null) return categoryDao.insert(c, category);
                if (categoryDao.update(c, category) == 0) throw new ServiceException(404, "NOT_FOUND", "分类不存在");
                return id;
            });
        } catch (RuntimeException ex) {
            if (hasConstraintCause(ex)) throw new ServiceException(409, "DUPLICATE", "分类名称已存在");
            throw ex;
        }
    }

    public void updateCategoryStatus(long id, String status) {
        String normalized = normalizeStatus(status);
        tx.transaction(c -> { if (categoryDao.updateStatus(c, id, normalized) == 0) throw new ServiceException(404, "NOT_FOUND", "分类不存在"); return null; });
    }

    public long saveLocation(Long id, String name, String description, String status, int sortNo) {
        CampusLocation location = new CampusLocation();
        location.setId(id); location.setName(ValidationUtil.required(name, "地点名称", 100));
        location.setDescription(ValidationUtil.optional(description, 255, "地点说明"));
        location.setStatus(normalizeStatus(status)); location.setSortNo(Math.max(0, sortNo));
        try {
            return tx.transaction(c -> {
                if (id == null) return locationDao.insert(c, location);
                if (locationDao.update(c, location) == 0) throw new ServiceException(404, "NOT_FOUND", "地点不存在");
                return id;
            });
        } catch (RuntimeException ex) {
            if (hasConstraintCause(ex)) throw new ServiceException(409, "DUPLICATE", "地点名称已存在");
            throw ex;
        }
    }

    public void updateLocationStatus(long id, String status) {
        String normalized = normalizeStatus(status);
        tx.transaction(c -> { if (locationDao.updateStatus(c, id, normalized) == 0) throw new ServiceException(404, "NOT_FOUND", "地点不存在"); return null; });
    }

    private String normalizeStatus(String value) {
        String status = value == null ? "active" : value.trim().toLowerCase();
        if (!"active".equals(status) && !"disabled".equals(status)) throw new ServiceException(400, "VALIDATION_ERROR", "状态只能是 active 或 disabled");
        return status;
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
