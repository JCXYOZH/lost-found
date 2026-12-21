package com.lzh;

import com.lzh.ai.*;
import com.lzh.common.*;
import com.lzh.config.AppConfig;
import com.lzh.config.AppContext;
import com.lzh.dao.*;
import com.lzh.dto.*;
import com.lzh.model.*;
import com.lzh.service.*;
import com.lzh.vo.AiResultVO;
import com.lzh.vo.ClaimRiskVO;
import org.apache.tomcat.jdbc.pool.DataSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Assumptions;

import java.math.BigDecimal;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class BackendFlowIntegrationTest {
    private DataSource dataSource; private TransactionManager tx; private UserService users; private ItemService items; private CommentService comments; private ClaimService claims; private ReportService reports; private RuleMatchService rules; private MatchService matches; private ReviewService reviews; private AiService ai; private StatisticsService stats; private NoticeService notices;
    private final Map<String,Long> baseline=new LinkedHashMap<>();
    private long adminId; private long userA; private long userB;

    @BeforeEach void setUp() {
        String url=System.getenv("LOST_FOUND_DB_URL"),user=System.getenv("LOST_FOUND_DB_USER"),pass=System.getenv("LOST_FOUND_DB_PASSWORD");
        Assumptions.assumeTrue(url!=null&&user!=null&&pass!=null,"缺少集成测试数据库环境变量");
        AppConfig config=new AppConfig(url,user,pass,4,Paths.get("target/test-uploads").toAbsolutePath(),null,null,"mock",1,0,"it_admin");
        dataSource=AppContext.createDataSource(config);tx=new TransactionManager(dataSource);OperationLogService logs=new OperationLogService(tx);AiFallbackHandler fallback=new AiFallbackHandler();
        rules=new RuleMatchService(tx,logs);users=new UserService(tx,logs);items=new ItemService(tx,Paths.get("target/test-uploads").toAbsolutePath(),logs,fallback);comments=new CommentService(tx,logs,fallback);claims=new ClaimService(tx,logs,fallback);reports=new ReportService(tx,logs);matches=new MatchService(tx,logs,rules);reviews=new ReviewService(tx,logs);notices=new NoticeService(tx);stats=new StatisticsService(tx);ai=new AiService(tx,new FailingAiClient(),fallback,logs,rules);
        for(String table:Arrays.asList("user_browse_history","operation_log","ai_call_log","ai_suggestion","match_record","report","notice","favorite","comment","claim","item_image","item","sys_user"))baseline.put(table,maxId(table));
        String suffix=Long.toString(System.nanoTime(),36);
        User admin=new User();admin.setUsername("it_admin_"+suffix);admin.setPasswordHash(PasswordUtil.hash("Admin1234"));admin.setNickname("集成测试管理员");admin.setRole("admin");admin.setStatus("normal");admin.setMustChangePassword(false);UserDao dao=new UserDao();adminId=tx.transaction(c->dao.insert(c,admin));
    }

    @AfterEach void clean() throws Exception {
        if(dataSource==null)return;
        try(Connection c=dataSource.getConnection();Statement s=c.createStatement()){
            for(String table:Arrays.asList("user_browse_history","operation_log","ai_call_log","ai_suggestion","match_record","report","notice","favorite","comment","claim","item_image","item","sys_user"))s.executeUpdate("DELETE FROM "+table+" WHERE id>"+baseline.get(table));
        } finally {dataSource.close();}
    }

    @Test void completeCoreFlowWithRuleFallbackAndAiFailure() {
        String suffix=Long.toString(System.nanoTime(),36);
        RegisterDTO a=new RegisterDTO();a.setUsername("it_a_"+suffix);a.setNickname("甲同学");a.setPassword("Test1234");a.setConfirmPassword("Test1234");userA=users.register(a).getId();
        RegisterDTO b=new RegisterDTO();b.setUsername("it_b_"+suffix);b.setNickname("乙同学");b.setPassword("Test1234");b.setConfirmPassword("Test1234");userB=users.register(b).getId();
        assertThrows(ServiceException.class,()->users.register(a));
        assertEquals(userA,users.login(a.getUsername(),"Test1234","/user/login","127.0.0.1").getId());

        ItemPublishDTO lost=publish("LOST",userA,"黑色蓝牙耳机","图书馆三楼靠窗捡到黑色蓝牙耳机","图书馆三楼靠窗",LocalDateTime.now().minusHours(10));
        ItemPublishDTO found=publish("FOUND",userB,"黑色蓝牙耳机","在图书馆三楼靠窗发现黑色蓝牙耳机","图书馆三楼靠窗",LocalDateTime.now().minusHours(5));UploadedFile image=new UploadedFile();image.setOriginalName("pixel.png");image.setContentType("image/png");image.setContent(Base64.getDecoder().decode("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk+A8AAQUBAScY42YAAAAASUVORK5CYII="));found.setImages(Collections.singletonList(image));
        long lostId=items.publish(userA,lost,"/item/publish","127.0.0.1");long foundId=items.publish(userB,found,"/item/publish","127.0.0.1");
        reviews.reviewItem(adminId,lostId,true,null,"/admin/review/item","127.0.0.1");reviews.reviewItem(adminId,foundId,true,null,"/admin/review/item","127.0.0.1");

        assertEquals(Constants.ITEM_PUBLISHED,status(lostId));
        com.lzh.vo.ItemDetailVO detail=items.detail(foundId,userA,Constants.ROLE_USER,"/item/detail","127.0.0.1");
        assertTrue(detail.getMaskedContact().contains("****"));assertEquals(1,detail.getImages().size());assertArrayEquals(found.getImages().get(0).getContent(),items.readImage(detail.getImages().get(0).getId(),userB,Constants.ROLE_USER).getContent());
        assertTrue(items.toggleFavorite(userA,foundId,"/item/favorite","127.0.0.1"));
        long commentId=comments.add(userA,foundId,"我昨天也在图书馆，请通过平台认领","/comment/add","127.0.0.1");
        long reportId=reports.submit(userB,lostId,null,"信息存疑","请管理员核对","/report/submit","127.0.0.1");
        reports.process(adminId,reportId,"reject","经核对信息正常",false,"/admin/report/process","127.0.0.1");

        List<MatchRecord> candidates=matches.generate(adminId,lostId,"/admin/match/generate","127.0.0.1");
        assertFalse(candidates.isEmpty());assertTrue(ai.rerankMatches(adminId,lostId,"/ai/match","127.0.0.1").getDegraded());long matchId=candidates.get(0).getId();
        matches.confirm(adminId,matchId,"/admin/match/confirm","127.0.0.1");
        assertEquals(Constants.ITEM_MATCHED,status(lostId));assertEquals(Constants.ITEM_MATCHED,status(foundId));

        ClaimDTO claimDto=new ClaimDTO();claimDto.setItemId(foundId);claimDto.setClaimReason("黑色蓝牙耳机");claimDto.setProofText("品牌为测试牌，可说明耳机划痕位置");long claimId=claims.submit(userA,claimDto,"/claim/submit","127.0.0.1");
        ServiceException duplicateClaim=assertThrows(ServiceException.class,()->claims.submit(userA,claimDto,"/claim/submit","127.0.0.1"));assertEquals(409,duplicateClaim.getHttpStatus());assertEquals("CLAIM_EXISTS",duplicateClaim.getCode());
        RegisterDTO regC=new RegisterDTO();regC.setUsername("it_c_"+suffix);regC.setNickname("丙同学");regC.setPassword("Test1234");regC.setConfirmPassword("Test1234");long userC=users.register(regC).getId();
        long canceledClaimId=claims.submit(userC,claimDto,"/claim/submit","127.0.0.1");claims.cancel(userC,canceledClaimId,"/claim/cancel","127.0.0.1");
        long otherClaimId=claims.submit(userC,claimDto,"/claim/submit","127.0.0.1");
        claims.review(adminId,claimId,"approve",null,"/admin/claim/review","127.0.0.1");
        assertEquals(Constants.CLAIM_REJECTED,claims.require(otherClaimId).getStatus());
        assertEquals(Constants.ITEM_CLAIMED,status(foundId));assertEquals(Constants.ITEM_CLAIMED,status(lostId));
        reviews.completeHandover(adminId,lostId,"/admin/item/complete","127.0.0.1");assertEquals(Constants.ITEM_COMPLETED,status(foundId));

        AiResultVO preview=ai.previewItem(userA,lost);assertTrue(preview.getDegraded());assertNotNull(preview.getMissingFields());assertTrue(preview.getRiskReason().contains("mock"));
        AiResultVO analyzed=ai.analyzeItem(adminId,lostId,"/ai/analyze-item","127.0.0.1");assertTrue(analyzed.getDegraded());
        ClaimRiskVO risk=ai.assessClaim(adminId,claimId,"/ai/claim-risk","127.0.0.1");assertNotNull(risk.getRiskLevel());
        assertTrue(ai.recommend(userB,"/ai/recommendations","127.0.0.1").getDegraded());
        assertTrue(ai.callLogs(1,20).getTotal()>=4);

        ItemSearchDTO search=new ItemSearchDTO();search.setKeyword("蓝牙耳机");search.setStatus("public");assertTrue(items.search(search).getTotal()>=2);
        double completion=stats.load(7).getClaimCompletionRate();assertTrue(completion>0.0&&completion<=100.0,"认领处理完成率应在有效范围内");

        String temp=users.resetPassword(adminId,userA);assertEquals(userA,users.login(a.getUsername(),temp,"/user/login","127.0.0.1").getId());assertTrue(users.mustChangePassword(userA));users.changePassword(userA,temp,"Newpass123","Newpass123");assertFalse(users.mustChangePassword(userA));
        long noticeId=notices.save(null,"测试公告","仅用于集成测试","published",adminId);
        assertEquals("published",notices.publishedDetail(noticeId).getStatus());
        boolean listed=false;for(Notice n:notices.published(1,50).getItems())if(n.getId()==noticeId)listed=true;assertTrue(listed);
        notices.save(noticeId,"更新后的测试公告","更新后的公告正文，用于验证编辑。","published",adminId);
        assertEquals("更新后的测试公告",notices.publishedDetail(noticeId).getTitle());
        assertEquals("更新后的公告正文，用于验证编辑。",notices.publishedDetail(noticeId).getContent());
        notices.updateStatus(noticeId,"offline");assertThrows(ServiceException.class,()->notices.publishedDetail(noticeId));
        notices.updateStatus(noticeId,"published");assertEquals("published",notices.publishedDetail(noticeId).getStatus());
        notices.delete(noticeId);assertThrows(ServiceException.class,()->notices.publishedDetail(noticeId));
    }

    @Test void aiPreviewNormalizesCategoryAndAvoidsDuplicateKeywords() {
        String suffix=Long.toString(System.nanoTime(),36);
        RegisterDTO reg=new RegisterDTO();reg.setUsername("it_ai_"+suffix);reg.setNickname("AI测试用户");reg.setPassword("Test1234");reg.setConfirmPassword("Test1234");long userId=users.register(reg).getId();
        ItemPublishDTO dto=publish("LOST",userId,"黑色蓝牙耳机","今天下午在图书馆三楼靠窗座位丢失黑色蓝牙耳机，带充电盒，盒上有蓝色贴纸，右耳有轻微划痕。","三楼靠窗座位",LocalDateTime.now().minusMinutes(10));
        dto.setCategoryId(null);dto.setColor("黑色");dto.setBrand("索尼");
        String raw="{\"categorySuggestions\":[{\"categoryId\":\"electronics\",\"categoryName\":\"电子产品\",\"reason\":\"电子类\"}],\"keywords\":[\"蓝牙耳机\",\"索尼\",\"黑色\",\"充电盒\",\"蓝色贴纸\",\"右耳划痕\",\"图书馆三楼\",\"靠窗座位\",\"电子\"],\"missingFields\":[\"描述\",\"颜色\",\"品牌\",\"时间\"],\"matchScore\":95}";
        StaticAiClient client=new StaticAiClient(raw);
        OperationLogService aiLogs=new OperationLogService(tx);
        AiService smart=new AiService(tx,client,new AiFallbackHandler(),aiLogs,new RuleMatchService(tx,aiLogs));
        AiResultVO result=smart.previewItem(userId,dto);
        assertFalse(result.getDegraded());
        assertEquals("电子设备",result.getCategorySuggestion());
        assertEquals(Long.valueOf(2L),result.getCategoryId());
        assertTrue(result.getMissingFields().isEmpty(),String.valueOf(result.getMissingFields()));
        assertEquals(Arrays.asList("充电盒","蓝色贴纸","右耳划痕"),result.getKeywords());
        assertTrue(client.lastPrompt.contains("可用分类"));
        assertTrue(client.lastPrompt.contains("2=电子设备"));
        assertTrue(client.lastPrompt.contains("校园地点=图书馆"));
        assertFalse(client.lastPrompt.contains("13800001234"));

        StaticAiClient unknown=new StaticAiClient("{\"categorySuggestions\":[{\"categoryId\":\"unknown\",\"categoryName\":\"外星科技\"}],\"keywords\":[\"耳机\"],\"missingFields\":[]}");
        AiService unknownAi=new AiService(tx,unknown,new AiFallbackHandler(),aiLogs,new RuleMatchService(tx,aiLogs));
        AiResultVO unmatched=unknownAi.previewItem(userId,dto);
        assertNull(unmatched.getCategoryId());
        assertNull(unmatched.getCategorySuggestion());
    }

    private static class StaticAiClient implements AiClient {
        private final String content;private String lastPrompt;
        private StaticAiClient(String content){this.content=content;}
        public AiClientResponse chat(String scenario,String systemPrompt,String userPrompt){lastPrompt=userPrompt;return AiClientResponse.success(content,5L,"stub-model");}
        public String getModelName(){return "stub-model";}
    }
    @Test void itemEditLoadsPrefilledFieldsForOwnerOnly() {
        String suffix=Long.toString(System.nanoTime(),36);
        RegisterDTO reg=new RegisterDTO();reg.setUsername("it_ep_"+suffix);reg.setNickname("编辑测试用户");reg.setPassword("Test1234");reg.setConfirmPassword("Test1234");long userId=users.register(reg).getId();
        ItemPublishDTO create=publish("LOST",userId,"编辑前标题","编辑前的详细描述，用于验证编辑页回显。","图书馆二楼",LocalDateTime.now().minusMinutes(30));create.setColor("白色");create.setBrand("测试牌");create.setContactInfo("13800001234");
        long itemId=items.publish(userId,create,"/item/publish","127.0.0.1");
        com.lzh.model.Item loaded=items.editable(userId,itemId);
        assertEquals("编辑前标题",loaded.getTitle());assertEquals("编辑前的详细描述，用于验证编辑页回显。",loaded.getDescription());assertEquals("13800001234",loaded.getContactInfo());assertEquals("白色",loaded.getColor());assertEquals("测试牌",loaded.getBrand());assertEquals("图书馆二楼",loaded.getLocationDetail());
        ServiceException forbidden=assertThrows(ServiceException.class,()->items.editable(adminId,itemId));assertEquals(403,forbidden.getHttpStatus());
        ItemPublishDTO update=publish("LOST",userId,"编辑后标题","编辑后的详细描述已补充独有特征。","图书馆三楼",LocalDateTime.now().minusMinutes(20));update.setItemId(itemId);update.setColor("黑色");update.setBrand("索尼");update.setContactInfo("13900005678");
        items.edit(userId,update,"/item/publish","127.0.0.1");
        com.lzh.model.Item updated=items.editable(userId,itemId);
        assertEquals("编辑后标题",updated.getTitle());assertEquals("编辑后的详细描述已补充独有特征。",updated.getDescription());assertEquals("13900005678",updated.getContactInfo());assertEquals("黑色",updated.getColor());assertEquals("索尼",updated.getBrand());assertEquals("图书馆三楼",updated.getLocationDetail());assertEquals(Constants.ITEM_PENDING,updated.getStatus());
    }
    private ItemPublishDTO publish(String type,long user,String title,String description,String detail,LocalDateTime time){ItemPublishDTO d=new ItemPublishDTO();d.setItemType(type);d.setCategoryId(2L);d.setLocationId(2L);d.setLocationDetail(detail);d.setTitle(title);d.setDescription(description);d.setEventTime(time);d.setColor("黑色");d.setBrand("测试牌");d.setContactInfo("13800001234");d.setImages(new ArrayList<>());return d;}
    private String status(long id){ItemDao dao=new ItemDao();return tx.read(c->{try{return dao.findById(c,id,false).getStatus();}catch(Exception e){throw new RuntimeException(e);}});}
    private long maxId(String table){return tx.read(c->{try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT COALESCE(MAX(id),0) FROM "+table)){r.next();return r.getLong(1);}});}
    private static class FailingAiClient implements AiClient {public AiClientResponse chat(String scenario,String systemPrompt,String userPrompt){return AiClientResponse.failure("mock unavailable",5L,"mock");}public String getModelName(){return "mock";}}
}
