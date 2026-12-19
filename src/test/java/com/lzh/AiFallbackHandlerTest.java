package com.lzh;

import com.lzh.ai.AiFallbackHandler;
import com.lzh.dto.ClaimDTO;
import com.lzh.dto.ItemPublishDTO;
import com.lzh.vo.AiResultVO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AiFallbackHandlerTest {
    @Test void completenessFindsMissingAndKeywords(){ItemPublishDTO dto=new ItemPublishDTO();dto.setTitle("黑色蓝牙耳机");dto.setDescription("图书馆三楼捡到的");AiFallbackHandler h=new AiFallbackHandler();AiResultVO r=h.completeness(dto);assertTrue(r.getDegraded());assertTrue(r.getMissingFields().contains("颜色"));assertTrue(r.getMissingFields().contains("品牌"));assertFalse(r.getKeywords().isEmpty());}
    @Test void detectSensitiveComment(){AiResultVO r=new AiFallbackHandler().commentRisk("请先转账并加微信");assertNotEquals("low",r.getRiskLevel());assertTrue(r.getSensitiveWords().contains("转账"));}
    @Test void claimRiskChangesWithOverlap(){AiFallbackHandler h=new AiFallbackHandler();ClaimDTO dto=new ClaimDTO();dto.setClaimReason("黑色蓝牙耳机");dto.setProofText("测试牌");AiResultVO r=h.claimRisk(dto,"黑色蓝牙耳机 测试牌");assertEquals("low",r.getRiskLevel());}
}
