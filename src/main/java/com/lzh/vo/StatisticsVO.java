package com.lzh.vo;

import java.util.List;

public class StatisticsVO {
    private List<NameValue> locationDistribution = new java.util.ArrayList<NameValue>();
    private List<NameValue> categoryDistribution = new java.util.ArrayList<NameValue>();
    private List<NameValue> typeDistribution = new java.util.ArrayList<NameValue>();
    private List<NameValue> statusDistribution = new java.util.ArrayList<NameValue>();
    private double claimCompletionRate = 0.0;
    private List<TrendValue> publishTrend = new java.util.ArrayList<TrendValue>();

    public static class NameValue {
        private String name; private long value;
        public NameValue() {}
        public NameValue(String name, long value) { this.name = name; this.value = value; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public long getValue() { return value; }
        public void setValue(long value) { this.value = value; }
    }
    public static class TrendValue {
        private String date; private long lostCount; private long foundCount;
        public TrendValue() {}
        public TrendValue(String date, long lostCount, long foundCount) { this.date = date; this.lostCount = lostCount; this.foundCount = foundCount; }
        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
        public long getLostCount() { return lostCount; }
        public void setLostCount(long lostCount) { this.lostCount = lostCount; }
        public long getFoundCount() { return foundCount; }
        public void setFoundCount(long foundCount) { this.foundCount = foundCount; }
    }

    public List<NameValue> getLocationDistribution() {
        return locationDistribution;
    }

    public void setLocationDistribution(List<NameValue> locationDistribution) {
        this.locationDistribution = locationDistribution;
    }

    public List<NameValue> getCategoryDistribution() {
        return categoryDistribution;
    }

    public void setCategoryDistribution(List<NameValue> categoryDistribution) {
        this.categoryDistribution = categoryDistribution;
    }

    public List<NameValue> getTypeDistribution() {
        return typeDistribution;
    }

    public void setTypeDistribution(List<NameValue> typeDistribution) {
        this.typeDistribution = typeDistribution;
    }

    public List<NameValue> getStatusDistribution() {
        return statusDistribution;
    }

    public void setStatusDistribution(List<NameValue> statusDistribution) {
        this.statusDistribution = statusDistribution;
    }

    public double getClaimCompletionRate() {
        return claimCompletionRate;
    }

    public void setClaimCompletionRate(double claimCompletionRate) {
        this.claimCompletionRate = claimCompletionRate;
    }

    public List<TrendValue> getPublishTrend() {
        return publishTrend;
    }

    public void setPublishTrend(List<TrendValue> publishTrend) {
        this.publishTrend = publishTrend;
    }
}
