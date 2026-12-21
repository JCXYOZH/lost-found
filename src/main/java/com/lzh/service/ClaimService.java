package com.lzh.service;

import com.lzh.ai.AiFallbackHandler;
import com.lzh.common.*;
import com.lzh.dao.*;
import com.lzh.dto.ClaimDTO;
import com.lzh.model.*;
import com.lzh.vo.AiResultVO;
import com.lzh.vo.ClaimRiskVO;

import java.sql.SQLIntegrityConstraintViolationException;

public class ClaimService {
    private final TransactionManager tx; private final ClaimDao claimDao=new ClaimDao(); private final ItemDao itemDao=new ItemDao();
    private final AiSuggestionDao aiDao=new AiSuggestionDao(); private final OperationLogService logs; private final AiFallbackHandler fallback;
    public ClaimService(TransactionManager tx,OperationLogService logs,AiFallbackHandler fallback){this.tx=tx;this.logs=logs;this.fallback=fallback;}

    public long submit(long userId,ClaimDTO dto,String requestUri,String ipAddress){
        if(dto.getItemId()==null)throw new ServiceException(400,"VALIDATION_ERROR","缺少物品编号");
        ClaimDTO valid=new ClaimDTO();valid.setItemId(dto.getItemId());valid.setClaimReason(ValidationUtil.required(dto.getClaimReason(),"认领说明",1000));valid.setProofText(ValidationUtil.required(dto.getProofText(),"证明描述",2000));
        AiResultVO risk=fallback.claimRisk(valid,"");
        try{return tx.transaction(c->{
            Item item=itemDao.findById(c,valid.getItemId(),false);
            if(item==null||!(Constants.ITEM_PUBLISHED.equals(item.getStatus())||Constants.ITEM_MATCHED.equals(item.getStatus())))throw new ServiceException(409,"INVALID_STATE","当前物品不可申请认领");
            if(item.getUserId()==userId)throw new ServiceException(400,"INVALID_OPERATION","不能认领自己发布的物品");
            if(claimDao.findActive(c,item.getId(),userId)!=null)throw new ServiceException(409,"CLAIM_EXISTS","你已有一条正在处理或已通过的认领申请");
            AiResultVO actual=fallback.claimRisk(valid,item.getTitle()+" "+item.getDescription()+" "+nullToEmpty(item.getColor())+" "+nullToEmpty(item.getBrand()));
            Claim claim=new Claim();claim.setItemId(item.getId());claim.setClaimantId(userId);claim.setClaimReason(valid.getClaimReason());claim.setProofText(valid.getProofText());claim.setRiskLevel(actual.getRiskLevel());claim.setRiskReason(actual.getRiskReason());claim.setStatus(Constants.CLAIM_PENDING);
            long id=claimDao.insert(c,claim);
            AiSuggestion s=new AiSuggestion();s.setScenario("CLAIM_RISK");s.setTargetType("CLAIM");s.setTargetId(id);s.setRiskLevel(actual.getRiskLevel());s.setRiskReason(actual.getRiskReason());s.setStatus(Constants.AI_INFORMATIONAL);s.setModelName("rule-fallback");s.setDegraded(true);aiDao.insert(c,s);
            logs.record(c,userId,"CLAIM_SUBMIT","CLAIM",id,requestUri,ipAddress,"success",OperationLogService.detail("itemId",item.getId()));return id;
        });}catch(RuntimeException ex){if(hasDuplicate(ex))throw new ServiceException(409,"CLAIM_EXISTS","你已有一条正在处理或已通过的认领申请");throw ex;}
    }

    public void cancel(long userId,long claimId,String requestUri,String ipAddress){tx.transaction(c->{Claim claim=claimDao.findById(c,claimId);if(claim==null)throw new ServiceException(404,"NOT_FOUND","认领申请不存在");if(claim.getClaimantId()!=userId)throw new ServiceException(403,"FORBIDDEN","无权取消该申请");if(claimDao.cancel(c,claimId,userId)==0)throw new ServiceException(409,"INVALID_STATE","仅待处理申请可以取消");logs.record(c,userId,"CLAIM_CANCEL","CLAIM",claimId,requestUri,ipAddress,"success",null);return null;});}

    public void review(long adminId,long claimId,String decision,String reason,String requestUri,String ipAddress){
        boolean approve="approve".equalsIgnoreCase(decision);if(!approve&&!"reject".equalsIgnoreCase(decision))throw new ServiceException(400,"VALIDATION_ERROR","处理决定不正确");
        String validReason=ValidationUtil.optional(reason,500,"审核原因");if(!approve&&validReason==null)throw new ServiceException(400,"VALIDATION_ERROR","拒绝认领必须填写原因");
        tx.transaction(c->{
            Claim claim=claimDao.findById(c,claimId);if(claim==null)throw new ServiceException(404,"NOT_FOUND","认领申请不存在");if(!Constants.CLAIM_PENDING.equals(claim.getStatus()))throw new ServiceException(409,"INVALID_STATE","认领申请已处理");
            Item item=itemDao.findById(c,claim.getItemId(),false);if(item==null)throw new ServiceException(404,"NOT_FOUND","物品不存在");
            if(approve){
                if(!(Constants.ITEM_PUBLISHED.equals(item.getStatus())||Constants.ITEM_MATCHED.equals(item.getStatus())))throw new ServiceException(409,"INVALID_STATE","物品当前状态不可通过认领");
                claimDao.updateStatus(c,claimId,Constants.CLAIM_APPROVED,adminId,validReason);
                itemDao.updateStatusSimple(c,item.getId(),Constants.ITEM_CLAIMED);
                Item partner=itemDao.findConfirmedPartner(c,item.getId());if(partner!=null&&(Constants.ITEM_PUBLISHED.equals(partner.getStatus())||Constants.ITEM_MATCHED.equals(partner.getStatus())))itemDao.updateStatusSimple(c,partner.getId(),Constants.ITEM_CLAIMED);
                for(Claim other:claimDao.listPendingForItem(c,item.getId(),claimId))claimDao.updateStatus(c,other.getId(),Constants.CLAIM_REJECTED,adminId,"物品已确认认领");
            }else claimDao.updateStatus(c,claimId,Constants.CLAIM_REJECTED,adminId,validReason);
            logs.record(c,adminId,"CLAIM_REVIEW","CLAIM",claimId,requestUri,ipAddress,"success",OperationLogService.detail("decision",approve?"approved":"rejected"));return null;
        });
    }

    public PageResult<Claim> byClaimant(long userId,int page,int pageSize){int p=Math.max(1,page),s=Math.max(1,Math.min(50,pageSize));return tx.read(c->new PageResult<>(claimDao.listByClaimant(c,userId,(p-1)*s,s),p,s,claimDao.countByClaimant(c,userId)));}
    public PageResult<Claim> list(String status,int page,int pageSize){int p=Math.max(1,page),s=Math.max(1,Math.min(50,pageSize));return tx.read(c->new PageResult<>(claimDao.listAll(c,status,(p-1)*s,s),p,s,claimDao.countAll(c,status)));}
    public Claim require(long id){return tx.read(c->{Claim v=claimDao.findById(c,id);if(v==null)throw new ServiceException(404,"NOT_FOUND","认领申请不存在");return v;});}
    private String nullToEmpty(String v){return v==null?"":v;}
    private boolean hasDuplicate(Throwable ex){while(ex!=null){if(ex instanceof SQLIntegrityConstraintViolationException)return true;ex=ex.getCause();}return false;}
}
