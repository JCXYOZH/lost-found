package com.lzh;

import com.lzh.ai.AiFallbackHandler;
import com.lzh.dto.ClaimDTO;
import com.lzh.dto.ItemPublishDTO;
import com.lzh.vo.AiResultVO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AiFallbackHandlerTest {
    @Test void completenessFindsMissingAndKeywords(){ItemPublishDTO dto=new ItemPublishDTO();dto.setTitle("黑色蓝牙耳机");dto.setDescription("图书馆三楼捡到的");AiFallbackHandler h=new AiFallbackHandler();AiResultVO r=h.completeness(dto);assertTrue(r.getDegraded());assertTrue(r.getMissingFields().contains("颜色"));assertTrue(r.getMissingFields().contains("品牌"));assertFalse(r.getKeywords().isEmpty());}
    @Test void completenessReturnsConciseKeywordsAndColorBrand(){ItemPublishDTO dto=new ItemPublishDTO();dto.setTitle("黑色蓝牙耳机");dto.setDescription("今天下午在图书馆三楼靠窗座位丢失黑色蓝牙耳机，带充电盒，盒上有蓝色贴纸，右耳有轻微划痕。");dto.setEventTime(java.time.LocalDateTime.now());dto.setLocationId(2L);dto.setColor("黑色");dto.setBrand("索尼");AiResultVO r=new AiFallbackHandler().completeness(dto);assertTrue(r.getMissingFields().isEmpty(),String.valueOf(r.getMissingFields()));assertTrue(r.getKeywords().contains("黑色蓝牙耳机"));assertTrue(r.getKeywords().contains("带充电盒"));assertTrue(r.getKeywords().contains("索尼"));for(String k:r.getKeywords())assertTrue(k.length()<=12,k);}
    @Test void detectSensitiveComment(){AiResultVO r=new AiFallbackHandler().commentRisk("请先转账并加微信");assertNotEquals("low",r.getRiskLevel());assertTrue(r.getSensitiveWords().contains("转账"));}
    @Test void claimRiskChangesWithOverlap(){AiFallbackHandler h=new AiFallbackHandler();ClaimDTO dto=new ClaimDTO();dto.setClaimReason("黑色蓝牙耳机");dto.setProofText("测试牌");AiResultVO r=h.claimRisk(dto,"黑色蓝牙耳机 测试牌");assertEquals("low",r.getRiskLevel());}
}
