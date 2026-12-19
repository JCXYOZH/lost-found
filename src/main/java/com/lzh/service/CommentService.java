package com.lzh.service;

import com.lzh.ai.AiFallbackHandler;
import com.lzh.common.*;
import com.lzh.dao.AiSuggestionDao;
import com.lzh.dao.CommentDao;
import com.lzh.dao.ItemDao;
import com.lzh.model.AiSuggestion;
import com.lzh.model.Comment;
import com.lzh.model.Item;
import com.lzh.vo.AiResultVO;

import java.util.List;

public class CommentService {
    private final TransactionManager tx; private final CommentDao dao=new CommentDao(); private final ItemDao itemDao=new ItemDao();
    private final AiSuggestionDao aiDao=new AiSuggestionDao(); private final OperationLogService logs; private final AiFallbackHandler fallback;
    public CommentService(TransactionManager tx,OperationLogService logs,AiFallbackHandler fallback){this.tx=tx;this.logs=logs;this.fallback=fallback;}

    public long add(long userId,long itemId,String content,String requestUri,String ipAddress){
        String valid=ValidationUtil.required(content,"留言内容",1000);
        AiResultVO risk=fallback.commentRisk(valid);
        return tx.transaction(c->{
            Item item=itemDao.findById(c,itemId,false);
            if(item==null || !isPublic(item.getStatus())) throw new ServiceException(404,"NOT_FOUND","物品信息不存在");
            Comment comment=new Comment(); comment.setItemId(itemId); comment.setUserId(userId); comment.setContent(valid);
            comment.setSensitiveWords(JsonUtil.toJson(risk.getSensitiveWords())); comment.setStatus("visible");
            long id=dao.insert(c,comment);
            if(!"low".equals(risk.getRiskLevel())){
                AiSuggestion s=new AiSuggestion(); s.setScenario("COMMENT_RISK"); s.setTargetType("COMMENT"); s.setTargetId(id);
                s.setRiskLevel(risk.getRiskLevel()); s.setRiskReason(risk.getRiskReason()); s.setSensitiveWords(JsonUtil.toJson(risk.getSensitiveWords()));
                s.setStatus(Constants.AI_INFORMATIONAL); s.setModelName("rule-fallback"); s.setDegraded(true); aiDao.insert(c,s);
            }
            logs.record(c,userId,"COMMENT_ADD","COMMENT",id,requestUri,ipAddress,"success",null); return id;
        });
    }
    public void delete(long actorId,String role,long commentId,String requestUri,String ipAddress){
        tx.transaction(c->{ Comment comment=dao.findById(c,commentId); if(comment==null) throw new ServiceException(404,"NOT_FOUND","留言不存在");
            if(!Constants.ROLE_ADMIN.equals(role)&&comment.getUserId()!=actorId) throw new ServiceException(403,"FORBIDDEN","无权删除该留言");
            dao.markDeleted(c,commentId); logs.record(c,actorId,"COMMENT_DELETE","COMMENT",commentId,requestUri,ipAddress,"success",null); return null; });
    }
    public PageResult<Comment> byUser(long userId,int page,int pageSize){int p=Math.max(1,page),s=Math.max(1,Math.min(50,pageSize));return tx.read(c->new PageResult<>(dao.listByUser(c,userId,(p-1)*s,s),p,s,dao.countByUser(c,userId)));}
    public PageResult<Comment> all(int page,int pageSize){int p=Math.max(1,page),s=Math.max(1,Math.min(50,pageSize));return tx.read(c->new PageResult<>(dao.listAll(c,(p-1)*s,s),p,s,dao.countAll(c)));}
    private boolean isPublic(String status){return Constants.ITEM_PUBLISHED.equals(status)||Constants.ITEM_MATCHED.equals(status)||Constants.ITEM_CLAIMED.equals(status)||Constants.ITEM_COMPLETED.equals(status);}
}
