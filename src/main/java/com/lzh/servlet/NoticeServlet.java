package com.lzh.servlet;

import com.lzh.common.WebUtil;
import javax.servlet.http.*;
public class NoticeServlet extends BaseServlet {
    protected void doGet(HttpServletRequest req,HttpServletResponse resp){execute(req,resp,()->{
        String p=path(req);if(p.equals("/notice/list")){req.setAttribute("page",app(req).getNoticeService().published(WebUtil.intParam(req,"page",1),WebUtil.intParam(req,"pageSize",10)));WebUtil.forward(req,resp,"/WEB-INF/jsp/notice/list.jsp");}
        else if(p.equals("/notice/detail")){req.setAttribute("notice",app(req).getNoticeService().publishedDetail(WebUtil.requiredLong(req,"id")));WebUtil.forward(req,resp,"/WEB-INF/jsp/notice/detail.jsp");}
        else fail(req,resp,404,"NOT_FOUND","公告不存在");
    });}
}
