package com.lzh.ai;

public class AiClientResponse {
    private final boolean success;
    private final String content;
    private final String errorMessage;
    private final long durationMs;
    private final String modelName;

    public AiClientResponse(boolean success, String content, String errorMessage, long durationMs, String modelName) {
        this.success = success;
        this.content = content;
        this.errorMessage = errorMessage;
        this.durationMs = durationMs;
        this.modelName = modelName;
    }

    public static AiClientResponse success(String content, long durationMs, String modelName) {
        return new AiClientResponse(true, content, null, durationMs, modelName);
    }

    public static AiClientResponse failure(String errorMessage, long durationMs, String modelName) {
        return new AiClientResponse(false, null, errorMessage, durationMs, modelName);
    }

    public boolean isSuccess() { return success; }
    public String getContent() { return content; }
    public String getErrorMessage() { return errorMessage; }
    public long getDurationMs() { return durationMs; }
    public String getModelName() { return modelName; }
}
