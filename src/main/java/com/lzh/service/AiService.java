package com.lzh.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.lzh.ai.*;
import com.lzh.common.*;
import com.lzh.dao.*;
import com.lzh.dto.ClaimDTO;
import com.lzh.dto.ItemPublishDTO;
import com.lzh.model.*;
import com.lzh.vo.AiResultVO;
import com.lzh.vo.ClaimRiskVO;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;

public class AiService {
    private final TransactionManager tx; private final AiClient client; private final AiPromptBuilder prompts=new AiPromptBuilder(); private final AiResponseParser parser=new AiResponseParser(); private final AiFallbackHandler fallback;
    private final AiCallLogDao callDao=new AiCallLogDao(); private final AiSuggestionDao suggestionDao=new AiSuggestionDao(); private final ItemDao itemDao=new ItemDao(); private final ClaimDao claimDao=new ClaimDao(); private final CommentDao commentDao=new CommentDao(); private final MatchDao matchDao=new MatchDao(); private final OperationLogService logs; private final RuleMatchService ruleMatch; private final CategoryDao categoryDao=new CategoryDao(); private final LocationDao locationDao=new LocationDao();
    public AiService(TransactionManager tx,AiClient client,AiFallbackHandler fallback,OperationLogService logs,RuleMatchService ruleMatch){this.tx=tx;this.client=client;this.fallback=fallback;this.logs=logs;this.ruleMatch=ruleMatch;}

    public AiResultVO previewItem(Long userId,ItemPublishDTO dto){
        String context=tx.read(c->previewContext(c,dto));
        CallOutcome call=call(userId,"ITEM_CLASSIFICATION",context);
        AiResultVO result=null;
        if(call.success){try{result=refineClassification(parser.parse(call.content,"ITEM_CLASSIFICATION",client.getModelName()),dto);}catch(Exception ignored){}}
        if(result==null){result=fallback.completeness(dto);result.setScenario("ITEM_CLASSIFICATION");result.setRiskReason(call.error);result=refineClassification(result,dto);}
        return result;
    }

    public AiResultVO analyzeItem(long userId,long itemId,String uri,String ip){
        final Item[] holder={null};final String[] ctx={null};
        tx.read(c->{Item i=itemDao.findById(c,itemId,false);if(i==null)throw new ServiceException(404,"NOT_FOUND","物品不存在");holder[0]=i;ctx[0]=classificationContext(c,i);return null;});
        CallOutcome call=call(userId,"ITEM_CLASSIFICATION",ctx[0]);
        ItemPublishDTO dto=toDto(holder[0]);
        AiResultVO result=null;if(call.success){try{result=refineClassification(parser.parse(call.content,"ITEM_CLASSIFICATION",client.getModelName()),dto);}catch(Exception ignored){}}
        if(result==null){result=fallback.completeness(dto);result.setScenario("ITEM_CLASSIFICATION");result.setRiskReason(call.error);result=refineClassification(result,dto);}
        final AiResultVO finalResult=result;
        tx.transaction(c->{
            if(!finalResult.getDegraded()&&(finalResult.getCategoryId()!=null||!finalResult.getKeywords().isEmpty())){
                AiSuggestion s=new AiSuggestion();s.setScenario("ITEM_CLASSIFICATION");s.setTargetType("ITEM");s.setTargetId(itemId);
                Map<String,Object> category=new LinkedHashMap<>();category.put("categoryId",finalResult.getCategoryId());category.put("categoryName",finalResult.getCategorySuggestion());
                s.setCategorySuggestions(JsonUtil.toJson(Collections.singletonList(category)));s.setKeywords(JsonUtil.toJson(finalResult.getKeywords()));
                s.setStatus(Constants.AI_PENDING);s.setModelName(client.getModelName());s.setDegraded(false);suggestionDao.insert(c,s);
            }
            AiSuggestion info=new AiSuggestion();info.setScenario("ITEM_COMPLETENESS");info.setTargetType("ITEM");info.setTargetId(itemId);info.setMissingFields(JsonUtil.toJson(finalResult.getMissingFields()));info.setStatus(Constants.AI_INFORMATIONAL);info.setModelName(finalResult.getDegraded()?"rule-fallback":client.getModelName());info.setDegraded(finalResult.getDegraded());suggestionDao.insert(c,info);
            logs.record(c,userId,"AI_ITEM_ANALYSIS","ITEM",itemId,uri,ip,"success",OperationLogService.detail("degraded",finalResult.getDegraded()));return null;
        });
        return result;
    }

    public AiResultVO rerankMatches(long adminId,long itemId,String uri,String ip){
        List<MatchRecord> records=ruleMatch.generateCandidates(adminId,itemId,uri,ip);
        AiResultVO empty=new AiResultVO();empty.setScenario("MATCH_RECOMMENDATION");empty.setRecommendedItemIds(new ArrayList<>());
        if(records.isEmpty()){empty.setModelName("rule-fallback");empty.setDegraded(true);empty.setMatchReason("暂无达到规则的候选物品");return empty;}
        final Item[] sourceHolder={null};final Map<Long,Item> partnerItems=new LinkedHashMap<>();
        tx.read(c->{sourceHolder[0]=itemDao.findById(c,itemId,false);for(MatchRecord m:records){long other=m.getLostItemId()==itemId?m.getFoundItemId():m.getLostItemId();partnerItems.put(m.getId(),itemDao.findById(c,other,false));}return null;});
        StringBuilder context=new StringBuilder(itemContext(sourceHolder[0])).append("\n规则候选：");
        for(MatchRecord m:records){Item partner=partnerItems.get(m.getId());context.append("matchRecordId=").append(m.getId()).append(",itemId=").append(partner.getId()).append(",规则分=").append(m.getMatchScore()).append(",标题=").append(AiContextSanitizer.sanitize(partner.getTitle(),80)).append(",描述=").append(AiContextSanitizer.sanitize(partner.getDescription(),180)).append("；");}
        CallOutcome call=call(adminId,"MATCH_RECOMMENDATION",context.toString());AiResultVO result=null;if(call.success){try{result=parser.parse(call.content,"MATCH_RECOMMENDATION",client.getModelName());}catch(Exception ignored){}}
        MatchRecord top=records.get(0);List<Long> orderedMatches=new ArrayList<>();
        if(result!=null){for(Long recommendedItemId:result.getRecommendedItemIds()){MatchRecord matched=findRecommendedMatch(records,partnerItems,recommendedItemId,orderedMatches);if(matched!=null){orderedMatches.add(matched.getId());if(top==records.get(0)||!orderedMatches.contains(top.getId()))top=matched;}}}
        if(orderedMatches.isEmpty()||result==null){result=new AiResultVO();result.setScenario("MATCH_RECOMMENDATION");result.setModelName("rule-fallback");result.setDegraded(true);result.setMatchScore(top.getMatchScore());result.setMatchReason(top.getMatchReason());for(MatchRecord m:records)orderedMatches.add(m.getId());top=records.get(0);}else{orderedMatches.remove(top.getId());orderedMatches.add(0,top.getId());result.setMatchScore(top.getMatchScore());if(result.getMatchReason()==null||result.getMatchReason().trim().isEmpty())result.setMatchReason("AI 对规则候选进行了语义排序");}
        result.setRecommendedItemIds(orderedMatches);
        final MatchRecord selected=top;final AiResultVO finalResult=result;
        tx.transaction(c->{AiSuggestion s=new AiSuggestion();s.setScenario("MATCH_RECOMMENDATION");s.setTargetType("MATCH");s.setTargetId(selected.getId());s.setMatchScore(finalResult.getMatchScore());s.setMatchReason(truncate(finalResult.getMatchReason(),2000));s.setRecommendations(JsonUtil.toJson(orderedMatches));s.setStatus(Constants.AI_PENDING);s.setModelName(finalResult.getDegraded()?"rule-fallback":client.getModelName());s.setDegraded(finalResult.getDegraded());suggestionDao.insert(c,s);logs.record(c,adminId,"AI_MATCH_RECOMMENDATION","ITEM",itemId,uri,ip,"success",OperationLogService.detail("degraded",finalResult.getDegraded(),"candidates",orderedMatches.size()));return null;});
        return result;
    }

    static MatchRecord findRecommendedMatch(List<MatchRecord> records,Map<Long,Item> partnerItems,Long recommendedItemId,List<Long> orderedMatches){
        for(MatchRecord m:records){
            Item partner=partnerItems.get(m.getId());
            if(partner!=null&&Objects.equals(partner.getId(),recommendedItemId)&&!orderedMatches.contains(m.getId()))return m;
        }
        return null;
    }

    public ClaimRiskVO assessClaim(long adminId,long claimId,String uri,String ip){
        final Claim[] holder={null};final Item[] itemHolder={null};
        tx.read(c->{holder[0]=claimDao.findById(c,claimId);if(holder[0]==null)throw new ServiceException(404,"NOT_FOUND","认领申请不存在");itemHolder[0]=itemDao.findById(c,holder[0].getItemId(),false);if(itemHolder[0]==null)throw new ServiceException(404,"NOT_FOUND","物品不存在");return null;});
        Claim claim=holder[0];Item item=itemHolder[0];ClaimDTO dto=new ClaimDTO();dto.setItemId(item.getId());dto.setClaimReason(claim.getClaimReason());dto.setProofText(claim.getProofText());
        String context=AiContextSanitizer.sanitize("认领说明="+claim.getClaimReason()+"；证明描述="+claim.getProofText()+"；物品标题="+item.getTitle()+"；物品描述="+item.getDescription()+"；颜色="+safe(item.getColor())+"；品牌="+safe(item.getBrand()),5000);
        CallOutcome call=call(adminId,"CLAIM_RISK",context);AiResultVO result=null;if(call.success){try{result=parser.parse(call.content,"CLAIM_RISK",client.getModelName());}catch(Exception ignored){}}
        if(result==null||result.getRiskLevel()==null){result=fallback.claimRisk(dto,item.getTitle()+" "+item.getDescription()+" "+safe(item.getColor())+" "+safe(item.getBrand()));}
        final String level=normalizeRisk(result.getRiskLevel());final String reason=result.getRiskReason()==null?"规则辅助评估":result.getRiskReason();final boolean degraded=result.getDegraded();
        tx.transaction(c->{claimDao.updateRisk(c,claimId,level,truncate(reason,1000));AiSuggestion s=new AiSuggestion();s.setScenario("CLAIM_RISK");s.setTargetType("CLAIM");s.setTargetId(claimId);s.setRiskLevel(level);s.setRiskReason(truncate(reason,1000));s.setStatus(Constants.AI_INFORMATIONAL);s.setModelName(degraded?"rule-fallback":client.getModelName());s.setDegraded(degraded);suggestionDao.insert(c,s);logs.record(c,adminId,"AI_CLAIM_RISK","CLAIM",claimId,uri,ip,"success",OperationLogService.detail("riskLevel",level,"degraded",degraded));return null;});
        return new ClaimRiskVO(claimId,level,reason,degraded);
    }

    public AiResultVO commentRisk(long userId,long commentId,String uri,String ip){
        Comment comment=tx.read(c->{Comment v=commentDao.findById(c,commentId);if(v==null)throw new ServiceException(404,"NOT_FOUND","留言不存在");return v;});
        CallOutcome call=call(userId,"COMMENT_RISK",AiContextSanitizer.sanitize(comment.getContent(),2000));AiResultVO result=null;if(call.success){try{result=parser.parse(call.content,"COMMENT_RISK",client.getModelName());}catch(Exception ignored){}}
        if(result==null||result.getRiskLevel()==null)result=fallback.commentRisk(comment.getContent());
        final AiResultVO finalResult=result;
        tx.transaction(c->{AiSuggestion s=new AiSuggestion();s.setScenario("COMMENT_RISK");s.setTargetType("COMMENT");s.setTargetId(commentId);s.setRiskLevel(normalizeRisk(finalResult.getRiskLevel()));s.setRiskReason(finalResult.getRiskReason());s.setSensitiveWords(JsonUtil.toJson(finalResult.getSensitiveWords()));s.setStatus(Constants.AI_INFORMATIONAL);s.setModelName(finalResult.getDegraded()?"rule-fallback":client.getModelName());s.setDegraded(finalResult.getDegraded());suggestionDao.insert(c,s);logs.record(c,userId,"AI_COMMENT_RISK","COMMENT",commentId,uri,ip,"success",OperationLogService.detail("degraded",finalResult.getDegraded()));return null;});
        return result;
    }

    public AiResultVO recommend(long userId,String uri,String ip){
        List<Item> candidates=tx.read(c->itemDao.listRecommendationCandidates(c,userId,30));AiResultVO result=new AiResultVO();result.setScenario("RECOMMENDATION");
        StringBuilder context=new StringBuilder("候选物品：");
        for(int i=0;i<Math.min(20,candidates.size());i++){Item x=candidates.get(i);context.append("ID=").append(x.getId()).append(",类型=").append(x.getItemType()).append(",标题=").append(AiContextSanitizer.sanitize(x.getTitle(),80)).append("；");}
        CallOutcome call=call(userId,"RECOMMENDATION",context.toString());if(call.success){try{result=parser.parse(call.content,"RECOMMENDATION",client.getModelName());}catch(Exception ignored){}}
        if(result.getRecommendedItemIds().isEmpty()){result.setScenario("RECOMMENDATION");result.setModelName("rule-fallback");result.setDegraded(true);for(int i=0;i<Math.min(5,candidates.size());i++)result.getRecommendedItemIds().add(candidates.get(i).getId());}
        final AiResultVO finalResult=result;
        tx.transaction(c->{AiSuggestion s=new AiSuggestion();s.setScenario("RECOMMENDATION");s.setTargetType("USER");s.setTargetId(userId);s.setRecommendations(JsonUtil.toJson(finalResult.getRecommendedItemIds()));s.setStatus(Constants.AI_INFORMATIONAL);s.setModelName(finalResult.getDegraded()?"rule-fallback":client.getModelName());s.setDegraded(finalResult.getDegraded());suggestionDao.insert(c,s);logs.record(c,userId,"AI_RECOMMENDATION","USER",userId,uri,ip,"success",OperationLogService.detail("degraded",finalResult.getDegraded()));return null;});
        return result;
    }

    public PageResult<AiCallLog> callLogs(int page,int pageSize){int p=Math.max(1,page),s=Math.max(1,Math.min(50,pageSize));return tx.read(c->new PageResult<>(callDao.list(c,(p-1)*s,s),p,s,callDao.count(c)));}
    public PageResult<AiSuggestion> suggestions(String status,int page,int pageSize){int p=Math.max(1,page),s=Math.max(1,Math.min(50,pageSize));return tx.read(c->new PageResult<>(suggestionDao.list(c,status,(p-1)*s,s),p,s,suggestionDao.count(c,status)));}

    public void reviewSuggestion(long adminId,long suggestionId,boolean adopt,String reason,String uri,String ip){
        String validReason=ValidationUtil.optional(reason,500,"审核说明");if(!adopt&&validReason==null)throw new ServiceException(400,"VALIDATION_ERROR","驳回 AI 建议必须填写原因");
        tx.transaction(c->{AiSuggestion s=suggestionDao.findById(c,suggestionId);if(s==null)throw new ServiceException(404,"NOT_FOUND","AI 建议不存在");if(!Constants.AI_PENDING.equals(s.getStatus()))throw new ServiceException(409,"INVALID_STATE","仅待确认正式建议可以采纳或驳回");
            if(adopt){if("ITEM_CLASSIFICATION".equals(s.getScenario()))applyClassification(c,s);else if("MATCH_RECOMMENDATION".equals(s.getScenario()))applyMatch(c,s,adminId);else throw new ServiceException(400,"INVALID_OPERATION","该辅助建议不需要单独采纳");suggestionDao.markReviewed(c,suggestionId,adminId,Constants.AI_ADOPTED,validReason);}
            else suggestionDao.markReviewed(c,suggestionId,adminId,Constants.AI_REJECTED,validReason);
            logs.record(c,adminId,"AI_SUGGESTION_REVIEW","AI_SUGGESTION",suggestionId,uri,ip,"success",OperationLogService.detail("decision",adopt?"adopted":"rejected"));return null;});
    }

    private void applyClassification(java.sql.Connection c,AiSuggestion s)throws Exception{Long categoryId=null;if(s.getCategorySuggestions()!=null){JsonNode a=JsonUtil.readTree(s.getCategorySuggestions());if(a.isArray()&&a.size()>0&&a.get(0).has("categoryId")&&!a.get(0).get("categoryId").isNull())categoryId=a.get(0).get("categoryId").asLong();}if(itemDao.updateFormalFields(c,s.getTargetId(),categoryId,s.getKeywords(),null)==0)throw new ServiceException(404,"NOT_FOUND","目标物品不存在");}
    private void applyMatch(java.sql.Connection c,AiSuggestion s,long adminId)throws Exception{MatchRecord m=matchDao.findById(c,s.getTargetId());if(m==null||!"pending".equals(m.getStatus()))throw new ServiceException(409,"INVALID_STATE","匹配记录不可确认");Item a=itemDao.findById(c,m.getLostItemId(),false),b=itemDao.findById(c,m.getFoundItemId(),false);if(a==null||b==null)throw new ServiceException(404,"NOT_FOUND","匹配物品不存在");matchDao.applyAiRecommendation(c,m.getId(),s.getMatchScore(),s.getMatchReason());matchDao.confirm(c,m.getId(),adminId);if(Constants.ITEM_PUBLISHED.equals(a.getStatus()))itemDao.updateStatusSimple(c,a.getId(),Constants.ITEM_MATCHED);if(Constants.ITEM_PUBLISHED.equals(b.getStatus()))itemDao.updateStatusSimple(c,b.getId(),Constants.ITEM_MATCHED);matchDao.supersedeOtherPending(c,a.getId(),b.getId(),m.getId());}

    private String previewContext(Connection c,ItemPublishDTO dto)throws SQLException{
        StringBuilder sb=new StringBuilder();sb.append(categoryOptions(c));
        sb.append("；物品类型=").append(display(dto.getItemType()));
        sb.append("；标题=").append(display(dto.getTitle()));
        sb.append("；详细描述=").append(display(dto.getDescription()));
        sb.append("；颜色=").append(display(dto.getColor()));
        sb.append("；品牌=").append(display(dto.getBrand()));
        sb.append("；丢失或拾取时间=").append(dto.getEventTime()==null?"未填写":dto.getEventTime());
        CampusLocation location=dto.getLocationId()==null?null:locationDao.findById(c,dto.getLocationId());
        sb.append("；校园地点=").append(dto.getLocationId()==null?"未填写":(location==null?String.valueOf(dto.getLocationId()):location.getName()));
        if(dto.getLocationDetail()!=null&&!dto.getLocationDetail().trim().isEmpty())sb.append("；具体位置=").append(dto.getLocationDetail());
        if(dto.getCategoryId()!=null){Category selected=categoryDao.findById(c,dto.getCategoryId());if(selected!=null)sb.append("；用户已选分类=").append(selected.getName());}
        return AiContextSanitizer.sanitize(sb.toString(),4000);
    }
    private String classificationContext(Connection c,Item i)throws SQLException{
        StringBuilder sb=new StringBuilder();sb.append(categoryOptions(c));
        Category current=i.getCategoryId()==null?null:categoryDao.findById(c,i.getCategoryId());
        sb.append("；当前分类=").append(current==null?"未填写":current.getName());
        CampusLocation location=i.getLocationId()==null?null:locationDao.findById(c,i.getLocationId());
        sb.append("；校园地点=").append(location==null?"未填写":location.getName());
        if(i.getLocationDetail()!=null&&!i.getLocationDetail().trim().isEmpty())sb.append("；具体位置=").append(i.getLocationDetail());
        sb.append("；物品类型=").append(display(i.getItemType()));
        sb.append("；标题=").append(display(i.getTitle()));
        sb.append("；描述=").append(display(i.getDescription()));
        sb.append("；颜色=").append(display(i.getColor()));
        sb.append("；品牌=").append(display(i.getBrand()));
        sb.append("；时间=").append(i.getEventTime()==null?"未填写":i.getEventTime());
        return AiContextSanitizer.sanitize(sb.toString(),5000);
    }
    private String categoryOptions(Connection c)throws SQLException{
        List<Category> categories=categoryDao.list(c,true);
        StringBuilder sb=new StringBuilder("可用分类（categoryId=名称）：");
        for(int i=0;i<categories.size();i++){if(i>0)sb.append("、");sb.append(categories.get(i).getId()).append('=').append(categories.get(i).getName());}
        return sb.toString();
    }
    private AiResultVO refineClassification(AiResultVO result,ItemPublishDTO dto){
        normalizeCategory(result);
        result.setMissingFields(fallback.completeness(dto).getMissingFields());
        result.setKeywords(refineKeywords(result.getKeywords(),dto,result.getCategorySuggestion()));
        return result;
    }
    private void normalizeCategory(AiResultVO result){
        Long id=result.getCategoryId();String name=result.getCategorySuggestion();
        if(id==null&&(name==null||name.trim().isEmpty()))return;
        List<Category> categories=tx.read(c->categoryDao.list(c,true));
        Category matched=null;
        if(name!=null&&!name.trim().isEmpty()){
            String expected=categoryKey(name);
            if(!expected.isEmpty())for(Category category:categories){if(expected.equals(categoryKey(category.getName()))){matched=category;break;}}
            if(matched==null&&!expected.isEmpty()){
                List<Category> candidates=new ArrayList<>();
                for(Category category:categories){String key=categoryKey(category.getName());if(!key.isEmpty()&&(key.contains(expected)||expected.contains(key)))candidates.add(category);}
                if(candidates.size()==1)matched=candidates.get(0);
            }
        }
        if(matched==null&&id!=null){for(Category category:categories){if(category.getId().equals(id)){matched=category;break;}}}
        result.setCategoryId(matched==null?null:matched.getId());
        result.setCategorySuggestion(matched==null?null:matched.getName());
    }
    private String categoryKey(String value){
        if(value==null)return "";
        String key=value.trim().toLowerCase().replaceAll("[\\s/／、，,·()（）\\[\\]【】]","");
        for(String suffix:new String[]{"用品","物品","设备","产品","器材","资料","箱包","饰品","类"}){
            if(key.length()>suffix.length()+1&&key.endsWith(suffix)){key=key.substring(0,key.length()-suffix.length());break;}
        }
        return key;
    }
    private List<String> refineKeywords(List<String> keywords,ItemPublishDTO dto,String categoryName){
        List<String> kept=new ArrayList<>();List<String> grounded=new ArrayList<>();
        if(keywords==null)return kept;
        String source=compact(dto.getTitle()+" "+dto.getDescription());
        String title=compact(dto.getTitle());
        String location="";
        if(dto.getLocationId()!=null){CampusLocation loc=tx.read(c->locationDao.findById(c,dto.getLocationId()));if(loc!=null)location=loc.getName();}
        String locationText=compact(location+" "+dto.getLocationDetail());
        Set<String> blocked=new HashSet<>();
        blocked.add(compact(dto.getColor()));blocked.add(compact(dto.getBrand()));blocked.add(compact(categoryName));
        for(String keyword:keywords){
            if(keyword==null)continue;
            String text=keyword.trim();String norm=compact(text);
            if(norm.length()<2||norm.length()>16||!grounded(norm,source))continue;
            if(!grounded.contains(text))grounded.add(text);
            if(blocked.contains(norm)||title.contains(norm))continue;
            if(!locationText.isEmpty()&&locationText.contains(norm))continue;
            if(!kept.contains(text)&&kept.size()<8)kept.add(text);
        }
        if(kept.isEmpty()){for(String text:grounded){if(kept.size()<6&&!kept.contains(text))kept.add(text);}}
        return kept;
    }
    private boolean grounded(String keyword,String source){
        if(keyword.length()<2||source.isEmpty())return false;
        if(keyword.length()==2)return source.contains(keyword);
        int total=keyword.length()-1,hit=0;
        for(int i=0;i<keyword.length()-1;i++)if(source.contains(keyword.substring(i,i+2)))hit++;
        return hit*2>=total;
    }
    private String compact(String value){return value==null?"":value.toLowerCase().replaceAll("[^\\p{IsHan}a-z0-9]","");}
    private String display(String value){return value==null||value.trim().isEmpty()?"未填写":value;}
    private CallOutcome call(Long userId,String scenario,String context){AiClientResponse response=client.chat(scenario,prompts.systemPrompt(),prompts.userPrompt(scenario,context));AiCallLog log=new AiCallLog();log.setUserId(userId);log.setScenario(scenario);log.setModelName(response.getModelName());log.setDurationMs(response.getDurationMs());log.setStatus(response.isSuccess()?"success":"failure");log.setDegraded(!response.isSuccess());log.setErrorMessage(response.isSuccess()?null:truncate(response.getErrorMessage(),1000));tx.transaction(c->{callDao.insert(c,log);return null;});return new CallOutcome(response.isSuccess(),response.getContent(),response.getErrorMessage());}
    private String itemContext(Item i){return AiContextSanitizer.sanitize("物品类型="+i.getItemType()+"；分类ID="+i.getCategoryId()+"；地点ID="+i.getLocationId()+"；具体位置="+safe(i.getLocationDetail())+"；标题="+i.getTitle()+"；描述="+i.getDescription()+"；颜色="+safe(i.getColor())+"；品牌="+safe(i.getBrand())+"；时间="+i.getEventTime(),5000);}
    private ItemPublishDTO toDto(Item i){ItemPublishDTO d=new ItemPublishDTO();d.setItemType(i.getItemType());d.setCategoryId(i.getCategoryId());d.setLocationId(i.getLocationId());d.setLocationDetail(i.getLocationDetail());d.setTitle(i.getTitle());d.setDescription(i.getDescription());d.setColor(i.getColor());d.setBrand(i.getBrand());d.setEventTime(i.getEventTime());return d;}
    private String normalizeRisk(String v){String x=v==null?"":v.trim().toLowerCase();return Arrays.asList("low","medium","high").contains(x)?x:"medium";}
    private String safe(String v){return v==null?"":v;}
    private String truncate(String v,int max){return v==null||v.length()<=max?v:v.substring(0,max);}
    private static class CallOutcome {final boolean success;final String content;final String error;CallOutcome(boolean s,String c,String e){success=s;content=c;error=e;}}
}
