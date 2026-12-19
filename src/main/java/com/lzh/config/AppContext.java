package com.lzh.config;

import com.lzh.service.*;
import org.apache.tomcat.jdbc.pool.DataSource;
import org.apache.tomcat.jdbc.pool.PoolProperties;

import javax.servlet.ServletContext;
import java.sql.Connection;
import java.sql.SQLException;

public class AppContext {
    public static final String ATTRIBUTE = AppContext.class.getName();
    private final AppConfig config;
    private final DataSource dataSource;
    private final UserService userService;
    private final OperationLogService operationLogService;
    private final ItemService itemService;
    private final CommentService commentService;
    private final ClaimService claimService;
    private final RuleMatchService ruleMatchService;
    private final MatchService matchService;
    private final ReviewService reviewService;
    private final AiService aiService;
    private final StatisticsService statisticsService;
    private final ReferenceDataService referenceDataService;
    private final NoticeService noticeService;
    private final ReportService reportService;

    public AppContext(AppConfig config, DataSource dataSource, UserService userService,
                      OperationLogService operationLogService, ItemService itemService,
                      CommentService commentService, ClaimService claimService,
                      RuleMatchService ruleMatchService, MatchService matchService,
                      ReviewService reviewService, AiService aiService,
                      StatisticsService statisticsService, ReferenceDataService referenceDataService,
                      NoticeService noticeService, ReportService reportService) {
        this.config = config;
        this.dataSource = dataSource;
        this.userService = userService;
        this.operationLogService = operationLogService;
        this.itemService = itemService;
        this.commentService = commentService;
        this.claimService = claimService;
        this.ruleMatchService = ruleMatchService;
        this.matchService = matchService;
        this.reviewService = reviewService;
        this.aiService = aiService;
        this.statisticsService = statisticsService;
        this.referenceDataService = referenceDataService;
        this.noticeService = noticeService;
        this.reportService = reportService;
    }

    public static DataSource createDataSource(AppConfig config) {
        config.validateDatabase();
        PoolProperties properties = new PoolProperties();
        properties.setUrl(config.getDbUrl());
        properties.setUsername(config.getDbUser());
        properties.setPassword(config.getDbPassword());
        properties.setDriverClassName("com.mysql.cj.jdbc.Driver");
        properties.setValidationQuery("SELECT 1");
        properties.setTestOnBorrow(true);
        properties.setTestWhileIdle(true);
        properties.setTimeBetweenEvictionRunsMillis(30000);
        properties.setMinEvictableIdleTimeMillis(60000);
        properties.setMaxActive(config.getDbPoolSize());
        properties.setMaxIdle(Math.max(2, config.getDbPoolSize() / 2));
        properties.setMinIdle(2);
        properties.setInitialSize(0);
        properties.setRemoveAbandoned(true);
        properties.setRemoveAbandonedTimeout(60);
        properties.setConnectionProperties("useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true");
        DataSource dataSource = new DataSource();
        dataSource.setPoolProperties(properties);
        return dataSource;
    }

    public void verifyDatabase() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            if (!connection.isValid(3)) {
                throw new SQLException("数据库连接无效");
            }
        }
    }

    public static AppContext from(ServletContext context) {
        Object value = context.getAttribute(ATTRIBUTE);
        if (!(value instanceof AppContext)) {
            throw new IllegalStateException("应用上下文尚未初始化");
        }
        return (AppContext) value;
    }

    public void close() {
        dataSource.close();
    }

    public AppConfig getConfig() { return config; }
    public DataSource getDataSource() { return dataSource; }
    public UserService getUserService() { return userService; }
    public OperationLogService getOperationLogService() { return operationLogService; }
    public ItemService getItemService() { return itemService; }
    public CommentService getCommentService() { return commentService; }
    public ClaimService getClaimService() { return claimService; }
    public RuleMatchService getRuleMatchService() { return ruleMatchService; }
    public MatchService getMatchService() { return matchService; }
    public ReviewService getReviewService() { return reviewService; }
    public AiService getAiService() { return aiService; }
    public StatisticsService getStatisticsService() { return statisticsService; }
    public ReferenceDataService getReferenceDataService() { return referenceDataService; }
    public NoticeService getNoticeService() { return noticeService; }
    public ReportService getReportService() { return reportService; }
}
