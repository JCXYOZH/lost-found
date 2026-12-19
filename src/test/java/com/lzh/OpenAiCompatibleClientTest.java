package com.lzh;

import com.lzh.ai.AiClientResponse;
import com.lzh.ai.OpenAiCompatibleClient;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

class OpenAiCompatibleClientTest {
    @Test void callsOpenAiCompatibleEndpointAndParsesContent()throws Exception{
        AtomicInteger calls=new AtomicInteger();HttpServer server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        server.createContext("/v1/chat/completions",exchange->{calls.incrementAndGet();assertEquals("Bearer test-key",exchange.getRequestHeaders().getFirst("Authorization"));java.io.ByteArrayOutputStream requestBody=new java.io.ByteArrayOutputStream();byte[] buffer=new byte[1024];int read;while((read=exchange.getRequestBody().read(buffer))!=-1)requestBody.write(buffer,0,read);assertTrue(requestBody.toString("UTF-8").contains("enable_thinking"));byte[] body=("{\"choices\":[{\"message\":{\"content\":\"{\\\"riskLevel\\\":\\\"low\\\"}\"}}]}").getBytes(StandardCharsets.UTF_8);exchange.sendResponseHeaders(200,body.length);try(OutputStream out=exchange.getResponseBody()){out.write(body);}});server.start();
        try{OpenAiCompatibleClient client=new OpenAiCompatibleClient("http://127.0.0.1:"+server.getAddress().getPort()+"/v1","test-key","local-model",2,0);AiClientResponse r=client.chat("COMMENT_RISK","system","user");assertTrue(r.isSuccess());assertTrue(r.getContent().contains("riskLevel"));assertEquals("local-model",r.getModelName());assertEquals(1,calls.get());}finally{server.stop(0);}
    }
    @Test void retriesConfiguredNumberOfTimesOnHttpFailure()throws Exception{
        AtomicInteger calls=new AtomicInteger();HttpServer server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);server.createContext("/v1/chat/completions",exchange->{calls.incrementAndGet();byte[] body="failure".getBytes(StandardCharsets.UTF_8);exchange.sendResponseHeaders(500,body.length);try(OutputStream out=exchange.getResponseBody()){out.write(body);}});server.start();
        try{OpenAiCompatibleClient client=new OpenAiCompatibleClient("http://127.0.0.1:"+server.getAddress().getPort()+"/v1","test-key","local-model",2,1);AiClientResponse r=client.chat("MATCH_RECOMMENDATION","system","user");assertFalse(r.isSuccess());assertEquals(2,calls.get());}finally{server.stop(0);}
    }
}
