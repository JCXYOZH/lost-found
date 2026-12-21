package com.lzh;

import com.fasterxml.jackson.databind.JsonNode;
import com.lzh.common.*;
import com.lzh.config.*;
import com.lzh.dao.*;
import com.lzh.model.*;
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
import java.nio.file.Paths;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class FrontendPageCompilationTest {
    private Tomcat tomcat;private int port;private final Map<String,Long> baseline=new LinkedHashMap<>();
    private String userUsername,adminUsername;private long itemId,pendingItemId,noticeId;

    @BeforeEach void setup()throws Exception{
        String url=System.getenv("LOST_FOUND_DB_URL"),user=System.getenv("LOST_FOUND_DB_USER"),pass=System.getenv("LOST_FOUND_DB_PASSWORD");Assumptions.assumeTrue(url!=null&&user!=null&&pass!=null,"缺少数据库集成测试环境");
        AppConfig config=new AppConfig(url,user,pass,4,Paths.get("target/test-uploads").toAbsolutePath(),null,null,"mock",5,1,"admin");DataSource ds=AppContext.createDataSource(config);TransactionManager tx=new TransactionManager(ds);
        for(String table:Arrays.asList("user_browse_history","operation_log","ai_call_log","ai_suggestion","match_record","report","notice","favorite","comment","claim","item_image","item","sys_user"))baseline.put(table,maxId(tx,table));
        String suffix=Long.toString(System.nanoTime(),36);userUsername="it_fe_user_"+suffix;adminUsername="it_fe_admin_"+suffix;
        UserDao userDao=new UserDao();long userId=tx.transaction(c->{User u=new User();u.setUsername(userUsername);u.setPasswordHash(PasswordUtil.hash("Test1234"));u.setNickname("前端测试用户");u.setRole("user");u.setStatus("normal");u.setMustChangePassword(false);long id=userDao.insert(c,u);User a=new User();a.setUsername(adminUsername);a.setPasswordHash(PasswordUtil.hash("Admin1234"));a.setNickname("前端测试管理员");a.setRole("admin");a.setStatus("normal");a.setMustChangePassword(false);userDao.insert(c,a);return id;});
        itemId=tx.transaction(c->{Item i=new Item();i.setUserId(userId);i.setCategoryId(2L);i.setLocationId(2L);i.setLocationDetail("三楼靠窗");i.setItemType("LOST");i.setTitle("前端编译测试黑色耳机");i.setDescription("用于验证详情页 JSP 编译与渲染，不包含真实个人信息。");i.setKeywords("[\"耳机\",\"黑色\"]");i.setEventTime(LocalDateTime.now().minusHours(2));i.setColor("黑色");i.setBrand("测试牌");i.setContactInfo("13800001234");i.setStatus("published");return new ItemDao().insert(c,i);});
        pendingItemId=tx.transaction(c->{Item i=new Item();i.setUserId(userId);i.setCategoryId(2L);i.setLocationId(2L);i.setLocationDetail("二楼自习区");i.setItemType("FOUND");i.setTitle("前端编辑链接待审核测试物品");i.setDescription("用于验证我的发布中编辑链接的 JSP 渲染，不包含真实个人信息。");i.setKeywords("[\"测试\"]");i.setEventTime(LocalDateTime.now().minusHours(1));i.setContactInfo("13800001234");i.setStatus("pending");return new ItemDao().insert(c,i);});
        // 重新使用管理员 ID 创建公告
        long adminId=tx.read(c->new UserDao().findByUsername(c,adminUsername).getId());noticeId=tx.transaction(c->{Notice n=new Notice();n.setTitle("前端编译测试公告");n.setContent("用于验证公告详情页正常编译。");n.setStatus("published");n.setPublisherId(adminId);return new NoticeDao().insert(c,n);});
        ds.close();
        tomcat=new Tomcat();tomcat.setBaseDir(new File("target/tomcat-frontend-test").getAbsolutePath());tomcat.setPort(0);tomcat.getConnector();Context context=tomcat.addWebapp("/lost-found",new File("src/main/webapp").getAbsolutePath());WebResourceRoot resources=new StandardRoot(context);resources.addPreResources(new DirResourceSet(resources,"/WEB-INF/classes",new File("target/classes").getAbsolutePath(),"/"));context.setResources(resources);tomcat.start();port=tomcat.getConnector().getLocalPort();
    }

    @AfterEach void cleanup()throws Exception{
        if(tomcat!=null){tomcat.stop();tomcat.destroy();}
        String url=System.getenv("LOST_FOUND_DB_URL"),user=System.getenv("LOST_FOUND_DB_USER"),pass=System.getenv("LOST_FOUND_DB_PASSWORD");if(url!=null&&user!=null&&pass!=null){AppConfig config=new AppConfig(url,user,pass,2,Paths.get("target/test-uploads").toAbsolutePath(),null,null,"mock",5,1,"admin");DataSource ds=AppContext.createDataSource(config);try(Connection c=ds.getConnection();Statement s=c.createStatement()){for(String table:Arrays.asList("user_browse_history","operation_log","ai_call_log","ai_suggestion","match_record","report","notice","favorite","comment","claim","item_image","item","sys_user"))s.executeUpdate("DELETE FROM "+table+" WHERE id>"+baseline.get(table));}finally{ds.close();}}
    }

    @Test void allJspPagesCompileAndRender()throws Exception{
        for(String path:Arrays.asList("/lost-found/home","/lost-found/user/login","/lost-found/user/register","/lost-found/item/list","/lost-found/item/search","/lost-found/notice/list","/lost-found/notice/detail?id="+noticeId,"/lost-found/item/detail?id="+itemId,"/lost-found/static/css/app.css","/lost-found/static/js/app.js")){Response r=get(path,null);assertEquals(200,r.status,path+" -> "+r.body.substring(0,Math.min(300,r.body.length())));}
        Response userLogin=login("/lost-found/user/login",userUsername,"Test1234");assertEquals(200,userLogin.status,userLogin.body);String userCookie=userLogin.cookie;Response ownPending=get("/lost-found/item/detail?id="+pendingItemId,userCookie);assertEquals(200,ownPending.status,ownPending.body);assertTrue(ownPending.body.contains("13800001234"),"所有者查看自己的待审核物品应展示完整联系方式");assertFalse(ownPending.body.contains("138****1234"),"所有者联系方式不应被掩码");assertEquals(0L,countRows("SELECT COUNT(*) FROM user_browse_history WHERE item_id=?",pendingItemId),"查看自己的物品不应写入浏览历史");Response guestPending=get("/lost-found/item/detail?id="+pendingItemId,null);assertEquals(404,guestPending.status,"游客不应看到待审核物品");Response editPage=get("/lost-found/item/publish?itemId="+pendingItemId,userCookie);assertEquals(200,editPage.status,editPage.body);assertFalse(editPage.body.contains("JasperException"),"编辑页不应出现 JasperException");assertTrue(editPage.body.contains("前端编辑链接待审核测试物品"),"编辑页应回显标题");assertTrue(editPage.body.contains("用于验证我的发布中编辑链接的 JSP 渲染，不包含真实个人信息。"),"编辑页应回显详细描述");assertTrue(editPage.body.contains("value=\"13800001234\""),"编辑页应回显联系方式");assertTrue(editPage.body.contains("name=\"itemId\" value=\""+pendingItemId+"\""),"编辑页应携带物品编号");
        for(String path:Arrays.asList("/lost-found/personal","/lost-found/personal/posts","/lost-found/personal/favorites","/lost-found/personal/comments","/lost-found/personal/claims","/lost-found/claim/my","/lost-found/comment/my","/lost-found/user/profile","/lost-found/user/password","/lost-found/item/publish")){assertPage(path,userCookie);}Response posts=get("/lost-found/personal/posts",userCookie);assertTrue(posts.body.contains("href=\"/lost-found/item/publish?itemId="),"编辑链接缺失或格式错误");assertFalse(posts.body.contains("/lost-found/lost-found/"),"编辑链接重复拼接上下文路径");
        Response adminLogin=login("/lost-found/admin/login",adminUsername,"Admin1234");assertEquals(200,adminLogin.status,adminLogin.body);String adminCookie=adminLogin.cookie;Response adminEdit=get("/lost-found/item/publish?itemId="+pendingItemId,adminCookie);assertEquals(403,adminEdit.status,"非所有者不可打开编辑页");
        for(String path:Arrays.asList("/lost-found/admin/home","/lost-found/admin/users","/lost-found/admin/review","/lost-found/admin/items","/lost-found/admin/categories","/lost-found/admin/locations","/lost-found/admin/notices","/lost-found/admin/comments","/lost-found/admin/reports","/lost-found/admin/claims","/lost-found/admin/matches","/lost-found/admin/ai-suggestions","/lost-found/admin/ai-logs","/lost-found/admin/operation-logs","/lost-found/admin/statistics")){assertPage(path,adminCookie);}
        Response adminHome=get("/lost-found/admin/home",adminCookie);assertEquals(200,adminHome.status,adminHome.body);assertFalse(adminHome.body.contains("处理待审核"),"后台工作台不应重复放置处理待审核按钮");assertTrue(adminHome.body.contains("href=\"/lost-found/admin/review\""),"后台工作台仍应保留物品审核入口");assertTrue(adminHome.body.contains("物品审核"),"后台工作台应保留物品审核功能卡片");assertTrue(adminHome.body.contains("class=\"nav-link\" href=\"/lost-found/admin/review\""),"管理页面顶部导航应切换为后台菜单");assertTrue(adminHome.body.contains("更多管理"),"管理页面导航应包含更多管理下拉");assertFalse(adminHome.body.contains("class=\"nav-link\" href=\"/lost-found/item/publish\""),"管理页面不应显示前台发布导航");
        Response appCss=get("/lost-found/static/css/app.css",null);assertFalse(appCss.body.contains("-webkit-datetime-edit"),"app.css 不应使用 IDEA 报未知伪选择器的 -webkit-datetime-edit");assertTrue(appCss.body.contains(".datetime-field:not(.has-value) input[type=\"datetime-local\"]:not(:focus) { color: transparent; }"),"空值时间输入应通过标准 color 属性隐藏原生占位");
    }

    private long countRows(String sql,long itemId)throws Exception{String url=System.getenv("LOST_FOUND_DB_URL"),user=System.getenv("LOST_FOUND_DB_USER"),pass=System.getenv("LOST_FOUND_DB_PASSWORD");AppConfig config=new AppConfig(url,user,pass,2,Paths.get("target/test-uploads").toAbsolutePath(),null,null,"mock",5,1,"admin");DataSource ds=AppContext.createDataSource(config);try(Connection c=ds.getConnection();PreparedStatement s=c.prepareStatement(sql)){s.setLong(1,itemId);try(ResultSet r=s.executeQuery()){r.next();return r.getLong(1);}}finally{ds.close();}}
    private void assertPage(String path,String cookie)throws Exception{Response r=get(path,cookie);assertEquals(200,r.status,path+" -> "+r.body.substring(0,Math.min(500,r.body.length())));assertFalse(r.body.contains("JasperException"),path);}
    private Response login(String path,String username,String password)throws Exception{Response csrf=get("/lost-found/api/csrf",null);String cookie=csrf.cookie,token=JsonUtil.readTree(csrf.body).path("data").path("token").asText();Map<String,String> f=new LinkedHashMap<>();f.put("_csrf",token);f.put("username",username);f.put("password",password);Response r=post(path,f,cookie,token);if(r.cookie!=null)r.cookie=r.cookie;return r;}
    private Response get(String path,String cookie)throws Exception{return req("GET",path,null,cookie,null);}
    private Response post(String path,Map<String,String> values,String cookie,String token)throws Exception{return req("POST",path,values,cookie,token);}
    private Response req(String method,String path,Map<String,String> values,String cookie,String token)throws Exception{HttpURLConnection c=(HttpURLConnection)new URL("http://127.0.0.1:"+port+path).openConnection();c.setInstanceFollowRedirects(false);c.setRequestMethod(method);if(cookie!=null)c.setRequestProperty("Cookie",cookie);if(token!=null){c.setRequestProperty("X-CSRF-Token",token);c.setRequestProperty("X-Requested-With","XMLHttpRequest");}if(values!=null){c.setDoOutput(true);c.setRequestProperty("Content-Type","application/x-www-form-urlencoded;charset=UTF-8");StringBuilder form=new StringBuilder();for(Map.Entry<String,String> e:values.entrySet()){if(form.length()>0)form.append('&');form.append(URLEncoder.encode(e.getKey(),"UTF-8")).append('=').append(URLEncoder.encode(e.getValue(),"UTF-8"));}try(OutputStream out=c.getOutputStream()){out.write(form.toString().getBytes(StandardCharsets.UTF_8));}}int status=c.getResponseCode();InputStream stream=status>=400?c.getErrorStream():c.getInputStream();StringBuilder body=new StringBuilder();if(stream!=null)try(InputStream in=stream;Reader rd=new InputStreamReader(in,StandardCharsets.UTF_8)){char[] buf=new char[4096];int n;while((n=rd.read(buf))!=-1)body.append(buf,0,n);}List<String> cookies=c.getHeaderFields().get("Set-Cookie");String session=null;if(cookies!=null&&!cookies.isEmpty()){String sc=cookies.get(cookies.size()-1);int semi=sc.indexOf(';');session=semi>0?sc.substring(0,semi):sc;}c.disconnect();return new Response(status,body.toString(),session);}
    private long maxId(TransactionManager tx,String table){return tx.read(c->{try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT COALESCE(MAX(id),0) FROM "+table)){r.next();return r.getLong(1);}});}
    private static class Response{int status;String body;String cookie;Response(int s,String b,String c){status=s;body=b;cookie=c;}}
}
