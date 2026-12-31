<%@ tag pageEncoding="UTF-8" %>
<%@ attribute name="active" required="true" type="java.lang.String" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pnCtx" value="${pageContext.request.contextPath}"/>
<nav class="personal-nav" aria-label="个人中心导航">
  <a class="personal-nav-link ${active eq 'home' ? 'is-active' : ''}" href="${pnCtx}/personal"<c:if test="${active eq 'home'}"> aria-current="page"</c:if>><ui:icon name="grid"/><span>个人中心</span></a>
  <a class="personal-nav-link ${active eq 'posts' ? 'is-active' : ''}" href="${pnCtx}/personal/posts"<c:if test="${active eq 'posts'}"> aria-current="page"</c:if>><ui:icon name="package"/><span>我的发布</span></a>
  <a class="personal-nav-link ${active eq 'favorites' ? 'is-active' : ''}" href="${pnCtx}/personal/favorites"<c:if test="${active eq 'favorites'}"> aria-current="page"</c:if>><ui:icon name="star"/><span>我的收藏</span></a>
  <a class="personal-nav-link ${active eq 'claims' ? 'is-active' : ''}" href="${pnCtx}/personal/claims"<c:if test="${active eq 'claims'}"> aria-current="page"</c:if>><ui:icon name="file-text"/><span>我的认领</span></a>
  <a class="personal-nav-link ${active eq 'comments' ? 'is-active' : ''}" href="${pnCtx}/personal/comments"<c:if test="${active eq 'comments'}"> aria-current="page"</c:if>><ui:icon name="message"/><span>我的留言</span></a>
  <a class="personal-nav-link ${active eq 'profile' ? 'is-active' : ''}" href="${pnCtx}/user/profile"<c:if test="${active eq 'profile'}"> aria-current="page"</c:if>><ui:icon name="user"/><span>修改资料</span></a>
  <a class="personal-nav-link ${active eq 'password' ? 'is-active' : ''}" href="${pnCtx}/user/password"<c:if test="${active eq 'password'}"> aria-current="page"</c:if>><ui:icon name="lock"/><span>修改密码</span></a>
</nav>
