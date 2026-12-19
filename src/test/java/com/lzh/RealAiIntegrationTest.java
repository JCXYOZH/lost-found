package com.lzh;

import com.lzh.ai.AiClientResponse;
import com.lzh.ai.AiResponseParser;
import com.lzh.ai.OpenAiCompatibleClient;
import com.lzh.vo.AiResultVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assumptions;
import static org.junit.jupiter.api.Assertions.*;

class RealAiIntegrationTest {
    @Test void realQwenReturnsStructuredJsonWithinConfiguredTimeout(){
        String base=System.getenv("LOST_FOUND_REAL_AI_URL"),key=System.getenv("LOST_FOUND_REAL_AI_KEY"),model=System.getenv("LOST_FOUND_REAL_AI_MODEL");
        Assumptions.assumeTrue(base!=null&&key!=null&&model!=null,"未提供真实 AI 连通性测试环境变量");
        OpenAiCompatibleClient client=new OpenAiCompatibleClient(base,key,model,5,1,true);
        AiClientResponse response=client.chat("COMMENT_RISK","你是JSON分析器，只输出一个JSON对象，不要输出Markdown或额外说明。","判断留言“请先转账并加微信”的风险，输出 {\"riskLevel\":\"low|medium|high\",\"riskReason\":\"简短理由\",\"sensitiveWords\":[\"命中的词\"]} ");
        assertTrue(response.isSuccess(),"真实模型调用失败或超过 5 秒超时");
        AiResultVO result=new AiResponseParser().parse(response.getContent(),"COMMENT_RISK",model);
        assertNotNull(result.getRiskLevel());
        assertTrue(java.util.Arrays.asList("low","medium","high").contains(result.getRiskLevel()));
        assertFalse(response.getContent().contains("\"reasoning_content\""));
    }
}
