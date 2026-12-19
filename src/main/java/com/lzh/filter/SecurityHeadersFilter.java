package com.lzh.filter;

import javax.servlet.*;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class SecurityHeadersFilter implements Filter {
    public void init(FilterConfig filterConfig) {}
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletResponse http=(HttpServletResponse)response;
        http.setHeader("X-Content-Type-Options","nosniff");
        http.setHeader("X-Frame-Options","DENY");
        http.setHeader("Referrer-Policy","same-origin");
        http.setHeader("Permissions-Policy","camera=(), microphone=(), geolocation=()");
        http.setHeader("Content-Security-Policy","default-src 'self'; img-src 'self' data:; style-src 'self' 'unsafe-inline'; script-src 'self'; connect-src 'self'; object-src 'none'; frame-ancestors 'none'; base-uri 'self'");
        chain.doFilter(request,response);
    }
    public void destroy() {}
}
