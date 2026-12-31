package com.lzh.servlet;

import com.lzh.common.*;
import com.lzh.dto.*;
import com.lzh.filter.CsrfFilter;
import com.lzh.model.Item;
import com.lzh.model.ItemImage;
import com.lzh.vo.ItemDetailVO;
import javax.servlet.http.*;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class ItemServlet extends BaseServlet {
    protected void doGet(HttpServletRequest req,HttpServletResponse resp){execute(req,resp,()->{
        String p=path(req);
        if(p.equals("/item/list")||p.equals("/item/search")){
            ItemSearchDTO dto=parseSearch(req);dto.setStatus("public");dto.setPageSize(pageSizeCookie(req,dto.getPageSize()));
            req.setAttribute("page",app(req).getItemService().search(dto));req.setAttribute("categories",app(req).getReferenceDataService().categories(true));req.setAttribute("locations",app(req).getReferenceDataService().locations(true));req.setAttribute("search",dto);
            WebUtil.forward(req,resp,p.equals("/item/search")?"/WEB-INF/jsp/item/search.jsp":"/WEB-INF/jsp/item/list.jsp");
        }else if(p.equals("/item/detail")){
            ItemDetailVO detail=app(req).getItemService().detail(WebUtil.requiredLong(req,"id"),WebUtil.sessionUserId(req),WebUtil.sessionRole(req),req.getRequestURI(),WebUtil.clientIp(req));req.setAttribute("detail",detail);req.setAttribute("images",detail.getImages());WebUtil.forward(req,resp,"/WEB-INF/jsp/item/detail.jsp");
        }else if(p.equals("/item/publish")){Long editId=WebUtil.longParam(req,"itemId");if(editId!=null){Item edit=app(req).getItemService().editable(WebUtil.sessionUserId(req),editId);req.setAttribute("editItem",edit);req.setAttribute("editImages",app(req).getItemService().detail(editId,WebUtil.sessionUserId(req),WebUtil.sessionRole(req),req.getRequestURI(),WebUtil.clientIp(req)).getImages());req.setAttribute("editEventTime",edit.getEventTime()==null?null:edit.getEventTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));}req.setAttribute("categories",app(req).getReferenceDataService().categories(true));req.setAttribute("locations",app(req).getReferenceDataService().locations(true));WebUtil.forward(req,resp,"/WEB-INF/jsp/item/publish.jsp");}
        else fail(req,resp,404,"NOT_FOUND","页面不存在");
    });}
    protected void doPost(HttpServletRequest req,HttpServletResponse resp){execute(req,resp,()->{
        String p=path(req);long uid=WebUtil.sessionUserId(req);
        if(p.equals("/item/publish")){requireMultipartCsrf(req);ItemPublishDTO dto=parsePublish(req);Long editId=WebUtil.longParam(req,"itemId");dto.setItemId(editId);if(editId==null){long id=app(req).getItemService().publish(uid,dto,req.getRequestURI(),WebUtil.clientIp(req));success(req,resp,"发布成功，等待管理员审核",id,"/personal/posts");}else{app(req).getItemService().edit(uid,dto,req.getRequestURI(),WebUtil.clientIp(req));success(req,resp,"信息已更新并重新提交审核",editId,"/personal/posts");}}
        else if(p.equals("/item/delete")){app(req).getItemService().delete(uid,WebUtil.sessionRole(req),WebUtil.requiredLong(req,"id"),req.getRequestURI(),WebUtil.clientIp(req));success(req,resp,"已删除",null,"/personal/posts");}
        else if(p.equals("/item/favorite")){boolean state=app(req).getItemService().toggleFavorite(uid,WebUtil.requiredLong(req,"id"),req.getRequestURI(),WebUtil.clientIp(req));success(req,resp,state?"已收藏":"已取消收藏",WebUtil.params("favorited",state),"/item/detail?id="+WebUtil.requiredLong(req,"id"));}
        else if(p.equals("/item/close")){long id=WebUtil.requiredLong(req,"id");app(req).getReviewService().close(uid,WebUtil.sessionRole(req),id,req.getRequestURI(),WebUtil.clientIp(req));success(req,resp,"信息已关闭",null,"/personal/posts");}
        else fail(req,resp,404,"NOT_FOUND","接口不存在");
    });}
    private ItemSearchDTO parseSearch(HttpServletRequest req){ItemSearchDTO d=new ItemSearchDTO();d.setKeyword(req.getParameter("keyword"));d.setItemType(emptyToNull(req.getParameter("itemType")));d.setCategoryId(WebUtil.longParam(req,"categoryId"));d.setLocationId(WebUtil.longParam(req,"locationId"));d.setStartTime(DateUtil.parseForm(req.getParameter("startTime")));d.setEndTime(DateUtil.parseForm(req.getParameter("endTime")));d.setPage(WebUtil.intParam(req,"page",1));d.setPageSize(WebUtil.intParam(req,"pageSize",10));return d;}
    private ItemPublishDTO parsePublish(HttpServletRequest req)throws Exception{ItemPublishDTO d=new ItemPublishDTO();d.setItemType(req.getParameter("itemType"));d.setCategoryId(WebUtil.longParam(req,"categoryId"));d.setLocationId(WebUtil.longParam(req,"locationId"));d.setLocationDetail(req.getParameter("locationDetail"));d.setTitle(req.getParameter("title"));d.setDescription(req.getParameter("description"));d.setEventTime(DateUtil.parseForm(req.getParameter("eventTime")));d.setColor(req.getParameter("color"));d.setBrand(req.getParameter("brand"));d.setContactInfo(req.getParameter("contactInfo"));List<UploadedFile> files=new ArrayList<>();for(Part part:req.getParts()){if(!"images".equals(part.getName())||part.getSize()==0)continue;if(files.size()>=3)throw new ServiceException(400,"UPLOAD_LIMIT","每条信息最多上传3张图片");if(part.getSize()>Constants.MAX_ITEM_IMAGE_BYTES)throw new ServiceException(400,"UPLOAD_LIMIT","单张图片不能超过2MB");UploadedFile f=new UploadedFile();f.setOriginalName(part.getSubmittedFileName());f.setContentType(part.getContentType());f.setContent(readBytes(part.getInputStream(),Constants.MAX_ITEM_IMAGE_BYTES+1));files.add(f);}d.setImages(files);return d;}
    private void requireMultipartCsrf(HttpServletRequest req)throws Exception{String sent=req.getHeader(Constants.CSRF_HEADER);if(sent==null){for(Part part:req.getParts())if(Constants.CSRF_PARAMETER.equals(part.getName()))sent=new String(readBytes(part.getInputStream(),256),StandardCharsets.UTF_8);}Object stored=req.getSession(false)==null?null:req.getSession(false).getAttribute(Constants.SESSION_CSRF_TOKEN);if(!(stored instanceof String)||sent==null||!sent.equals(stored))throw new ServiceException(403,"CSRF_INVALID","请求校验失败，请刷新页面后重试");}
    private byte[] readBytes(InputStream in,long limit)throws Exception{try(InputStream s=in;ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[8192];int n,total=0;while((n=s.read(b))!=-1){total+=n;if(total>limit)throw new ServiceException(400,"UPLOAD_LIMIT","文件大小超过限制");out.write(b,0,n);}return out.toByteArray();}}
    private int pageSizeCookie(HttpServletRequest req,int requested){try{for(Cookie c:req.getCookies()==null?new Cookie[0]:req.getCookies())if(Constants.COOKIE_PAGE_SIZE.equals(c.getName())){int n=Integer.parseInt(c.getValue());if(n==10||n==20||n==50)return n;}}catch(Exception ignored){}return requested;}
    private String emptyToNull(String v){return v==null||v.trim().isEmpty()?null:v.trim();}
}
