package com.lzh.filter;

import com.lzh.common.Constants;
import com.lzh.common.WebUtil;
import com.lzh.config.AppContext;
import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;

public class AuthFilter implements Filter {
    public void init(FilterConfig filterConfig) {}
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req=(HttpServletRequest)request; HttpServletResponse resp=(HttpServletResponse)response;
        String path=req.getRequestURI().substring(req.getContextPath().length());
        if(isPublic(path,req.getMethod())){chain.doFilter(request,response);return;}
        HttpSession session=req.getSession(false);Long userId=session==null?null:(Long)session.getAttribute(Constants.SESSION_USER_ID);
        if(userId==null){deny(req,resp,req.getRequestURI());return;}
        AppContext app=AppContext.from(req.getServletContext());
        if(!app.getUserService().isNormal(userId)){session.invalidate();deny(req,resp,req.getRequestURI());return;}
        if(app.getUserService().mustChangePassword(userId)&&!path.equals("/user/password")&&!path.equals("/user/password/update")&&!path.equals("/user/logout")){
            if(WebUtil.isAjax(req))WebUtil.json(resp,403,com.lzh.common.Result.error("PASSWORD_CHANGE_REQUIRED","首次登录必须先修改初始密码"));
            else WebUtil.redirect(req,resp,"/user/password");return;
        }
        chain.doFilter(request,response);
    }
    private boolean isPublic(String path,String method){
        if(path.equals("/")||path.equals("/home")||path.equals("/health")||path.equals("/api/csrf"))return true;
        if(path.equals("/user/login")||path.equals("/user/register")||path.equals("/admin/login"))return true;
        if(path.startsWith("/notice/"))return true;
        if(path.startsWith("/item/list")||path.startsWith("/item/search")||path.startsWith("/item/detail"))return true;
        if(path.startsWith("/media/"))return true;
        return "GET".equalsIgnoreCase(method)&&(path.endsWith(".css")||path.endsWith(".js")||path.endsWith(".png")||path.endsWith(".jpg")||path.endsWith(".ico"));
    }
    private void deny(HttpServletRequest req,HttpServletResponse resp,String target)throws IOException{
        if(WebUtil.isAjax(req)){WebUtil.json(resp,401,com.lzh.common.Result.error("UNAUTHORIZED","请先登录"));return;}
        HttpSession s=req.getSession(true);s.setAttribute(Constants.SESSION_SAVED_REQUEST,WebUtil.requestTarget(req));WebUtil.redirect(req,resp,"/user/login");
    }
    public void destroy() {}
}
