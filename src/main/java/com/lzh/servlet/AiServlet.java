package com.lzh.servlet;

import com.lzh.common.*;
import com.lzh.dto.ItemPublishDTO;
import com.lzh.vo.AiResultVO;
import javax.servlet.http.*;

public class AiServlet extends BaseServlet {
    protected void doPost(HttpServletRequest req,HttpServletResponse resp){execute(req,resp,()->{
        String p=path(req);Long uid=WebUtil.sessionUserId(req);
        if(p.equals("/ai/preview")){ItemPublishDTO dto=new ItemPublishDTO();dto.setItemType(req.getParameter("itemType"));dto.setTitle(req.getParameter("title"));dto.setDescription(req.getParameter("description"));dto.setColor(req.getParameter("color"));dto.setBrand(req.getParameter("brand"));dto.setCategoryId(WebUtil.longParam(req,"categoryId"));dto.setLocationId(WebUtil.longParam(req,"locationId"));dto.setLocationDetail(req.getParameter("locationDetail"));dto.setEventTime(DateUtil.parseForm(req.getParameter("eventTime")));WebUtil.json(resp,200,Result.ok(app(req).getAiService().previewItem(uid,dto)));}
        else if(p.equals("/ai/recommendations")){AiResultVO r=app(req).getAiService().recommend(uid,req.getRequestURI(),WebUtil.clientIp(req));WebUtil.json(resp,200,Result.ok(r));}
        else {requireAdmin(req);if(p.equals("/ai/analyze-item"))WebUtil.json(resp,200,Result.ok(app(req).getAiService().analyzeItem(uid,WebUtil.requiredLong(req,"itemId"),req.getRequestURI(),WebUtil.clientIp(req))));
            else if(p.equals("/ai/match"))WebUtil.json(resp,200,Result.ok(app(req).getAiService().rerankMatches(uid,WebUtil.requiredLong(req,"itemId"),req.getRequestURI(),WebUtil.clientIp(req))));
            else if(p.equals("/ai/claim-risk"))WebUtil.json(resp,200,Result.ok(app(req).getAiService().assessClaim(uid,WebUtil.requiredLong(req,"claimId"),req.getRequestURI(),WebUtil.clientIp(req))));
            else if(p.equals("/ai/comment-risk"))WebUtil.json(resp,200,Result.ok(app(req).getAiService().commentRisk(uid,WebUtil.requiredLong(req,"commentId"),req.getRequestURI(),WebUtil.clientIp(req))));
            else fail(req,resp,404,"NOT_FOUND","接口不存在");}
    });}
    private void requireAdmin(HttpServletRequest req){if(!Constants.ROLE_ADMIN.equals(WebUtil.sessionRole(req)))throw new ServiceException(403,"FORBIDDEN","需要管理员权限");}
}
