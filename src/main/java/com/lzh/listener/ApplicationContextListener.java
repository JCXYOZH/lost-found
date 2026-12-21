package com.lzh.listener;

import com.lzh.ai.AiClient;
import com.lzh.ai.AiFallbackHandler;
import com.lzh.ai.OpenAiCompatibleClient;
import com.lzh.common.PasswordUtil;
import com.lzh.common.TransactionManager;
import com.lzh.common.ValidationUtil;
import com.lzh.config.AppConfig;
import com.lzh.config.AppContext;
import com.lzh.dao.NoticeDao;
import com.lzh.dao.UserDao;
import com.lzh.model.Notice;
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
            initializeWelcomeNoticeIfNeeded(event,config,dataSource);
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
    private void initializeWelcomeNoticeIfNeeded(ServletContextEvent event,AppConfig config,DataSource dataSource){
        TransactionManager tx=new TransactionManager(dataSource);NoticeDao noticeDao=new NoticeDao();UserDao userDao=new UserDao();
        Boolean created=tx.transaction(c->{
            if(noticeDao.countAll(c)>0)return false;
            User admin=userDao.findByUsername(c,config.getInitialAdminUsername());
            if(admin==null)return false;
            Notice notice=new Notice();
            notice.setTitle("欢迎使用拾光——校园失物招领与智能匹配平台");
            notice.setContent("欢迎使用拾光校园失物招领与智能匹配平台。\n\n使用提示：\n1. 发布失物或拾物信息时，请如实填写时间、校园地点、颜色、品牌和联系方式，并补充独有的外观特征（如配件、划痕、贴纸等），不要公开证件号码、验证码等敏感信息。\n2. 信息经管理员审核通过后公开展示；认领申请需说明可核验的物品特征，最终以管理员审核结果为准。\n3. 同一用户对同一物品只能保留一条待处理或已通过的认领申请；被驳回或取消后可重新申请。\n4. 发现虚假、广告或不当内容，请通过详情页“举报”反馈给管理员。");
            notice.setStatus("published");notice.setPublisherId(admin.getId());noticeDao.insert(c,notice);return true;
        });
        if(Boolean.TRUE.equals(created))event.getServletContext().log("已创建初始欢迎公告");
    }
    @Override
    public void contextDestroyed(ServletContextEvent event){        Object value=event.getServletContext().getAttribute(AppContext.ATTRIBUTE);if(value instanceof AppContext)((AppContext)value).close();
    }
}
