package com.lzh.servlet;

import com.lzh.common.*;
import com.lzh.config.AppContext;
import javax.servlet.http.*;
import java.io.IOException;

public abstract class BaseServlet extends HttpServlet {
    protected AppContext app(HttpServletRequest request){return AppContext.from(request.getServletContext());}
    protected void execute(HttpServletRequest req,HttpServletResponse resp,Action action){
        try{action.run();}catch(ServiceException ex){fail(req,resp,ex.getHttpStatus(),ex.getCode(),ex.getMessage());}
        catch(Exception ex){req.getServletContext().log("接口处理失败",ex);fail(req,resp,500,"INTERNAL_ERROR","服务暂时不可用，请稍后重试");}
    }
    protected void fail(HttpServletRequest req,HttpServletResponse resp,int status,String code,String message){try{WebUtil.error(req,resp,status,code,message);}catch(IOException ignored){}}
    protected void success(HttpServletRequest req,HttpServletResponse resp,String message,Object data,String redirect)throws IOException{if(WebUtil.isAjax(req)){WebUtil.json(resp,200,Result.ok(message,data));}else WebUtil.redirect(req,resp,redirect);}
    protected String path(HttpServletRequest req){return req.getRequestURI().substring(req.getContextPath().length());}
    @FunctionalInterface protected interface Action{void run()throws Exception;}
}
