package com.lzh.service;

import com.lzh.common.*;
import com.lzh.dao.CommentDao;
import com.lzh.dao.ItemDao;
import com.lzh.dao.ReportDao;
import com.lzh.model.Comment;
import com.lzh.model.Item;
import com.lzh.model.Report;

import java.sql.SQLIntegrityConstraintViolationException;

public class ReportService {
    private final TransactionManager tx; private final ReportDao dao=new ReportDao(); private final ItemDao itemDao=new ItemDao(); private final CommentDao commentDao=new CommentDao(); private final OperationLogService logs;
    public ReportService(TransactionManager tx,OperationLogService logs){this.tx=tx;this.logs=logs;}
    public long submit(long reporterId,Long itemId,Long commentId,String reason,String description,String requestUri,String ipAddress){
        if((itemId==null)==(commentId==null)) throw new ServiceException(400,"VALIDATION_ERROR","举报必须且只能指定物品或留言");
        String validReason=ValidationUtil.required(reason,"举报原因",120); String validDescription=ValidationUtil.optional(description,1000,"补充说明");
        try{return tx.transaction(c->{
            if(itemId!=null){Item item=itemDao.findById(c,itemId,false);if(item==null)throw new ServiceException(404,"NOT_FOUND","举报目标不存在");if(item.getUserId()==reporterId)throw new ServiceException(400,"INVALID_OPERATION","不能举报自己的物品");}
            if(commentId!=null){Comment comment=commentDao.findById(c,commentId);if(comment==null||!"visible".equals(comment.getStatus()))throw new ServiceException(404,"NOT_FOUND","举报目标不存在");}
            Report r=new Report();r.setReporterId(reporterId);r.setItemId(itemId);r.setCommentId(commentId);r.setReason(validReason);r.setDescription(validDescription);
            long id=dao.insert(c,r);logs.record(c,reporterId,"REPORT_SUBMIT","REPORT",id,requestUri,ipAddress,"success",null);return id;});
        }catch(RuntimeException ex){if(hasDuplicate(ex))throw new ServiceException(409,"REPORT_EXISTS","你已举报过该内容");throw ex;}
    }
    public PageResult<Report> list(String status,int page,int pageSize){int p=Math.max(1,page),s=Math.max(1,Math.min(50,pageSize));return tx.read(c->new PageResult<>(dao.list(c,status,(p-1)*s,s),p,s,dao.count(c,status)));}
    public void process(long adminId,long reportId,String decision,String result,boolean removeTarget,String requestUri,String ipAddress){
        String status="reject".equalsIgnoreCase(decision)?"rejected":"processed"; String validResult=ValidationUtil.optional(result,500,"处理结果");
        if("processed".equals(status)&&validResult==null)throw new ServiceException(400,"VALIDATION_ERROR","处理举报时必须填写处理结果");
        tx.transaction(c->{Report r=dao.findById(c,reportId);if(r==null)throw new ServiceException(404,"NOT_FOUND","举报不存在");if(!"pending".equals(r.getStatus()))throw new ServiceException(409,"INVALID_STATE","举报已处理");
            dao.process(c,reportId,status,adminId,validResult);
            if("processed".equals(status)&&removeTarget){if(r.getItemId()!=null)itemDao.logicalDelete(c,r.getItemId());else if(r.getCommentId()!=null)commentDao.markDeleted(c,r.getCommentId());}
            logs.record(c,adminId,"REPORT_PROCESS","REPORT",reportId,requestUri,ipAddress,"success",OperationLogService.detail("status",status,"removeTarget",removeTarget));return null;});
    }
    private boolean hasDuplicate(Throwable ex){while(ex!=null){if(ex instanceof SQLIntegrityConstraintViolationException)return true;if(ex instanceof ServiceException)return false;ex=ex.getCause();}return false;}
}
