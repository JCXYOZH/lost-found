package com.lzh.servlet;

import com.lzh.common.*;
import com.lzh.dto.ItemSearchDTO;
import com.lzh.model.User;
import javax.servlet.http.*;

public class AdminServlet extends BaseServlet {
    protected void doGet(HttpServletRequest req,HttpServletResponse resp){execute(req,resp,()->{
        String p=path(req);int page=WebUtil.intParam(req,"page",1),size=WebUtil.intParam(req,"pageSize",10);
        if(p.equals("/admin/login")){WebUtil.forward(req,resp,"/WEB-INF/jsp/admin/login.jsp");return;}
        if(p.equals("/admin/home")){req.setAttribute("stats",app(req).getStatisticsService().load(7));WebUtil.forward(req,resp,"/WEB-INF/jsp/admin/home.jsp");}
        else if(p.equals("/admin/users")){req.setAttribute("page",app(req).getUserService().list(req.getParameter("keyword"),req.getParameter("status"),page,size));WebUtil.forward(req,resp,"/WEB-INF/jsp/admin/users.jsp");}
        else if(p.equals("/admin/review")){req.setAttribute("page",app(req).getReviewService().pending(page,size));WebUtil.forward(req,resp,"/WEB-INF/jsp/admin/review.jsp");}
        else if(p.equals("/admin/items")){ItemSearchDTO dto=new ItemSearchDTO();dto.setKeyword(req.getParameter("keyword"));dto.setStatus(emptyToNull(req.getParameter("status")));dto.setItemType(emptyToNull(req.getParameter("itemType")));dto.setCategoryId(WebUtil.longParam(req,"categoryId"));dto.setLocationId(WebUtil.longParam(req,"locationId"));dto.setPage(page);dto.setPageSize(size);req.setAttribute("page",app(req).getReviewService().search(dto));req.setAttribute("categories",app(req).getReferenceDataService().categories(false));req.setAttribute("locations",app(req).getReferenceDataService().locations(false));WebUtil.forward(req,resp,"/WEB-INF/jsp/admin/items.jsp");}
        else if(p.equals("/admin/categories")){req.setAttribute("categories",app(req).getReferenceDataService().categories(false));WebUtil.forward(req,resp,"/WEB-INF/jsp/admin/categories.jsp");}
        else if(p.equals("/admin/locations")){req.setAttribute("locations",app(req).getReferenceDataService().locations(false));WebUtil.forward(req,resp,"/WEB-INF/jsp/admin/locations.jsp");}
        else if(p.equals("/admin/notices")){req.setAttribute("page",app(req).getNoticeService().all(page,size));WebUtil.forward(req,resp,"/WEB-INF/jsp/admin/notices.jsp");}
        else if(p.equals("/admin/comments")){req.setAttribute("page",app(req).getCommentService().all(page,size));WebUtil.forward(req,resp,"/WEB-INF/jsp/admin/comments.jsp");}
        else if(p.equals("/admin/reports")){req.setAttribute("page",app(req).getReportService().list(emptyToNull(req.getParameter("status")),page,size));WebUtil.forward(req,resp,"/WEB-INF/jsp/admin/reports.jsp");}
        else if(p.equals("/admin/claims")){req.setAttribute("page",app(req).getClaimService().list(emptyToNull(req.getParameter("status")),page,size));WebUtil.forward(req,resp,"/WEB-INF/jsp/admin/claims.jsp");}
        else if(p.equals("/admin/matches")){req.setAttribute("page",app(req).getMatchService().list(emptyToNull(req.getParameter("status")),page,size));WebUtil.forward(req,resp,"/WEB-INF/jsp/admin/matches.jsp");}
        else if(p.equals("/admin/ai-suggestions")){req.setAttribute("page",app(req).getAiService().suggestions(emptyToNull(req.getParameter("status")),page,size));WebUtil.forward(req,resp,"/WEB-INF/jsp/admin/ai-suggestions.jsp");}
        else if(p.equals("/admin/ai-logs")){req.setAttribute("page",app(req).getAiService().callLogs(page,size));WebUtil.forward(req,resp,"/WEB-INF/jsp/admin/ai-logs.jsp");}
        else if(p.equals("/admin/operation-logs")){req.setAttribute("page",app(req).getOperationLogService().list(page,size));WebUtil.forward(req,resp,"/WEB-INF/jsp/admin/operation-logs.jsp");}
        else fail(req,resp,404,"NOT_FOUND","后台页面不存在");
    });}

    protected void doPost(HttpServletRequest req,HttpServletResponse resp){execute(req,resp,()->{
        String p=path(req);long admin=WebUtil.sessionUserId(req)==null?0:WebUtil.sessionUserId(req);String uri=req.getRequestURI(),ip=WebUtil.clientIp(req);
        if(p.equals("/admin/login")){User user=app(req).getUserService().login(req.getParameter("username"),req.getParameter("password"),uri,ip);if(!Constants.ROLE_ADMIN.equals(user.getRole()))throw new ServiceException(403,"FORBIDDEN","该账号不是管理员");HttpSession old=req.getSession(false);if(old!=null)old.invalidate();HttpSession s=req.getSession(true);s.setAttribute(Constants.SESSION_USER_ID,user.getId());s.setAttribute(Constants.SESSION_USERNAME,user.getUsername());s.setAttribute(Constants.SESSION_ROLE,user.getRole());success(req,resp,"登录成功",user,"/admin/home");}
        else if(p.equals("/admin/user/status")){app(req).getUserService().changeStatus(admin,WebUtil.requiredLong(req,"userId"),req.getParameter("status"));success(req,resp,"用户状态已更新",null,"/admin/users");}
        else if(p.equals("/admin/user/reset")){String temp=app(req).getUserService().resetPassword(admin,WebUtil.requiredLong(req,"userId"));if(WebUtil.isAjax(req))WebUtil.json(resp,200,Result.ok("密码已重置，请安全交付一次性密码",WebUtil.params("temporaryPassword",temp)));else{resp.setContentType("text/plain;charset=UTF-8");resp.getWriter().write("一次性临时密码：" + temp + "\n请刷新后立即通知用户修改。");}}
        else if(p.equals("/admin/review/item")){app(req).getReviewService().reviewItem(admin,WebUtil.requiredLong(req,"itemId"),"approve".equalsIgnoreCase(req.getParameter("decision"))||"adopted".equalsIgnoreCase(req.getParameter("decision")),req.getParameter("reason"),uri,ip);success(req,resp,"审核完成",null,"/admin/review");}
        else if(p.equals("/admin/item/complete")){app(req).getReviewService().completeHandover(admin,WebUtil.requiredLong(req,"itemId"),uri,ip);success(req,resp,"已确认交接完成",null,"/admin/items");}
        else if(p.equals("/admin/category/save")){app(req).getReferenceDataService().saveCategory(WebUtil.longParam(req,"id"),req.getParameter("name"),req.getParameter("description"),req.getParameter("status"),WebUtil.intParam(req,"sortNo",0));success(req,resp,"分类已保存",null,"/admin/categories");}
        else if(p.equals("/admin/category/status")){app(req).getReferenceDataService().updateCategoryStatus(WebUtil.requiredLong(req,"id"),req.getParameter("status"));success(req,resp,"分类状态已更新",null,"/admin/categories");}
        else if(p.equals("/admin/location/save")){app(req).getReferenceDataService().saveLocation(WebUtil.longParam(req,"id"),req.getParameter("name"),req.getParameter("description"),req.getParameter("status"),WebUtil.intParam(req,"sortNo",0));success(req,resp,"地点已保存",null,"/admin/locations");}
        else if(p.equals("/admin/location/status")){app(req).getReferenceDataService().updateLocationStatus(WebUtil.requiredLong(req,"id"),req.getParameter("status"));success(req,resp,"地点状态已更新",null,"/admin/locations");}
        else if(p.equals("/admin/notice/save")){app(req).getNoticeService().save(WebUtil.longParam(req,"id"),req.getParameter("title"),req.getParameter("content"),req.getParameter("status"),admin);success(req,resp,"公告已保存",null,"/admin/notices");}
        else if(p.equals("/admin/notice/status")){app(req).getNoticeService().updateStatus(WebUtil.requiredLong(req,"id"),req.getParameter("status"));success(req,resp,"公告状态已更新",null,"/admin/notices");}
        else if(p.equals("/admin/notice/delete")){app(req).getNoticeService().delete(WebUtil.requiredLong(req,"id"));success(req,resp,"公告已删除",null,"/admin/notices");}
        else if(p.equals("/admin/comment/delete")){app(req).getCommentService().delete(admin,Constants.ROLE_ADMIN,WebUtil.requiredLong(req,"id"),uri,ip);success(req,resp,"留言已删除",null,"/admin/comments");}
        else if(p.equals("/admin/report/process")){app(req).getReportService().process(admin,WebUtil.requiredLong(req,"reportId"),req.getParameter("decision"),req.getParameter("result"),WebUtil.boolParam(req,"removeTarget"),uri,ip);success(req,resp,"举报已处理",null,"/admin/reports");}
        else if(p.equals("/admin/claim/review")){app(req).getClaimService().review(admin,WebUtil.requiredLong(req,"claimId"),req.getParameter("decision"),req.getParameter("reason"),uri,ip);success(req,resp,"认领申请已处理",null,"/admin/claims");}
        else if(p.equals("/admin/match/generate")){int count=app(req).getMatchService().generate(admin,WebUtil.requiredLong(req,"itemId"),uri,ip).size();success(req,resp,"已生成匹配候选",WebUtil.params("count",count),"/admin/matches");}
        else if(p.equals("/admin/match/confirm")){app(req).getMatchService().confirm(admin,WebUtil.requiredLong(req,"matchId"),uri,ip);success(req,resp,"匹配已确认",null,"/admin/matches");}
        else if(p.equals("/admin/match/reject")){app(req).getMatchService().reject(admin,WebUtil.requiredLong(req,"matchId"),req.getParameter("reason"),uri,ip);success(req,resp,"匹配已驳回",null,"/admin/matches");}
        else if(p.equals("/admin/ai/suggestion/review")){app(req).getAiService().reviewSuggestion(admin,WebUtil.requiredLong(req,"suggestionId"),WebUtil.boolParam(req,"adopt"),req.getParameter("reason"),uri,ip);success(req,resp,"AI 建议已处理",null,"/admin/ai-suggestions");}
        else fail(req,resp,404,"NOT_FOUND","后台接口不存在");
    });}
    private String emptyToNull(String v){return v==null||v.trim().isEmpty()?null:v.trim();}
}
