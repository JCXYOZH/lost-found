package com.lzh.vo;

public class ClaimRiskVO {
    private Long claimId;
    private String riskLevel;
    private String riskReason;
    private boolean degraded = false;

    public ClaimRiskVO() {
    }

    public ClaimRiskVO(Long claimId, String riskLevel, String riskReason, boolean degraded) {
        this.claimId = claimId; this.riskLevel = riskLevel; this.riskReason = riskReason; this.degraded = degraded;
    }

    public Long getClaimId() {
        return claimId;
    }

    public void setClaimId(Long claimId) {
        this.claimId = claimId;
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

    public boolean getDegraded() {
        return degraded;
    }

    public void setDegraded(boolean degraded) {
        this.degraded = degraded;
    }
}
