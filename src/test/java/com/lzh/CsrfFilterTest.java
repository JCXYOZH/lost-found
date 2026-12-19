package com.lzh;

import com.lzh.common.Constants;
import com.lzh.filter.CsrfFilter;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CsrfFilterTest {
    @Test void validatesSessionHeaderToken(){HttpSession session=mock(HttpSession.class);String token=CsrfFilter.token(session);when(session.getAttribute(Constants.SESSION_CSRF_TOKEN)).thenReturn(token);HttpServletRequest request=mock(HttpServletRequest.class);when(request.getSession(false)).thenReturn(session);when(request.getHeader(Constants.CSRF_HEADER)).thenReturn(token);assertTrue(CsrfFilter.valid(request));when(request.getHeader(Constants.CSRF_HEADER)).thenReturn("wrong");assertFalse(CsrfFilter.valid(request));}
}
