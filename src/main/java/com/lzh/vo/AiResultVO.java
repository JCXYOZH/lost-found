package com.lzh.vo;

import java.util.List;

import java.math.BigDecimal;

public class AiResultVO {
    private String scenario;
    private String categorySuggestion;
    private Long categoryId;
    private List<String> keywords = new java.util.ArrayList<String>();
    private BigDecimal matchScore;
    private String matchReason;
    private String riskLevel;
    private String riskReason;
    private List<String> missingFields = new java.util.ArrayList<String>();
    private List<String> sensitiveWords = new java.util.ArrayList<String>();
    private List<Long> recommendedItemIds = new java.util.ArrayList<Long>();
    private boolean degraded = false;
    private String modelName;
    private String rawJson;

    public String getScenario() {
        return scenario;
    }

    public void setScenario(String scenario) {
        this.scenario = scenario;
    }

    public String getCategorySuggestion() {
        return categorySuggestion;
    }

    public void setCategorySuggestion(String categorySuggestion) {
        this.categorySuggestion = categorySuggestion;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public List<String> getKeywords() {
        return keywords;
    }

    public void setKeywords(List<String> keywords) {
        this.keywords = keywords;
    }

    public BigDecimal getMatchScore() {
        return matchScore;
    }

    public void setMatchScore(BigDecimal matchScore) {
        this.matchScore = matchScore;
    }

    public String getMatchReason() {
        return matchReason;
    }

    public void setMatchReason(String matchReason) {
        this.matchReason = matchReason;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getRiskReason() {
        return riskReason;
    }

    public void setRiskReason(String riskReason) {
        this.riskReason = riskReason;
    }

    public List<String> getMissingFields() {
        return missingFields;
    }

    public void setMissingFields(List<String> missingFields) {
        this.missingFields = missingFields;
    }

    public List<String> getSensitiveWords() {
        return sensitiveWords;
    }

    public void setSensitiveWords(List<String> sensitiveWords) {
        this.sensitiveWords = sensitiveWords;
    }

    public List<Long> getRecommendedItemIds() {
        return recommendedItemIds;
    }

    public void setRecommendedItemIds(List<Long> recommendedItemIds) {
        this.recommendedItemIds = recommendedItemIds;
    }

    public boolean getDegraded() {
        return degraded;
    }

    public void setDegraded(boolean degraded) {
        this.degraded = degraded;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public String getRawJson() {
        return rawJson;
    }

    public void setRawJson(String rawJson) {
        this.rawJson = rawJson;
    }
}
