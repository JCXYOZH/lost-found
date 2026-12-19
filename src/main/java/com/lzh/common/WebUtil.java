package com.lzh.common;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public final class WebUtil {
    private WebUtil() {}
    public static boolean isAjax(HttpServletRequest request) {
        return "XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With")) || "application/json".equalsIgnoreCase(request.getHeader("Accept"));
    }
    public static void json(HttpServletResponse response,int status,Object body) throws IOException {
        response.setStatus(status); response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(JsonUtil.toJson(body));
    }
    public static void error(HttpServletRequest request,HttpServletResponse response,int status,String code,String message) throws IOException {
        if(isAjax(request)) json(response,status,Result.error(code,message));
        else { response.setStatus(status); request.setAttribute("errorMessage",message); response.setContentType("text/plain;charset=UTF-8"); response.getWriter().write(message); }
    }
    public static Long longParam(HttpServletRequest request,String name){String v=request.getParameter(name);if(v==null||v.trim().isEmpty())return null;try{return Long.valueOf(v.trim());}catch(NumberFormatException ex){throw new ServiceException(400,"VALIDATION_ERROR","参数 "+name+" 格式不正确");}}
    public static long requiredLong(HttpServletRequest request,String name){Long v=longParam(request,name);if(v==null)throw new ServiceException(400,"VALIDATION_ERROR","缺少参数 "+name);return v;}
    public static int intParam(HttpServletRequest request,String name,int defaultValue){String v=request.getParameter(name);if(v==null||v.trim().isEmpty())return defaultValue;try{return Integer.parseInt(v.trim());}catch(NumberFormatException ex){throw new ServiceException(400,"VALIDATION_ERROR","参数 "+name+" 格式不正确");}}
    public static boolean boolParam(HttpServletRequest request,String name){String v=request.getParameter(name);return "1".equals(v)||"true".equalsIgnoreCase(v)||"on".equalsIgnoreCase(v)||"yes".equalsIgnoreCase(v);}
    public static Long sessionUserId(HttpServletRequest request){Object v=request.getSession(false)==null?null:request.getSession(false).getAttribute(Constants.SESSION_USER_ID);return v instanceof Long?(Long)v:null;}
    public static String sessionRole(HttpServletRequest request){Object v=request.getSession(false)==null?null:request.getSession(false).getAttribute(Constants.SESSION_ROLE);return v instanceof String?(String)v:null;}
    public static String clientIp(HttpServletRequest request){String x=request.getHeader("X-Forwarded-For");if(x!=null&&!x.trim().isEmpty()){int comma=x.indexOf(',');return comma>0?x.substring(0,comma).trim():x.trim();}return request.getRemoteAddr();}
    public static String requestTarget(HttpServletRequest request){String uri=request.getRequestURI();String q=request.getQueryString();return q==null||q.isEmpty()?uri:uri+"?"+q;}
    public static void redirect(HttpServletRequest request,HttpServletResponse response,String path) throws IOException{response.sendRedirect(request.getContextPath()+path);}
    public static void forward(HttpServletRequest request,HttpServletResponse response,String jsp) throws Exception{request.getRequestDispatcher(jsp).forward(request,response);}
    public static Map<String,Object> params(Object... pairs){Map<String,Object> m=new LinkedHashMap<>();for(int i=0;i+1<pairs.length;i+=2)m.put(String.valueOf(pairs[i]),pairs[i+1]);return m;}
}
