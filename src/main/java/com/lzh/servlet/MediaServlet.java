package com.lzh.servlet;

import com.lzh.common.*;
import com.lzh.service.ItemService;
import javax.servlet.http.*;
import java.io.IOException;

public class MediaServlet extends BaseServlet {
    protected void doGet(HttpServletRequest req,HttpServletResponse resp){execute(req,resp,()->{
        String p=path(req);String idPart=p.substring(p.lastIndexOf('/')+1);long id;try{id=Long.parseLong(idPart);}catch(NumberFormatException ex){throw new ServiceException(404,"NOT_FOUND","图片不存在");}
        ItemService.ImageResource image=app(req).getItemService().readImage(id,WebUtil.sessionUserId(req),WebUtil.sessionRole(req));
        resp.setStatus(200);resp.setContentType(image.getMimeType());resp.setHeader("Cache-Control","private, max-age=3600");resp.setContentLength(image.getContent().length);resp.getOutputStream().write(image.getContent());
    });}
}
