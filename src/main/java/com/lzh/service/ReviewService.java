package com.lzh.service;

import com.lzh.common.*;
import com.lzh.dao.ItemDao;
import com.lzh.dto.ItemSearchDTO;
import com.lzh.model.Item;
import com.lzh.vo.ItemListVO;

import java.util.List;

public class ReviewService {
    private final TransactionManager tx; private final ItemDao itemDao=new ItemDao(); private final OperationLogService logs;
    public ReviewService(TransactionManager tx,OperationLogService logs){this.tx=tx;this.logs=logs;}
    public PageResult<ItemListVO> pending(int page,int pageSize){ItemSearchDTO dto=new ItemSearchDTO();dto.setStatus(Constants.ITEM_PENDING);dto.setPage(page);dto.setPageSize(pageSize);return search(dto);}
    public PageResult<ItemListVO> search(ItemSearchDTO dto){int p=dto.getPage()==null?1:Math.max(1,dto.getPage());int s=Math.max(1,Math.min(50,dto.getPageSize()==null?10:dto.getPageSize()));dto.setPage(p);dto.setPageSize(s);return tx.read(c->new PageResult<>(itemDao.search(c,dto,(p-1)*s,s),p,s,itemDao.countSearch(c,dto)));}
    public void reviewItem(long adminId,long itemId,boolean approve,String reason,String requestUri,String ipAddress){
        String validReason=ValidationUtil.optional(reason,500,"审核原因");if(!approve&&validReason==null)throw new ServiceException(400,"VALIDATION_ERROR","驳回必须填写原因");
        tx.transaction(c->{Item item=itemDao.findById(c,itemId,false);if(item==null)throw new ServiceException(404,"NOT_FOUND","物品信息不存在");if(!Constants.ITEM_PENDING.equals(item.getStatus()))throw new ServiceException(409,"INVALID_STATE","仅待审核信息可以审核");
            itemDao.updateStatus(c,itemId,approve?Constants.ITEM_PUBLISHED:Constants.ITEM_REJECTED,adminId,validReason);
            logs.record(c,adminId,"ITEM_REVIEW","ITEM",itemId,requestUri,ipAddress,"success",OperationLogService.detail("decision",approve?"approved":"rejected"));return null;});
    }
    public void completeHandover(long adminId,long itemId,String requestUri,String ipAddress){tx.transaction(c->{Item item=itemDao.findById(c,itemId,false);if(item==null)throw new ServiceException(404,"NOT_FOUND","物品不存在");if(!Constants.ITEM_CLAIMED.equals(item.getStatus()))throw new ServiceException(409,"INVALID_STATE","仅已认领物品可以确认交接完成");itemDao.updateStatusSimple(c,itemId,Constants.ITEM_COMPLETED);Item partner=itemDao.findConfirmedPartner(c,itemId);if(partner!=null&&Constants.ITEM_CLAIMED.equals(partner.getStatus()))itemDao.updateStatusSimple(c,partner.getId(),Constants.ITEM_COMPLETED);logs.record(c,adminId,"ITEM_COMPLETE","ITEM",itemId,requestUri,ipAddress,"success",null);return null;});}
    public void close(long actorId,String role,long itemId,String requestUri,String ipAddress){tx.transaction(c->{Item item=itemDao.findById(c,itemId,false);if(item==null)throw new ServiceException(404,"NOT_FOUND","物品不存在");if(!Constants.ROLE_ADMIN.equals(role)&&item.getUserId()!=actorId)throw new ServiceException(403,"FORBIDDEN","无权关闭该信息");if(Constants.ITEM_COMPLETED.equals(item.getStatus())||Constants.ITEM_CLOSED.equals(item.getStatus()))throw new ServiceException(409,"INVALID_STATE","当前状态不可关闭");itemDao.updateStatusSimple(c,itemId,Constants.ITEM_CLOSED);logs.record(c,actorId,"ITEM_CLOSE","ITEM",itemId,requestUri,ipAddress,"success",null);return null;});}
}
