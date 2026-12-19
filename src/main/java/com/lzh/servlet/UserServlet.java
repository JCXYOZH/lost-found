package com.lzh.servlet;

import com.lzh.common.*;
import com.lzh.dto.RegisterDTO;
import com.lzh.model.User;
import javax.servlet.http.*;
import java.io.IOException;

public class UserServlet extends BaseServlet {
    protected void doGet(HttpServletRequest req,HttpServletResponse resp){execute(req,resp,()->{
        String p=path(req);
        if(p.equals("/user/login")){for(Cookie c:req.getCookies()==null?new Cookie[0]:req.getCookies())if(Constants.COOKIE_REMEMBERED_USERNAME.equals(c.getName()))req.setAttribute("rememberedUsername",c.getValue());WebUtil.forward(req,resp,"/WEB-INF/jsp/user/login.jsp");}
        else if(p.equals("/user/register"))WebUtil.forward(req,resp,"/WEB-INF/jsp/user/register.jsp");
        else if(p.equals("/user/logout"))WebUtil.redirect(req,resp,"/home");
        else if(p.equals("/user/profile")){req.setAttribute("user",app(req).getUserService().requireById(WebUtil.sessionUserId(req)));WebUtil.forward(req,resp,"/WEB-INF/jsp/user/profile.jsp");}
        else if(p.equals("/user/password"))WebUtil.forward(req,resp,"/WEB-INF/jsp/user/password.jsp");
        else fail(req,resp,404,"NOT_FOUND","页面不存在");
    });}
    protected void doPost(HttpServletRequest req,HttpServletResponse resp){execute(req,resp,()->{
        String p=path(req);HttpSession old=req.getSession(false);
        if(p.equals("/user/login")){
            String username=req.getParameter("username"),password=req.getParameter("password"),ip=WebUtil.clientIp(req),uri=req.getRequestURI();String savedBeforeLogin=old==null?null:(String)old.getAttribute(Constants.SESSION_SAVED_REQUEST);User user=app(req).getUserService().login(username,password,uri,ip);
            if(old!=null)old.invalidate();HttpSession session=req.getSession(true);session.setAttribute(Constants.SESSION_USER_ID,user.getId());session.setAttribute(Constants.SESSION_USERNAME,user.getUsername());session.setAttribute(Constants.SESSION_ROLE,user.getRole());
            Cookie cookie=new Cookie(Constants.COOKIE_REMEMBERED_USERNAME,WebUtil.boolParam(req,"rememberMe")?user.getUsername():"");cookie.setHttpOnly(true);cookie.setSecure(req.isSecure());cookie.setPath(req.getContextPath().isEmpty()?"/":req.getContextPath());cookie.setMaxAge(WebUtil.boolParam(req,"rememberMe")?30*24*3600:0);resp.addCookie(cookie);
            String target=Constants.ROLE_ADMIN.equals(user.getRole())?"/admin/home":"/home";if(savedBeforeLogin!=null&&savedBeforeLogin.startsWith(req.getContextPath()+"/")&&!savedBeforeLogin.contains("//"))target=savedBeforeLogin.substring(req.getContextPath().length());
            success(req,resp,"登录成功",user,target);
        }else if(p.equals("/user/register")){
            RegisterDTO dto=new RegisterDTO();dto.setUsername(req.getParameter("username"));dto.setPassword(req.getParameter("password"));dto.setConfirmPassword(req.getParameter("confirmPassword"));dto.setNickname(req.getParameter("nickname"));dto.setEmail(req.getParameter("email"));dto.setPhone(req.getParameter("phone"));User user=app(req).getUserService().register(dto);success(req,resp,"注册成功",user,"/user/login?registered=1");
        }else if(p.equals("/user/profile/update")){
            long uid=WebUtil.sessionUserId(req);User user=app(req).getUserService().updateProfile(uid,req.getParameter("nickname"),req.getParameter("email"),req.getParameter("phone"));req.getSession().setAttribute(Constants.SESSION_USERNAME,user.getUsername());success(req,resp,"资料已更新",user,"/user/profile");
        }else if(p.equals("/user/password/update")){
            app(req).getUserService().changePassword(WebUtil.sessionUserId(req),req.getParameter("currentPassword"),req.getParameter("newPassword"),req.getParameter("confirmPassword"));success(req,resp,"密码修改成功",null,"/home");
        }else if(p.equals("/user/logout")){
            Long uid=WebUtil.sessionUserId(req);app(req).getOperationLogService().recordStandalone(uid,"LOGOUT","USER",uid,req.getRequestURI(),WebUtil.clientIp(req),"success",null);if(old!=null)old.invalidate();success(req,resp,"已退出登录",null,"/home");
        }else fail(req,resp,404,"NOT_FOUND","接口不存在");
    });}
}
