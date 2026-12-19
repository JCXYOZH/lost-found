package com.lzh.servlet;

import com.lzh.common.WebUtil;
import javax.servlet.http.*;
public class PersonalServlet extends BaseServlet {
    protected void doGet(HttpServletRequest req,HttpServletResponse resp){execute(req,resp,()->{
        long uid=WebUtil.sessionUserId(req);int page=WebUtil.intParam(req,"page",1),size=WebUtil.intParam(req,"pageSize",10);String p=path(req);
        if(p.equals("/personal/posts")){req.setAttribute("page",app(req).getItemService().myItems(uid,page,size));WebUtil.forward(req,resp,"/WEB-INF/jsp/user/my-posts.jsp");}
        else if(p.equals("/personal/favorites")){req.setAttribute("page",app(req).getItemService().favorites(uid,page,size));WebUtil.forward(req,resp,"/WEB-INF/jsp/user/favorites.jsp");}
        else if(p.equals("/personal/comments")){req.setAttribute("page",app(req).getCommentService().byUser(uid,page,size));WebUtil.forward(req,resp,"/WEB-INF/jsp/user/comments.jsp");}
        else if(p.equals("/personal/claims")){req.setAttribute("page",app(req).getClaimService().byClaimant(uid,page,size));WebUtil.forward(req,resp,"/WEB-INF/jsp/user/claims.jsp");}
        else if(p.equals("/personal")){WebUtil.forward(req,resp,"/WEB-INF/jsp/user/personal.jsp");}
        else fail(req,resp,404,"NOT_FOUND","页面不存在");
    });}
}
