package com.lzh.servlet;

import com.lzh.common.WebUtil;
import javax.servlet.http.*;
public class HomeServlet extends BaseServlet {
    protected void doGet(HttpServletRequest req,HttpServletResponse resp){execute(req,resp,()->WebUtil.forward(req,resp,"/WEB-INF/jsp/user/home.jsp"));}
}
