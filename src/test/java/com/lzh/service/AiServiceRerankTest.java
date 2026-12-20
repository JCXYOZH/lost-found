package com.lzh.service;

import com.lzh.model.Item;
import com.lzh.model.MatchRecord;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AiServiceRerankTest {
    @Test void matchesRecommendedItemIdsAboveLongCacheRange() {
        Long partnerItemId = Long.valueOf(200L);
        Long recommendedItemId = Long.valueOf(200L);
        assertNotSame(partnerItemId, recommendedItemId, "ID 超过 Long 缓存区间时必须是不同对象，才能复现引用比较缺陷");
        Item partner = new Item();
        partner.setId(partnerItemId);
        MatchRecord record = new MatchRecord();
        record.setId(501L);
        Map<Long, Item> partnerItems = new HashMap<>();
        partnerItems.put(501L, partner);
        List<Long> ordered = new ArrayList<>();

        assertSame(record, AiService.findRecommendedMatch(Collections.singletonList(record), partnerItems, recommendedItemId, ordered));
        assertNull(AiService.findRecommendedMatch(Collections.singletonList(record), partnerItems, Long.valueOf(201L), ordered), "不匹配的推荐 ID 不应命中");
        ordered.add(501L);
        assertNull(AiService.findRecommendedMatch(Collections.singletonList(record), partnerItems, recommendedItemId, ordered), "已加入排序的记录不应重复命中");
    }
}