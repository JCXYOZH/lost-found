package com.lzh.dto;

public class ClaimDTO {
    private Long itemId;
    private String claimReason;
    private String proofText;

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    public String getClaimReason() {
        return claimReason;
    }

    public void setClaimReason(String claimReason) {
        this.claimReason = claimReason;
    }

    public String getProofText() {
        return proofText;
    }

    public void setProofText(String proofText) {
        this.proofText = proofText;
    }
}
