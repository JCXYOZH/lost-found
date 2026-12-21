package com.lzh.common;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class TransactionManager {
    private static final Logger LOGGER = Logger.getLogger(TransactionManager.class.getName());
    private final DataSource dataSource;

    public TransactionManager(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public DataSource getDataSource() {
        return dataSource;
    }

    public <T> T read(SqlWork<T> work) {
        try (Connection connection = dataSource.getConnection()) {
            return work.apply(connection);
        } catch (ServiceException ex) {
            throw ex;
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "数据库读取失败", ex);
            throw new ServiceException(500, "DATABASE_ERROR", "服务暂时不可用，请稍后重试", ex);
        } catch (RuntimeException ex) {
            throw ex;
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "数据库读取处理失败", ex);
            throw new ServiceException(500, "INTERNAL_ERROR", "服务暂时不可用，请稍后重试");
        }
    }

    public <T> T transaction(SqlWork<T> work) {
        Connection connection = null;
        try {
            connection = dataSource.getConnection();
            connection.setAutoCommit(false);
            T result = work.apply(connection);
            connection.commit();
            return result;
        } catch (ServiceException ex) {
            rollbackQuietly(connection);
            throw ex;
        } catch (SQLException ex) {
            rollbackQuietly(connection);
            LOGGER.log(Level.SEVERE, "数据库事务失败", ex);
            throw new ServiceException(500, "DATABASE_ERROR", "操作失败，请稍后重试", ex);
        } catch (RuntimeException ex) {
            rollbackQuietly(connection);
            throw ex;
        } catch (Exception ex) {
            rollbackQuietly(connection);
            LOGGER.log(Level.SEVERE, "业务事务处理失败", ex);
            throw new ServiceException(500, "INTERNAL_ERROR", "操作失败，请稍后重试", ex);
        } finally {
            if (connection != null) {
                try {
                    connection.setAutoCommit(true);
                    connection.close();
                } catch (SQLException ignored) {
                    // 连接关闭失败不覆盖主业务异常。
                }
            }
        }
    }

    private void rollbackQuietly(Connection connection) {
        if (connection == null) {
            return;
        }
        try {
            connection.rollback();
        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "数据库事务回滚失败", ex);
        }
    }

    @FunctionalInterface
    public interface SqlWork<T> {
        T apply(Connection connection) throws Exception;
    }
}
