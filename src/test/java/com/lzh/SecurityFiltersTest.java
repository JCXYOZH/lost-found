package com.lzh;

import com.lzh.common.Constants;
import com.lzh.filter.AdminRoleFilter;
import com.lzh.filter.AuthFilter;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import javax.servlet.FilterChain;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class SecurityFiltersTest {
    @Test void authFilterRedirectsAnonymousProtectedRequestAndSavesTarget()throws Exception{HttpServletRequest req=mock(HttpServletRequest.class);HttpServletResponse resp=mock(HttpServletResponse.class);HttpSession session=mock(HttpSession.class);FilterChain chain=mock(FilterChain.class);when(req.getRequestURI()).thenReturn("/lost-found/personal/posts");when(req.getContextPath()).thenReturn("/lost-found");when(req.getMethod()).thenReturn("GET");when(req.getSession(false)).thenReturn(null);when(req.getSession(true)).thenReturn(session);when(req.getHeader("X-Requested-With")).thenReturn(null);when(req.getHeader("Accept")).thenReturn(null);new AuthFilter().doFilter(req,resp,chain);verify(resp).sendRedirect("/lost-found/user/login");verify(session).setAttribute(eq(Constants.SESSION_SAVED_REQUEST),contains("/personal/posts"));verifyNoInteractions(chain);}
    @Test void adminFilterAllowsAdminAndBlocksNormalUser()throws Exception{HttpServletRequest req=mock(HttpServletRequest.class);HttpServletResponse resp=mock(HttpServletResponse.class);HttpSession session=mock(HttpSession.class);FilterChain chain=mock(FilterChain.class);when(req.getRequestURI()).thenReturn("/lost-found/admin/users");when(req.getContextPath()).thenReturn("/lost-found");when(req.getSession(false)).thenReturn(session);when(session.getAttribute(Constants.SESSION_ROLE)).thenReturn(Constants.ROLE_USER);when(req.getHeader("X-Requested-With")).thenReturn(null);when(req.getHeader("Accept")).thenReturn(null);new AdminRoleFilter().doFilter(req,resp,chain);verify(resp).sendRedirect("/lost-found/admin/login");verifyNoInteractions(chain);when(session.getAttribute(Constants.SESSION_ROLE)).thenReturn(Constants.ROLE_ADMIN);new AdminRoleFilter().doFilter(req,resp,chain);verify(chain).doFilter(req,resp);}
}
