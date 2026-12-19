package com.lzh.servlet;

import com.lzh.common.*;
import javax.servlet.http.*;

public class ReportServlet extends BaseServlet {
    protected void doPost(HttpServletRequest req,HttpServletResponse resp){execute(req,resp,()->{String p=path(req);if(p.equals("/report/submit")){Long itemId=WebUtil.longParam(req,"itemId"),commentId=WebUtil.longParam(req,"commentId");long id=app(req).getReportService().submit(WebUtil.sessionUserId(req),itemId,commentId,req.getParameter("reason"),req.getParameter("description"),req.getRequestURI(),WebUtil.clientIp(req));success(req,resp,"举报已提交",WebUtil.params("reportId",id),"/home");}else fail(req,resp,404,"NOT_FOUND","接口不存在");});}
}
