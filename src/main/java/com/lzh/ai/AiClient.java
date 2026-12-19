package com.lzh.ai;

public interface AiClient {
    AiClientResponse chat(String scenario, String systemPrompt, String userPrompt);
    String getModelName();
}
