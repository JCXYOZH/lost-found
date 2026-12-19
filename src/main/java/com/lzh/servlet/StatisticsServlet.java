package com.lzh.servlet;

import com.lzh.common.*;
import javax.servlet.http.*;

public class StatisticsServlet extends BaseServlet {
    protected void doGet(HttpServletRequest req,HttpServletResponse resp){execute(req,resp,()->{int range=WebUtil.intParam(req,"range",7);Object data=app(req).getStatisticsService().load(range);if(WebUtil.isAjax(req)||"application/json".equalsIgnoreCase(req.getHeader("Accept")))WebUtil.json(resp,200,Result.ok(data));else{req.setAttribute("stats",data);req.setAttribute("range",range);WebUtil.forward(req,resp,"/WEB-INF/jsp/admin/statistics.jsp");}});}
}
