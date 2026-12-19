package com.lzh.servlet;

import com.lzh.common.*;
import javax.servlet.http.*;

public class CommentServlet extends BaseServlet {
    protected void doGet(HttpServletRequest req,HttpServletResponse resp){execute(req,resp,()->{String p=path(req);if(p.equals("/comment/my")){req.setAttribute("page",app(req).getCommentService().byUser(WebUtil.sessionUserId(req),WebUtil.intParam(req,"page",1),WebUtil.intParam(req,"pageSize",10)));WebUtil.forward(req,resp,"/WEB-INF/jsp/user/comments.jsp");}else fail(req,resp,404,"NOT_FOUND","页面不存在");});}
    protected void doPost(HttpServletRequest req,HttpServletResponse resp){execute(req,resp,()->{String p=path(req);if(p.equals("/comment/add")){long id=app(req).getCommentService().add(WebUtil.sessionUserId(req),WebUtil.requiredLong(req,"itemId"),req.getParameter("content"),req.getRequestURI(),WebUtil.clientIp(req));success(req,resp,"留言成功",WebUtil.params("commentId",id),"/item/detail?id="+WebUtil.requiredLong(req,"itemId"));}else if(p.equals("/comment/delete")){long id=WebUtil.requiredLong(req,"id");app(req).getCommentService().delete(WebUtil.sessionUserId(req),WebUtil.sessionRole(req),id,req.getRequestURI(),WebUtil.clientIp(req));success(req,resp,"留言已删除",null,"/comment/my");}else fail(req,resp,404,"NOT_FOUND","接口不存在");});}
}
