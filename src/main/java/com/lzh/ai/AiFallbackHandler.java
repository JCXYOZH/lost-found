package com.lzh.ai;

import com.lzh.dto.ClaimDTO;
import com.lzh.dto.ItemPublishDTO;
import com.lzh.vo.AiResultVO;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AiFallbackHandler {
    private static final List<String> SENSITIVE = Arrays.asList("转账", "验证码", "银行卡", "加微信", "私下交易", "代付", "辱骂", "垃圾");

    public AiResultVO completeness(ItemPublishDTO dto) {
        AiResultVO result = base("ITEM_COMPLETENESS");
        result.setModelName("rule-fallback");
        result.setDegraded(true);
        List<String> missing = new ArrayList<>();
        if (isBlank(dto.getColor())) missing.add("颜色");
        if (isBlank(dto.getBrand())) missing.add("品牌");
        if (isBlank(dto.getDescription()) || dto.getDescription().trim().length() < 15) missing.add("特征描述");
        if (dto.getEventTime() == null) missing.add("物品时间");
        if (dto.getLocationId() == null) missing.add("地点");
        result.setMissingFields(missing);
        result.setKeywords(extractKeywords(dto.getTitle() + " " + dto.getDescription()));
        return result;
    }

    public AiResultVO commentRisk(String content) {
        AiResultVO result = base("COMMENT_RISK");
        result.setModelName("rule-fallback");
        result.setDegraded(true);
        List<String> words = new ArrayList<>();
        if (content != null) {
            for (String word : SENSITIVE) {
                if (content.contains(word)) words.add(word);
            }
        }
        result.setSensitiveWords(words);
        result.setRiskLevel(words.isEmpty() ? "low" : (words.size() >= 2 ? "high" : "medium"));
        result.setRiskReason(words.isEmpty() ? "规则检测未发现明显风险词" : "规则检测命中：" + String.join("、", words));
        return result;
    }

    public AiResultVO claimRisk(ClaimDTO dto, String itemText) {
        AiResultVO result = base("CLAIM_RISK");
        result.setModelName("rule-fallback");
        result.setDegraded(true);
        String claimText = dto.getClaimReason() + " " + dto.getProofText();
        Set<String> itemKeywords = new HashSet<>(extractKeywords(itemText));
        int overlap = 0;
        for (String keyword : extractKeywords(claimText)) {
            if (itemKeywords.contains(keyword)) overlap++;
        }
        if (overlap >= 2) {
            result.setRiskLevel("low"); result.setRiskReason("认领描述与物品特征重合较多，仍需管理员核验");
        } else if (overlap >= 1) {
            result.setRiskLevel("medium"); result.setRiskReason("认领描述仅与部分物品特征一致");
        } else {
            result.setRiskLevel("high"); result.setRiskReason("未检测到认领描述与物品登记特征的有效重合");
        }
        return result;
    }

    private AiResultVO base(String scenario) {
        AiResultVO result = new AiResultVO();
        result.setScenario(scenario);
        result.setMatchScore(BigDecimal.ZERO);
        return result;
    }

    public List<String> extractKeywords(String text) {
        List<String> keywords = new ArrayList<>();
        if (text == null) return keywords;
        String normalized = text.replaceAll("[^\\p{IsHan}A-Za-z0-9]+", " ").trim();
        if (normalized.isEmpty()) return keywords;
        String[] words = normalized.split("\\s+");
        if (words.length == 1 && normalized.length() > 2) {
            for (int size = 2; size <= 4; size++) {
                for (int i = 0; i + size <= normalized.length() && keywords.size() < 20; i++) {
                    String token = normalized.substring(i, i + size);
                    if (!keywords.contains(token)) keywords.add(token);
                }
            }
        } else {
            for (String word : words) {
                if (word.length() >= 2 && !keywords.contains(word) && keywords.size() < 20) keywords.add(word);
            }
        }
        return keywords;
    }

    private boolean isBlank(String value) { return value == null || value.trim().isEmpty(); }
}
