package com.lzh.listener;

import com.lzh.ai.AiClient;
import com.lzh.ai.AiFallbackHandler;
import com.lzh.ai.OpenAiCompatibleClient;
import com.lzh.common.PasswordUtil;
import com.lzh.common.TransactionManager;
import com.lzh.common.ValidationUtil;
import com.lzh.config.AppConfig;
import com.lzh.config.AppContext;
import com.lzh.dao.UserDao;
import com.lzh.model.User;
import com.lzh.service.*;

import org.apache.tomcat.jdbc.pool.DataSource;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

public class ApplicationContextListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent event) {
        AppConfig config=AppConfig.fromEnvironment(); DataSource dataSource=null;
        try{
            dataSource=AppContext.createDataSource(config); TransactionManager tx=new TransactionManager(dataSource);
            OperationLogService operationLogs=new OperationLogService(tx); AiFallbackHandler fallback=new AiFallbackHandler();
            RuleMatchService ruleMatchService=new RuleMatchService(tx,operationLogs);
            AiClient aiClient=new OpenAiCompatibleClient(config.getAiBaseUrl(),config.getAiApiKey(),config.getAiModel(),config.getAiTimeoutSeconds(),config.getAiRetryCount(),config.isAiDisableThinking());
            UserService userService=new UserService(tx,operationLogs);
            ItemService itemService=new ItemService(tx,config.getUploadRoot(),operationLogs,fallback);
            CommentService commentService=new CommentService(tx,operationLogs,fallback);
            ClaimService claimService=new ClaimService(tx,operationLogs,fallback);
            MatchService matchService=new MatchService(tx,operationLogs,ruleMatchService);
            ReviewService reviewService=new ReviewService(tx,operationLogs);
            AiService aiService=new AiService(tx,aiClient,fallback,operationLogs,ruleMatchService);
            StatisticsService statisticsService=new StatisticsService(tx);
            ReferenceDataService referenceDataService=new ReferenceDataService(tx);
            NoticeService noticeService=new NoticeService(tx);
            ReportService reportService=new ReportService(tx,operationLogs);
            AppContext app=new AppContext(config,dataSource,userService,operationLogs,itemService,commentService,claimService,ruleMatchService,matchService,reviewService,aiService,statisticsService,referenceDataService,noticeService,reportService);
            app.verifyDatabase();
            event.getServletContext().setAttribute(AppContext.ATTRIBUTE,app);
            initializeAdminIfNeeded(event,config,dataSource);
            event.getServletContext().log("lost-found 应用初始化完成");
        }catch(Exception ex){
            if(dataSource!=null)dataSource.close();
            event.getServletContext().log("lost-found 应用初始化失败",ex);
            throw new IllegalStateException("应用初始化失败",ex);
        }
    }

    private void initializeAdminIfNeeded(ServletContextEvent event,AppConfig config,DataSource dataSource){
        TransactionManager tx=new TransactionManager(dataSource);UserDao dao=new UserDao();
        String username=config.getInitialAdminUsername();
        ValidationUtil.username(username);
        String temporary=tx.transaction(c->{
            if(dao.countAdmins(c)>0)return null;
            String raw=PasswordUtil.randomPassword(18);User admin=new User();admin.setUsername(username);admin.setPasswordHash(PasswordUtil.hash(raw));admin.setNickname("系统管理员");admin.setRole("admin");admin.setStatus("normal");admin.setMustChangePassword(true);dao.insert(c,admin);return raw;
        });
        if(temporary!=null)event.getServletContext().log("首次启动已创建管理员 "+username+"，随机一次性密码（仅显示一次）："+temporary);
    }
    @Override
    public void contextDestroyed(ServletContextEvent event){
        Object value=event.getServletContext().getAttribute(AppContext.ATTRIBUTE);if(value instanceof AppContext)((AppContext)value).close();
    }
}
