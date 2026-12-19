package com.lzh.service;

import com.lzh.common.*;
import com.lzh.dao.ItemDao;
import com.lzh.dao.MatchDao;
import com.lzh.model.Item;
import com.lzh.model.MatchRecord;

public class MatchService {
    private final TransactionManager tx; private final MatchDao matchDao=new MatchDao(); private final ItemDao itemDao=new ItemDao(); private final OperationLogService logs; private final RuleMatchService ruleMatchService;
    public MatchService(TransactionManager tx,OperationLogService logs,RuleMatchService ruleMatchService){this.tx=tx;this.logs=logs;this.ruleMatchService=ruleMatchService;}
    public java.util.List<MatchRecord> generate(long actorId,long itemId,String uri,String ip){return ruleMatchService.generateCandidates(actorId,itemId,uri,ip);}
    public PageResult<MatchRecord> list(String status,int page,int pageSize){int p=Math.max(1,page),s=Math.max(1,Math.min(50,pageSize));return tx.read(c->new PageResult<>(matchDao.list(c,status,(p-1)*s,s),p,s,matchDao.count(c,status)));}
    public void confirm(long adminId,long matchId,String uri,String ip){tx.transaction(c->{MatchRecord m=matchDao.findById(c,matchId);if(m==null)throw new ServiceException(404,"NOT_FOUND","匹配记录不存在");if(!"pending".equals(m.getStatus()))throw new ServiceException(409,"INVALID_STATE","仅待确认匹配可确认");Item lost=itemDao.findById(c,m.getLostItemId(),false);Item found=itemDao.findById(c,m.getFoundItemId(),false);if(lost==null||found==null||!"LOST".equals(lost.getItemType())||!"FOUND".equals(found.getItemType()))throw new ServiceException(409,"INVALID_MATCH","匹配物品类型不正确");if(!isMatchable(lost.getStatus())||!isMatchable(found.getStatus()))throw new ServiceException(409,"INVALID_STATE","关联物品当前不可匹配");matchDao.confirm(c,matchId,adminId);if(Constants.ITEM_PUBLISHED.equals(lost.getStatus()))itemDao.updateStatusSimple(c,lost.getId(),Constants.ITEM_MATCHED);if(Constants.ITEM_PUBLISHED.equals(found.getStatus()))itemDao.updateStatusSimple(c,found.getId(),Constants.ITEM_MATCHED);matchDao.supersedeOtherPending(c,lost.getId(),found.getId(),matchId);logs.record(c,adminId,"MATCH_CONFIRM","MATCH",matchId,uri,ip,"success",OperationLogService.detail("lostItemId",lost.getId(),"foundItemId",found.getId()));return null;});}
    public void reject(long adminId,long matchId,String reason,String uri,String ip){String valid=ValidationUtil.required(reason,"驳回原因",500);tx.transaction(c->{MatchRecord m=matchDao.findById(c,matchId);if(m==null)throw new ServiceException(404,"NOT_FOUND","匹配记录不存在");if(!"pending".equals(m.getStatus()))throw new ServiceException(409,"INVALID_STATE","仅待确认匹配可驳回");matchDao.updateStatus(c,matchId,"rejected",adminId);logs.record(c,adminId,"MATCH_REJECT","MATCH",matchId,uri,ip,"success",OperationLogService.detail("reason",valid));return null;});}
    private boolean isMatchable(String status){return Constants.ITEM_PUBLISHED.equals(status)||Constants.ITEM_MATCHED.equals(status);}
}
