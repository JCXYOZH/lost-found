package com.lzh.filter;

import com.lzh.common.Constants;
import com.lzh.common.WebUtil;
import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public class CsrfFilter implements Filter {
    private static final SecureRandom RANDOM=new SecureRandom();
    public void init(FilterConfig filterConfig) {}
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req=(HttpServletRequest)request; HttpServletResponse resp=(HttpServletResponse)response;
        HttpSession session=req.getSession(true); token(session);
        if(isMutation(req.getMethod())&&!"multipart/form-data".equalsIgnoreCase(req.getContentType())&&!valid(req)){WebUtil.error(req,resp,403,"CSRF_INVALID","请求校验失败，请刷新页面后重试");return;}
        chain.doFilter(request,response);
    }
    public static String token(HttpSession session){Object v=session.getAttribute(Constants.SESSION_CSRF_TOKEN);if(v instanceof String)return (String)v;byte[] bytes=new byte[32];RANDOM.nextBytes(bytes);String t=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);session.setAttribute(Constants.SESSION_CSRF_TOKEN,t);return t;}
    public static boolean valid(HttpServletRequest req){HttpSession s=req.getSession(false);if(s==null)return false;Object stored=s.getAttribute(Constants.SESSION_CSRF_TOKEN);String sent=req.getHeader(Constants.CSRF_HEADER);if(sent==null)sent=req.getParameter(Constants.CSRF_PARAMETER);return stored instanceof String&&sent!=null&&MessageDigest.isEqual(((String)stored).getBytes(java.nio.charset.StandardCharsets.UTF_8),sent.getBytes(java.nio.charset.StandardCharsets.UTF_8));}
    public static boolean isMutation(String method){return "POST".equalsIgnoreCase(method)||"PUT".equalsIgnoreCase(method)||"PATCH".equalsIgnoreCase(method)||"DELETE".equalsIgnoreCase(method);}
    public void destroy() {}
}
