package com.lzh;

import com.lzh.model.Item;
import com.lzh.model.MatchRecord;
import com.lzh.service.RuleMatchService;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class RuleMatchServiceTest {
    @Test void scoresAllSixDimensions(){RuleMatchService service=new RuleMatchService(null,null);Item lost=item(1L,"LOST",2L,3L,"三楼靠窗",LocalDateTime.of(2026,12,19,10,0),"黑色","测试牌","[\"黑色\",\"耳机\",\"蓝牙\"]");Item found=item(2L,"FOUND",2L,3L,"三楼靠窗",LocalDateTime.of(2026,12,20,10,0),"黑色","测试牌","[\"黑色\",\"耳机\",\"蓝牙\"]");MatchRecord r=service.score(lost,found);assertEquals(100.0,r.getMatchScore().doubleValue());assertEquals(1L,r.getLostItemId());assertEquals(2L,r.getFoundItemId());assertTrue(r.getMatchReason().contains("关键词15.0"));}
    @Test void rejectsSameType(){assertThrows(IllegalArgumentException.class,()->new RuleMatchService(null,null).score(item(1L,"LOST",2L,3L,"",LocalDateTime.now(),null,null,"[]"),item(2L,"LOST",2L,3L,"",LocalDateTime.now(),null,null,"[]")));}
    private Item item(long id,String type,long category,long location,String detail,LocalDateTime time,String color,String brand,String keywords){Item i=new Item();i.setId(id);i.setItemType(type);i.setCategoryId(category);i.setLocationId(location);i.setLocationDetail(detail);i.setEventTime(time);i.setColor(color);i.setBrand(brand);i.setKeywords(keywords);return i;}
}
