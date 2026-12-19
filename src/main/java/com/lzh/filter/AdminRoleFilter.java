package com.lzh.filter;

import com.lzh.common.Constants;
import com.lzh.common.Result;
import com.lzh.common.WebUtil;
import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;

public class AdminRoleFilter implements Filter {
    public void init(FilterConfig filterConfig) {}
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req=(HttpServletRequest)request;HttpServletResponse resp=(HttpServletResponse)response;
        String path=req.getRequestURI().substring(req.getContextPath().length());
        if(!path.startsWith("/admin/")||path.equals("/admin/login")){chain.doFilter(request,response);return;}
        HttpSession session=req.getSession(false);Object role=session==null?null:session.getAttribute(Constants.SESSION_ROLE);
        if(!Constants.ROLE_ADMIN.equals(role)){if(WebUtil.isAjax(req))WebUtil.json(resp,403,Result.error("FORBIDDEN","需要管理员权限"));else WebUtil.redirect(req,resp,"/admin/login");return;}
        chain.doFilter(request,response);
    }
    public void destroy() {}
}
