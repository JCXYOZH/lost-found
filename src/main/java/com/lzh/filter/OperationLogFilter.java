package com.lzh.filter;

import com.lzh.common.*;
import com.lzh.config.AppContext;
import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public class OperationLogFilter implements Filter {
    public void init(FilterConfig filterConfig) {}
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req=(HttpServletRequest)request;HttpServletResponse resp=(HttpServletResponse)response;
        try{chain.doFilter(request,response);}catch(Throwable ex){
            try{AppContext app=AppContext.from(req.getServletContext());Map<String,Object> detail=new LinkedHashMap<>();detail.put("method",req.getMethod());detail.put("exception",ex.getClass().getSimpleName());app.getOperationLogService().recordStandalone(WebUtil.sessionUserId(req),"HTTP_ERROR",null,null,req.getRequestURI(),WebUtil.clientIp(req),"failure",detail);}catch(Exception ignored){}
            req.getServletContext().log("请求处理失败: "+req.getMethod()+" "+req.getRequestURI(),ex);
            if(!resp.isCommitted()){resp.reset();WebUtil.error(req,resp,500,"INTERNAL_ERROR","服务暂时不可用，请稍后重试");}
        }
    }
    public void destroy() {}
}
