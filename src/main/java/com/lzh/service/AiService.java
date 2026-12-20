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
import java.util.*;

public class AiService {
    private final TransactionManager tx; private final AiClient client; private final AiPromptBuilder prompts=new AiPromptBuilder(); private final AiResponseParser parser=new AiResponseParser(); private final AiFallbackHandler fallback;
    private final AiCallLogDao callDao=new AiCallLogDao(); private final AiSuggestionDao suggestionDao=new AiSuggestionDao(); private final ItemDao itemDao=new ItemDao(); private final ClaimDao claimDao=new ClaimDao(); private final CommentDao commentDao=new CommentDao(); private final MatchDao matchDao=new MatchDao(); private final OperationLogService logs; private final RuleMatchService ruleMatch;
    public AiService(TransactionManager tx,AiClient client,AiFallbackHandler fallback,OperationLogService logs,RuleMatchService ruleMatch){this.tx=tx;this.client=client;this.fallback=fallback;this.logs=logs;this.ruleMatch=ruleMatch;}

    public AiResultVO previewItem(Long userId,ItemPublishDTO dto){
        String context=AiContextSanitizer.sanitize("物品类型="+dto.getItemType()+"；标题="+safe(dto.getTitle())+"；描述="+safe(dto.getDescription())+"；颜色="+safe(dto.getColor())+"；品牌="+safe(dto.getBrand())+"；时间="+dto.getEventTime(),4000);
        CallOutcome call=call(userId,"ITEM_CLASSIFICATION",context);
        if(call.success){try{return parser.parse(call.content,"ITEM_CLASSIFICATION",client.getModelName());}catch(Exception ignored){}}
        AiResultVO result=fallback.completeness(dto);result.setScenario("ITEM_CLASSIFICATION");result.setRiskReason(call.error);return result;
    }

    public AiResultVO analyzeItem(long userId,long itemId,String uri,String ip){
        Item item=tx.read(c->{Item i=itemDao.findById(c,itemId,false);if(i==null)throw new ServiceException(404,"NOT_FOUND","物品不存在");return i;});
        String context=itemContext(item);CallOutcome call=call(userId,"ITEM_CLASSIFICATION",context);
        AiResultVO result=null;if(call.success){try{result=parser.parse(call.content,"ITEM_CLASSIFICATION",client.getModelName());}catch(Exception ignored){}}
        if(result==null){result=fallback.completeness(toDto(item));result.setScenario("ITEM_CLASSIFICATION");result.setRiskReason(call.error);}
        final AiResultVO finalResult=result;
        tx.transaction(c->{
            if(call.success&&(finalResult.getCategoryId()!=null||!finalResult.getKeywords().isEmpty())){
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

    private CallOutcome call(Long userId,String scenario,String context){AiClientResponse response=client.chat(scenario,prompts.systemPrompt(),prompts.userPrompt(scenario,context));AiCallLog log=new AiCallLog();log.setUserId(userId);log.setScenario(scenario);log.setModelName(response.getModelName());log.setDurationMs(response.getDurationMs());log.setStatus(response.isSuccess()?"success":"failure");log.setDegraded(!response.isSuccess());log.setErrorMessage(response.isSuccess()?null:truncate(response.getErrorMessage(),1000));tx.transaction(c->{callDao.insert(c,log);return null;});return new CallOutcome(response.isSuccess(),response.getContent(),response.getErrorMessage());}
    private String itemContext(Item i){return AiContextSanitizer.sanitize("物品类型="+i.getItemType()+"；分类ID="+i.getCategoryId()+"；地点ID="+i.getLocationId()+"；具体位置="+safe(i.getLocationDetail())+"；标题="+i.getTitle()+"；描述="+i.getDescription()+"；颜色="+safe(i.getColor())+"；品牌="+safe(i.getBrand())+"；时间="+i.getEventTime(),5000);}
    private ItemPublishDTO toDto(Item i){ItemPublishDTO d=new ItemPublishDTO();d.setItemType(i.getItemType());d.setTitle(i.getTitle());d.setDescription(i.getDescription());d.setColor(i.getColor());d.setBrand(i.getBrand());d.setEventTime(i.getEventTime());d.setLocationId(i.getLocationId());return d;}
    private String normalizeRisk(String v){String x=v==null?"":v.trim().toLowerCase();return Arrays.asList("low","medium","high").contains(x)?x:"medium";}
    private String safe(String v){return v==null?"":v;}
    private String truncate(String v,int max){return v==null||v.length()<=max?v:v.substring(0,max);}
    private static class CallOutcome {final boolean success;final String content;final String error;CallOutcome(boolean s,String c,String e){success=s;content=c;error=e;}}
}
