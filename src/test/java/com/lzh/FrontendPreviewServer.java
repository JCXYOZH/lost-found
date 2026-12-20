package com.lzh;

import com.lzh.common.*;
import com.lzh.config.*;
import com.lzh.dao.*;
import com.lzh.model.*;
import org.apache.catalina.Context;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.JarResourceSet;
import org.apache.catalina.webresources.StandardRoot;
import org.apache.tomcat.jdbc.pool.DataSource;
import java.io.File;
import java.time.LocalDateTime;

public class FrontendPreviewServer {
    @SuppressWarnings("SqlNoDataSourceInspection")
    public static void main(String[] args)throws Exception{
        AppConfig config=AppConfig.fromEnvironment();DataSource ds=AppContext.createDataSource(config);TransactionManager tx=new TransactionManager(ds);UserDao userDao=new UserDao();
        long[] ids=tx.transaction(c->{long admin,user;User a=userDao.findByUsername(c,"preview_admin_ui");if(a==null){a=new User();a.setUsername("preview_admin_ui");a.setPasswordHash(PasswordUtil.hash("Admin1234"));a.setNickname("预览管理员");a.setRole("admin");a.setStatus("normal");a.setMustChangePassword(false);admin=userDao.insert(c,a);}else{admin=a.getId();userDao.updatePassword(c,admin,PasswordUtil.hash("Admin1234"),false);userDao.updateStatus(c,admin,"normal");}User u=userDao.findByUsername(c,"preview_user_ui");if(u==null){u=new User();u.setUsername("preview_user_ui");u.setPasswordHash(PasswordUtil.hash("Test1234"));u.setNickname("预览用户");u.setRole("user");u.setStatus("normal");u.setMustChangePassword(false);user=userDao.insert(c,u);}else{user=u.getId();userDao.updatePassword(c,user,PasswordUtil.hash("Test1234"),false);userDao.updateStatus(c,user,"normal");}return new long[]{admin,user};});
        tx.transaction(c->{long count;try(java.sql.Statement s=c.createStatement();java.sql.ResultSet r=s.executeQuery("SELECT COUNT(*) FROM item WHERE title='预览测试黑色蓝牙耳机'")){r.next();count=r.getLong(1);}if(count==0){Item i=new Item();i.setUserId(ids[1]);i.setCategoryId(2L);i.setLocationId(2L);i.setLocationDetail("图书馆三楼靠窗");i.setItemType("LOST");i.setTitle("预览测试黑色蓝牙耳机");i.setDescription("用于响应式页面预览和布局检查，不含真实个人信息。耳机盒有轻微划痕。");i.setKeywords("[\"黑色\",\"蓝牙耳机\"]");i.setEventTime(LocalDateTime.now().minusHours(3));i.setColor("黑色");i.setBrand("测试牌");i.setContactInfo("13800001234");i.setStatus("published");new ItemDao().insert(c,i);}long n;try(java.sql.Statement s=c.createStatement();java.sql.ResultSet r=s.executeQuery("SELECT COUNT(*) FROM notice WHERE title='预览测试公告'")){r.next();n=r.getLong(1);}if(n==0){Notice notice=new Notice();notice.setTitle("预览测试公告");notice.setContent("请通过平台提交认领申请，并准确描述物品特征。");notice.setStatus("published");notice.setPublisherId(ids[0]);new NoticeDao().insert(c,notice);}return null;});
        ds.close();Tomcat tomcat=new Tomcat();tomcat.setBaseDir(new File("target/tomcat-preview").getAbsolutePath());tomcat.setPort(18081);tomcat.getConnector();Context ctx=tomcat.addWebapp("/lost-found",new File("src/main/webapp").getAbsolutePath());WebResourceRoot resources=new StandardRoot(ctx);resources.addPreResources(new DirResourceSet(resources,"/WEB-INF/classes",new File("target/classes").getAbsolutePath(),"/"));for(String cp:System.getProperty("java.class.path").split(File.pathSeparator)){if(cp.contains("bootstrap-5.3.3.jar")||cp.contains("echarts-5.5.1.jar")){resources.addJarResources(new JarResourceSet(resources,"/webjars",cp,"/META-INF/resources/webjars"));}}ctx.setResources(resources);tomcat.start();System.out.println("PREVIEW_READY http://127.0.0.1:18081/lost-found");System.out.flush();Thread.currentThread().join();
    }
}
