<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="用户登录"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main class="container py-4 py-lg-5">
<div class="row justify-content-center"><div class="col-md-7 col-lg-5"><div class="panel-card">
  <div class="text-center mb-4"><div class="fs-1">🔐</div><h1 class="h3 fw-bold">用户登录</h1><p class="text-secondary small">登录后可发布、收藏、留言和申请认领</p></div>
  <form action="${ctx}/user/login" method="post" data-ajax="true" data-success-redirect="${ctx}/home">
    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
    <div class="mb-3"><label class="form-label" for="username">用户名</label><input class="form-control" id="username" name="username" value="<c:out value='${rememberedUsername}'/>" required maxlength="30" autocomplete="username"></div>
    <div class="mb-3"><label class="form-label" for="password">密码</label><input class="form-control" id="password" name="password" type="password" required maxlength="72" autocomplete="current-password"></div>
    <div class="form-check mb-4"><input class="form-check-input" type="checkbox" id="rememberMe" name="rememberMe"><label class="form-check-label" for="rememberMe">记住用户名</label></div>
    <button class="btn btn-primary w-100" type="submit">登录</button>
  </form>
  <p class="text-center small mt-3 mb-0">还没有账号？<a href="${ctx}/user/register">立即注册</a></p>
</div></div></div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
