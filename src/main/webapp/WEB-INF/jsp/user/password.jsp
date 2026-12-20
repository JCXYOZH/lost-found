<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="修改密码"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main class="container py-4 py-lg-5">
<div class="row justify-content-center"><div class="col-md-8 col-lg-6"><div class="panel-card">
  <h1 class="h3 fw-bold mb-1">修改密码</h1><p class="text-secondary small mb-4">首次使用管理员或重置的一次性密码时，必须先完成修改。</p>
  <form action="${ctx}/user/password/update" method="post" data-ajax="true" data-success-redirect="${ctx}/home">
    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
    <div class="mb-3"><label class="form-label" for="currentPassword">当前密码</label><input class="form-control" id="currentPassword" type="password" name="currentPassword" required autocomplete="current-password"></div>
    <div class="mb-3"><label class="form-label" for="newPassword">新密码</label><input class="form-control" id="newPassword" type="password" name="newPassword" required minlength="8" maxlength="72" autocomplete="new-password"><div class="form-text">至少 8 位并同时包含字母和数字</div></div>
    <div class="mb-4"><label class="form-label" for="confirmPassword">确认新密码</label><input class="form-control" id="confirmPassword" type="password" name="confirmPassword" required minlength="8" maxlength="72" autocomplete="new-password"></div>
    <button class="btn btn-primary w-100" type="submit">更新密码</button>
  </form>
</div></div></div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
