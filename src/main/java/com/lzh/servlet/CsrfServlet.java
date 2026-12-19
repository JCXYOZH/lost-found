package com.lzh.servlet;

import com.lzh.common.Result;
import com.lzh.common.WebUtil;
import com.lzh.filter.CsrfFilter;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.Collections;

public class CsrfServlet extends BaseServlet {
    protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws IOException{WebUtil.json(resp,200,Result.ok(Collections.singletonMap("token",CsrfFilter.token(req.getSession(true)))));}
}
