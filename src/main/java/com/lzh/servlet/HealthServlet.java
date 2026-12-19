package com.lzh.servlet;

import com.lzh.common.Result;
import com.lzh.common.WebUtil;
import javax.servlet.http.*;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

public class HealthServlet extends BaseServlet {
    protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws IOException{
        Map<String,Object> data=new LinkedHashMap<>();data.put("status","UP");data.put("time",LocalDateTime.now());
        try{app(req).verifyDatabase();}catch(Exception ex){data.put("status","DOWN");WebUtil.json(resp,503,Result.error("DATABASE_UNAVAILABLE","数据库连接不可用"));return;}
        WebUtil.json(resp,200,Result.ok(data));
    }
}
