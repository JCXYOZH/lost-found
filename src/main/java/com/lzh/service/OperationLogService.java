package com.lzh.service;

import com.lzh.common.JsonUtil;
import com.lzh.common.PageResult;
import com.lzh.common.TransactionManager;
import com.lzh.dao.OperationLogDao;
import com.lzh.model.OperationLog;

import java.sql.Connection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class OperationLogService {
    private final TransactionManager tx;
    private final OperationLogDao dao = new OperationLogDao();

    public OperationLogService(TransactionManager tx) { this.tx = tx; }

    public void record(Connection connection, Long userId, String operationType, String targetType, Long targetId,
                       String requestUri, String ipAddress, String result, Map<String, ?> detail) {
        try {
            OperationLog log = new OperationLog();
            log.setUserId(userId); log.setOperationType(operationType); log.setTargetType(targetType); log.setTargetId(targetId);
            log.setRequestUri(truncate(requestUri, 255)); log.setIpAddress(truncate(ipAddress, 45)); log.setResult(result);
            log.setDetail(detail == null ? null : JsonUtil.toJson(detail));
            dao.insert(connection, log);
        } catch (Exception ex) {
            throw new IllegalStateException("操作日志写入失败", ex);
        }
    }

    public void recordStandalone(Long userId, String operationType, String targetType, Long targetId,
                                 String requestUri, String ipAddress, String result, Map<String, ?> detail) {
        tx.transaction(connection -> {
            record(connection, userId, operationType, targetType, targetId, requestUri, ipAddress, result, detail);
            return null;
        });
    }

    public PageResult<OperationLog> list(int page, int pageSize) {
        int safePage = Math.max(1, page); int safeSize = Math.max(1, Math.min(50, pageSize));
        return tx.read(connection -> {
            long total = dao.count(connection);
            List<OperationLog> items = dao.list(connection, (safePage - 1) * safeSize, safeSize);
            return new PageResult<>(items, safePage, safeSize, total);
        });
    }

    public static Map<String, Object> detail(Object... pairs) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i + 1 < pairs.length; i += 2) map.put(String.valueOf(pairs[i]), pairs[i + 1]);
        return map;
    }

    private String truncate(String value, int max) { return value == null || value.length() <= max ? value : value.substring(0, max); }
}
