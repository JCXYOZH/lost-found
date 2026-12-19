package com.lzh.config;

import java.nio.file.Path;
import java.nio.file.Paths;

public class AppConfig {
    private final String dbUrl;
    private final String dbUser;
    private final String dbPassword;
    private final int dbPoolSize;
    private final Path uploadRoot;
    private final String aiBaseUrl;
    private final String aiApiKey;
    private final String aiModel;
    private final int aiTimeoutSeconds;
    private final int aiRetryCount;
    private final String initialAdminUsername;
    private final boolean aiDisableThinking;

    public AppConfig(String dbUrl, String dbUser, String dbPassword, int dbPoolSize, Path uploadRoot,
                     String aiBaseUrl, String aiApiKey, String aiModel, int aiTimeoutSeconds, int aiRetryCount,
                     String initialAdminUsername) {
        this(dbUrl, dbUser, dbPassword, dbPoolSize, uploadRoot, aiBaseUrl, aiApiKey, aiModel,
                aiTimeoutSeconds, aiRetryCount, initialAdminUsername, true);
    }

    public AppConfig(String dbUrl, String dbUser, String dbPassword, int dbPoolSize, Path uploadRoot,
                     String aiBaseUrl, String aiApiKey, String aiModel, int aiTimeoutSeconds, int aiRetryCount,
                     String initialAdminUsername, boolean aiDisableThinking) {
        this.dbUrl = dbUrl;
        this.dbUser = dbUser;
        this.dbPassword = dbPassword;
        this.dbPoolSize = dbPoolSize;
        this.uploadRoot = uploadRoot;
        this.aiBaseUrl = aiBaseUrl;
        this.aiApiKey = aiApiKey;
        this.aiModel = aiModel;
        this.aiTimeoutSeconds = aiTimeoutSeconds;
        this.aiRetryCount = aiRetryCount;
        this.initialAdminUsername = initialAdminUsername;
        this.aiDisableThinking = aiDisableThinking;
    }

    public static AppConfig fromEnvironment() {
        int poolSize = intValue("LOST_FOUND_DB_POOL_SIZE", "lostfound.db.poolSize", 20);
        int timeout = intValue("LOST_FOUND_AI_TIMEOUT_SECONDS", "lostfound.ai.timeoutSeconds", 5);
        int retry = intValue("LOST_FOUND_AI_RETRY_COUNT", "lostfound.ai.retryCount", 1);
        String upload = value("LOST_FOUND_UPLOAD_DIR", "lostfound.upload.dir", "/data/lost-found/uploads");
        return new AppConfig(
                value("LOST_FOUND_DB_URL", "lostfound.db.url", null),
                value("LOST_FOUND_DB_USER", "lostfound.db.user", null),
                value("LOST_FOUND_DB_PASSWORD", "lostfound.db.password", null),
                poolSize,
                Paths.get(upload).toAbsolutePath().normalize(),
                value("LOST_FOUND_AI_BASE_URL", "lostfound.ai.baseUrl", null),
                value("LOST_FOUND_AI_API_KEY", "lostfound.ai.apiKey", null),
                value("LOST_FOUND_AI_MODEL", "lostfound.ai.model", "local-model"),
                timeout,
                retry,
                value("LOST_FOUND_ADMIN_USERNAME", "lostfound.admin.username", "admin"),
                Boolean.parseBoolean(value("LOST_FOUND_AI_DISABLE_THINKING", "lostfound.ai.disableThinking", "true"))
        );
    }

    public static String value(String env, String property, String defaultValue) {
        String value = System.getProperty(property);
        if (value == null || value.trim().isEmpty()) {
            value = System.getenv(env);
        }
        return value == null || value.trim().isEmpty() ? defaultValue : value.trim();
    }

    private static int intValue(String env, String property, int defaultValue) {
        String raw = value(env, property, String.valueOf(defaultValue));
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    public void validateDatabase() {
        if (dbUrl == null || dbUser == null || dbPassword == null) {
            throw new IllegalStateException("缺少数据库配置，请设置 LOST_FOUND_DB_URL、LOST_FOUND_DB_USER、LOST_FOUND_DB_PASSWORD");
        }
    }

    public String getDbUrl() { return dbUrl; }
    public String getDbUser() { return dbUser; }
    public String getDbPassword() { return dbPassword; }
    public int getDbPoolSize() { return dbPoolSize; }
    public Path getUploadRoot() { return uploadRoot; }
    public String getAiBaseUrl() { return aiBaseUrl; }
    public String getAiApiKey() { return aiApiKey; }
    public String getAiModel() { return aiModel; }
    public int getAiTimeoutSeconds() { return aiTimeoutSeconds; }
    public int getAiRetryCount() { return aiRetryCount; }
    public String getInitialAdminUsername() { return initialAdminUsername; }
    public boolean isAiDisableThinking() { return aiDisableThinking; }
    public boolean isAiConfigured() { return aiBaseUrl != null && aiApiKey != null; }
}
