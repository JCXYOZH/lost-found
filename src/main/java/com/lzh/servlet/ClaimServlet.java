package com.lzh.servlet;

import com.lzh.common.*;
import com.lzh.dto.ClaimDTO;
import javax.servlet.http.*;

public class ClaimServlet extends BaseServlet {
    protected void doGet(HttpServletRequest req,HttpServletResponse resp){execute(req,resp,()->{String p=path(req);if(p.equals("/claim/my")){req.setAttribute("page",app(req).getClaimService().byClaimant(WebUtil.sessionUserId(req),WebUtil.intParam(req,"page",1),WebUtil.intParam(req,"pageSize",10)));WebUtil.forward(req,resp,"/WEB-INF/jsp/user/claims.jsp");}else fail(req,resp,404,"NOT_FOUND","页面不存在");});}
    protected void doPost(HttpServletRequest req,HttpServletResponse resp){execute(req,resp,()->{String p=path(req);if(p.equals("/claim/submit")){ClaimDTO dto=new ClaimDTO();dto.setItemId(WebUtil.requiredLong(req,"itemId"));dto.setClaimReason(req.getParameter("claimReason"));dto.setProofText(req.getParameter("proofText"));long id=app(req).getClaimService().submit(WebUtil.sessionUserId(req),dto,req.getRequestURI(),WebUtil.clientIp(req));success(req,resp,"认领申请已提交",WebUtil.params("claimId",id),"/claim/my");}else if(p.equals("/claim/cancel")){long id=WebUtil.requiredLong(req,"id");app(req).getClaimService().cancel(WebUtil.sessionUserId(req),id,req.getRequestURI(),WebUtil.clientIp(req));success(req,resp,"认领申请已取消",null,"/claim/my");}else fail(req,resp,404,"NOT_FOUND","接口不存在");});}
}
