package com.lzh.service;

import com.lzh.common.*;
import com.lzh.dao.ItemDao;
import com.lzh.dao.MatchDao;
import com.lzh.model.Item;
import com.lzh.model.MatchRecord;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.*;

public class RuleMatchService {
    private final TransactionManager tx; private final ItemDao itemDao=new ItemDao(); private final MatchDao matchDao=new MatchDao(); private final OperationLogService logs;
    public RuleMatchService(TransactionManager tx,OperationLogService logs){this.tx=tx;this.logs=logs;}

    public MatchRecord score(Item lost,Item found){
        if(lost==null||found==null)throw new IllegalArgumentException("匹配物品不能为空");
        if(Objects.equals(lost.getItemType(),found.getItemType()))throw new IllegalArgumentException("只能匹配失物与拾物");
        int category=Objects.equals(lost.getCategoryId(),found.getCategoryId())?25:0;
        int location=scoreLocation(lost,found);
        int time=scoreTime(lost,found);
        int color=equalsNormalized(lost.getColor(),found.getColor())?10:0;
        int brand=equalsNormalized(lost.getBrand(),found.getBrand())?15:0;
        double keyword=round(keywordSimilarity(lost.getKeywords(),found.getKeywords())*15.0,2);
        double total=round(category+location+time+color+brand+keyword,2);
        MatchRecord record=new MatchRecord(); record.setLostItemId("LOST".equals(lost.getItemType())?lost.getId():found.getId()); record.setFoundItemId("FOUND".equals(found.getItemType())?found.getId():lost.getId());
        record.setMatchScore(BigDecimal.valueOf(total)); record.setSource("rule"); record.setStatus("pending");
        record.setMatchReason("分类"+category+"/25，地点"+location+"/20，时间"+time+"/15，颜色"+color+"/10，品牌"+brand+"/15，关键词"+keyword+"/15");
        return record;
    }

    public List<MatchRecord> generateCandidates(long actorId,long itemId,String requestUri,String ipAddress){
        return tx.transaction(c->{
            Item source=itemDao.findById(c,itemId,false);if(source==null)throw new ServiceException(404,"NOT_FOUND","物品不存在");
            if(!(Constants.ITEM_PUBLISHED.equals(source.getStatus())||Constants.ITEM_MATCHED.equals(source.getStatus())))throw new ServiceException(409,"INVALID_STATE","仅已发布物品可生成匹配候选");
            List<MatchRecord> scored=new ArrayList<>();
            for(Item candidate:itemDao.findMatchCandidates(c,source,200)){MatchRecord record=score(source,candidate);if(record.getMatchScore().doubleValue()>0)scored.add(record);}
            scored.sort((a,b)->b.getMatchScore().compareTo(a.getMatchScore()));
            List<MatchRecord> saved=new ArrayList<>();
            for(int i=0;i<Math.min(Constants.AI_CANDIDATE_LIMIT,scored.size());i++){MatchRecord r=scored.get(i);r.setId(matchDao.upsert(c,r));saved.add(r);}
            logs.record(c,actorId,"MATCH_GENERATE","ITEM",itemId,requestUri,ipAddress,"success",OperationLogService.detail("candidates",saved.size()));return saved;
        });
    }

    public double keywordSimilarity(String leftJson,String rightJson){Set<String> left=new HashSet<>(keywords(leftJson));Set<String> right=new HashSet<>(keywords(rightJson));if(left.isEmpty()||right.isEmpty())return 0;Set<String> intersection=new HashSet<>(left);intersection.retainAll(right);Set<String> union=new HashSet<>(left);union.addAll(right);return union.isEmpty()?0:(double)intersection.size()/union.size();}
    public List<String> keywords(String json){if(json==null||json.trim().isEmpty())return Collections.emptyList();try{com.fasterxml.jackson.databind.JsonNode n=JsonUtil.readTree(json);if(n.isArray()){List<String> r=new ArrayList<>();for(com.fasterxml.jackson.databind.JsonNode x:n)if(!x.asText().trim().isEmpty())r.add(x.asText().trim().toLowerCase(Locale.ROOT));return r;}}catch(Exception ignored){}return Collections.emptyList();}
    private int scoreLocation(Item a,Item b){String da=normalize(a.getLocationDetail()),db=normalize(b.getLocationDetail());if(Objects.equals(a.getLocationId(),b.getLocationId())){if(da.isEmpty()&&db.isEmpty())return 20;if(da.equals(db))return 20;if(!da.isEmpty()&&!db.isEmpty()&&(da.contains(db)||db.contains(da)))return 15;return 12;}if(!da.isEmpty()&&!db.isEmpty()&&(da.contains(db)||db.contains(da)))return 10;return 0;}
    private int scoreTime(Item a,Item b){if(a.getEventTime()==null||b.getEventTime()==null)return 0;long hours=Math.abs(Duration.between(a.getEventTime(),b.getEventTime()).toHours());if(hours<=24)return 15;if(hours<=72)return 9;if(hours<=168)return 4;return 0;}
    private boolean equalsNormalized(String a,String b){String x=normalize(a),y=normalize(b);return !x.isEmpty()&&x.equals(y);}
    private String normalize(String v){return v==null?"":v.trim().toLowerCase(Locale.ROOT).replaceAll("[\\s\\p{Punct}，。；、]+","");}
    private double round(double value,int scale){return BigDecimal.valueOf(value).setScale(scale,RoundingMode.HALF_UP).doubleValue();}
}
