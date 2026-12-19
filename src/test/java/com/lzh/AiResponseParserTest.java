package com.lzh;

import com.lzh.ai.AiResponseParser;
import com.lzh.vo.AiResultVO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AiResponseParserTest {
    @Test void parsesFencedJsonAndFields(){String raw="```json\n{\"categorySuggestions\":[{\"categoryId\":2,\"categoryName\":\"电子设备\"}],\"keywords\":[\"黑色\",\"耳机\"],\"missingFields\":[\"品牌\"],\"riskLevel\":\"low\"}\n```";AiResultVO r=new AiResponseParser().parse(raw,"ITEM_CLASSIFICATION","qwen");assertEquals(2L,r.getCategoryId());assertEquals("电子设备",r.getCategorySuggestion());assertEquals(2,r.getKeywords().size());assertEquals("low",r.getRiskLevel());}
    @Test void rejectsNonJson(){assertThrows(IllegalArgumentException.class,()->new AiResponseParser().parse("not json","X","model"));}
}
