package com.lzh.filter;

import com.lzh.common.WebUtil;
import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.regex.Pattern;

public class XssFilter implements Filter {
    private static final Pattern DANGEROUS=Pattern.compile("(?is)<\\s*/?\\s*(script|iframe|object|embed|svg|math|link|style)|javascript\\s*:|vbscript\\s*:|data\\s*:\\s*text/html|on[a-z]+\\s*=");
    public void init(FilterConfig filterConfig) {}
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req=(HttpServletRequest)request; HttpServletResponse resp=(HttpServletResponse)response;
        for(Map.Entry<String,String[]> e:req.getParameterMap().entrySet()){
            if("_csrf".equals(e.getKey()))continue;
            for(String value:e.getValue()) if(value!=null&&(value.length()>20000||DANGEROUS.matcher(value).find())){WebUtil.error(req,resp,400,"XSS_DETECTED","输入包含不允许的内容");return;}
        }
        chain.doFilter(request,response);
    }
    public void destroy() {}
}
