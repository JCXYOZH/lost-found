package com.lzh.service;

import com.lzh.common.Constants;
import com.lzh.common.PageResult;
import com.lzh.common.ServiceException;
import com.lzh.common.TransactionManager;
import com.lzh.common.ValidationUtil;
import com.lzh.dao.NoticeDao;
import com.lzh.model.Notice;

import java.util.List;

public class NoticeService {
    private final TransactionManager tx;
    private final NoticeDao dao = new NoticeDao();
    public NoticeService(TransactionManager tx) { this.tx = tx; }
    public PageResult<Notice> published(int page, int pageSize) {
        int p=Math.max(1,page), s=Math.max(1,Math.min(50,pageSize));
        return tx.read(c -> new PageResult<>(dao.listPublished(c,(p-1)*s,s),p,s,dao.countPublished(c)));
    }
    public Notice publishedDetail(long id) {
        return tx.read(c -> { Notice n=dao.findById(c,id); if(n==null || !"published".equals(n.getStatus())) throw new ServiceException(404,"NOT_FOUND","公告不存在"); return n; });
    }
    public PageResult<Notice> all(int page, int pageSize) {
        int p=Math.max(1,page), s=Math.max(1,Math.min(50,pageSize));
        return tx.read(c -> new PageResult<>(dao.listAll(c,(p-1)*s,s),p,s,dao.countAll(c)));
    }
    public long save(Long id, String title, String content, String status, long adminId) {
        Notice n=new Notice(); n.setId(id); n.setTitle(ValidationUtil.required(title,"公告标题",120)); n.setContent(ValidationUtil.required(content,"公告内容",20000));
        n.setStatus(normalizeStatus(status)); n.setPublisherId(adminId);
        return tx.transaction(c -> { if(id==null) return dao.insert(c,n); if(dao.update(c,n)==0) throw new ServiceException(404,"NOT_FOUND","公告不存在"); return id; });
    }
    public void updateStatus(long id,String status) { String s=normalizeStatus(status); tx.transaction(c -> { if(dao.updateStatus(c,id,s)==0) throw new ServiceException(404,"NOT_FOUND","公告不存在"); return null; }); }
    public void delete(long id) { tx.transaction(c -> { if(dao.delete(c,id)==0) throw new ServiceException(404,"NOT_FOUND","公告不存在"); return null; }); }
    private String normalizeStatus(String value) { String s=value==null?"draft":value.trim().toLowerCase(); if(!"draft".equals(s)&&!"published".equals(s)&&!"offline".equals(s)) throw new ServiceException(400,"VALIDATION_ERROR","公告状态不正确"); return s; }
}
