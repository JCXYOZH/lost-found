<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="注册账号"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main class="container py-4 py-lg-5">
<div class="row justify-content-center"><div class="col-lg-8"><div class="panel-card">
  <h1 class="h3 fw-bold mb-1">创建账号</h1><p class="text-secondary small mb-4">用户名用于登录，昵称用于展示；邮箱和手机号选填。</p>
  <form action="${ctx}/user/register" method="post" data-ajax="true" data-success-redirect="${ctx}/user/login">
    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
    <div class="row g-3">
      <div class="col-md-6"><label class="form-label" for="username">用户名</label><input class="form-control" id="username" name="username" required minlength="4" maxlength="30" pattern="[A-Za-z0-9_]+" autocomplete="username"><div class="form-text">4–30 位字母、数字或下划线</div></div>
      <div class="col-md-6"><label class="form-label" for="nickname">昵称</label><input class="form-control" id="nickname" name="nickname" required maxlength="50" autocomplete="nickname"></div>
      <div class="col-md-6"><label class="form-label" for="password">密码</label><input class="form-control" id="password" type="password" name="password" required minlength="8" maxlength="72" autocomplete="new-password"><div class="form-text">至少 8 位并同时包含字母和数字</div></div>
      <div class="col-md-6"><label class="form-label" for="confirmPassword">确认密码</label><input class="form-control" id="confirmPassword" type="password" name="confirmPassword" required minlength="8" maxlength="72" autocomplete="new-password"></div>
      <div class="col-md-6"><label class="form-label" for="email">邮箱</label><input class="form-control" id="email" type="email" name="email" maxlength="120" autocomplete="email"></div>
      <div class="col-md-6"><label class="form-label" for="phone">手机号</label><input class="form-control" id="phone" name="phone" maxlength="30" autocomplete="tel"></div>
    </div>
    <button class="btn btn-primary w-100 mt-4" type="submit">注册</button>
  </form>
  <p class="text-center small mt-3 mb-0">已有账号？<a href="${ctx}/user/login">返回登录</a></p>
</div></div></div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
