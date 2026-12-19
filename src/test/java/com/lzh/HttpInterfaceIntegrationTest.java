package com.lzh;

import com.fasterxml.jackson.databind.JsonNode;
import com.lzh.common.JsonUtil;
import com.lzh.common.PasswordUtil;
import com.lzh.common.TransactionManager;
import com.lzh.config.AppConfig;
import com.lzh.config.AppContext;
import com.lzh.dao.UserDao;
import com.lzh.model.User;
import org.apache.catalina.Context;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;
import org.apache.tomcat.jdbc.pool.DataSource;
import org.junit.jupiter.api.*;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class HttpInterfaceIntegrationTest {
    private Tomcat tomcat;private int port;private Map<String,Long> baseline=new LinkedHashMap<>();private DataSource dataSource;

    @BeforeEach void startServer()throws Exception{
        String url=System.getenv("LOST_FOUND_DB_URL"),user=System.getenv("LOST_FOUND_DB_USER"),pass=System.getenv("LOST_FOUND_DB_PASSWORD");Assumptions.assumeTrue(url!=null&&user!=null&&pass!=null,"缺少集成测试数据库环境变量");
        AppConfig config=new AppConfig(url,user,pass,4,Paths.get("target/test-uploads").toAbsolutePath(),null,null,"mock",1,0,"it_web_admin");dataSource=AppContext.createDataSource(config);TransactionManager tx=new TransactionManager(dataSource);
        for(String table:Arrays.asList("user_browse_history","operation_log","ai_call_log","ai_suggestion","match_record","report","notice","favorite","comment","claim","item_image","item","sys_user"))baseline.put(table,maxId(tx,table));
        String adminName="it_web_admin_"+Long.toString(System.nanoTime(),36);User admin=new User();admin.setUsername(adminName);admin.setPasswordHash(PasswordUtil.hash("Admin1234"));admin.setNickname("HTTP 测试管理员");admin.setRole("admin");admin.setStatus("normal");admin.setMustChangePassword(false);UserDao dao=new UserDao();tx.transaction(c->dao.insert(c,admin));dataSource.close();
        tomcat=new Tomcat();tomcat.setBaseDir(new File("target/tomcat-http-test").getAbsolutePath());tomcat.setPort(0);tomcat.getConnector();
        Context context=tomcat.addWebapp("/lost-found",new File("src/main/webapp").getAbsolutePath());WebResourceRoot resources=new StandardRoot(context);resources.addPreResources(new DirResourceSet(resources,"/WEB-INF/classes",new File("target/classes").getAbsolutePath(),"/"));context.setResources(resources);tomcat.start();port=tomcat.getConnector().getLocalPort();
    }

    @AfterEach void stopServer()throws Exception{
        if(tomcat!=null){tomcat.stop();tomcat.destroy();}
        if(dataSource!=null)dataSource.close();
        String url=System.getenv("LOST_FOUND_DB_URL"),user=System.getenv("LOST_FOUND_DB_USER"),pass=System.getenv("LOST_FOUND_DB_PASSWORD");if(url!=null&&user!=null&&pass!=null){DataSource ds=new DataSource();ds.setUrl(url);ds.setUsername(user);ds.setPassword(pass);ds.setDriverClassName("com.mysql.cj.jdbc.Driver");try(Connection c=ds.getConnection();Statement s=c.createStatement()){for(String table:Arrays.asList("user_browse_history","operation_log","ai_call_log","ai_suggestion","match_record","report","notice","favorite","comment","claim","item_image","item","sys_user"))s.executeUpdate("DELETE FROM "+table+" WHERE id>"+baseline.get(table));}finally{ds.close();}}
    }

    @Test void healthCsrfAuthAdminBoundaryAndAiPreviewOverHttp()throws Exception{
        Response health=get("/lost-found/health",null);assertEquals(200,health.status);assertEquals("UP",JsonUtil.readTree(health.body).path("data").path("status").asText());
        Response csrf=get("/lost-found/api/csrf",null);String cookie=csrf.cookie;String token=JsonUtil.readTree(csrf.body).path("data").path("token").asText();
        String suffix=Long.toString(System.nanoTime(),36);Map<String,String> reg=new LinkedHashMap<>();reg.put("_csrf",token);reg.put("username","it_http_"+suffix);reg.put("password","Test1234");reg.put("confirmPassword","Test1234");reg.put("nickname","HTTP 用户");
        Response registered=postForm("/lost-found/user/register",reg,cookie,null,true);assertEquals(200,registered.status,registered.body);
        Response loginCsrf=get("/lost-found/api/csrf",cookie);token=JsonUtil.readTree(loginCsrf.body).path("data").path("token").asText();Map<String,String> login=new LinkedHashMap<>();login.put("_csrf",token);login.put("username","it_http_"+suffix);login.put("password","Test1234");
        Response logged=postForm("/lost-found/user/login",login,cookie,null,true);assertEquals(200,logged.status,logged.body);if(logged.cookie!=null)cookie=logged.cookie;
        Response newCsrf=get("/lost-found/api/csrf",cookie);if(newCsrf.cookie!=null)cookie=newCsrf.cookie;token=JsonUtil.readTree(newCsrf.body).path("data").path("token").asText();
        Map<String,String> preview=new LinkedHashMap<>();preview.put("itemType","LOST");preview.put("title","黑色蓝牙耳机");preview.put("description","图书馆三楼捡到");preview.put("color","黑色");preview.put("brand","测试牌");preview.put("locationId","2");
        Response ai=postForm("/lost-found/ai/preview",preview,cookie,token,true);assertEquals(200,ai.status,ai.body);assertTrue(JsonUtil.readTree(ai.body).path("data").path("degraded").asBoolean());
        Response forbidden=get("/lost-found/admin/users",cookie);assertEquals(403,forbidden.status);
        Response noCsrf=postForm("/lost-found/ai/preview",preview,cookie,null,true);assertEquals(403,noCsrf.status);
    }

    private Response get(String path,String cookie)throws Exception{return request("GET",path,null,cookie,null,true);}
    private Response postForm(String path,Map<String,String> values,String cookie,String csrf,boolean ajax)throws Exception{return request("POST",path,values,cookie,csrf,ajax);}
    private Response request(String method,String path,Map<String,String> values,String cookie,String csrf,boolean ajax)throws Exception{
        HttpURLConnection c=(HttpURLConnection)new URL("http://127.0.0.1:"+port+path).openConnection();c.setInstanceFollowRedirects(false);c.setRequestMethod(method);if(cookie!=null)c.setRequestProperty("Cookie",cookie);if(ajax)c.setRequestProperty("X-Requested-With","XMLHttpRequest");if(csrf!=null)c.setRequestProperty("X-CSRF-Token",csrf);
        if(values!=null){c.setDoOutput(true);c.setRequestProperty("Content-Type","application/x-www-form-urlencoded;charset=UTF-8");StringBuilder form=new StringBuilder();for(Map.Entry<String,String> e:values.entrySet()){if(form.length()>0)form.append('&');form.append(URLEncoder.encode(e.getKey(),"UTF-8")).append('=').append(URLEncoder.encode(e.getValue(),"UTF-8"));}try(OutputStream out=c.getOutputStream()){out.write(form.toString().getBytes(StandardCharsets.UTF_8));}}
        int status=c.getResponseCode();InputStream stream=status>=400?c.getErrorStream():c.getInputStream();StringBuilder body=new StringBuilder();if(stream!=null)try(InputStream in=stream;Reader r=new InputStreamReader(in,StandardCharsets.UTF_8)){char[] b=new char[2048];int n;while((n=r.read(b))!=-1)body.append(b,0,n);}java.util.List<String> cookies=c.getHeaderFields().get("Set-Cookie");String session=null;if(cookies!=null&&!cookies.isEmpty()){String setCookie=cookies.get(cookies.size()-1);int semi=setCookie.indexOf(';');session=semi>0?setCookie.substring(0,semi):setCookie;}c.disconnect();return new Response(status,body.toString(),session);
    }
    private long maxId(TransactionManager tx,String table){return tx.read(c->{try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT COALESCE(MAX(id),0) FROM "+table)){r.next();return r.getLong(1);}});}
    private static class Response{final int status;final String body;final String cookie;Response(int s,String b,String c){status=s;body=b;cookie=c;}}
}
