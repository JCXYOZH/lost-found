<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="修改密码"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="account-page-main">
  <div class="page-heading"><div><span class="eyebrow-label"><ui:icon name="lock"/>登录安全</span><h1>修改密码</h1><p class="text-secondary mb-0">首次使用管理员或重置的一次性密码时，必须先完成修改。</p></div></div>
  <ui:personal-nav active="password"/>
  <div class="form-card form-card-narrow panel-card">
    <div class="form-card-head"><div class="auth-icon-tile mb-0"><ui:icon name="lock"/></div><div><h2 class="h5 mb-1">更新登录密码</h2><p class="small text-secondary mb-0">修改成功后请妥善保管新密码；若忘记密码，请联系管理员重置一次性密码。</p></div></div>
    <div class="form-hint-panel">新密码长度为 <strong>8–72 位</strong>，必须同时包含字母和数字。建议不要与用户名或其他网站密码相同。</div>
    <form action="${ctx}/user/password/update" method="post" data-ajax="true" data-success-redirect="${ctx}/home">
      <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
      <div class="mb-3"><label class="form-label" for="currentPassword">当前密码<span class="req" aria-hidden="true">*</span></label><input class="form-control" id="currentPassword" type="password" name="currentPassword" required autocomplete="current-password"></div>
      <div class="mb-3"><label class="form-label" for="newPassword">新密码<span class="req" aria-hidden="true">*</span></label><input class="form-control" id="newPassword" type="password" name="newPassword" required minlength="8" maxlength="72" autocomplete="new-password"><div class="form-text">至少 8 位并同时包含字母和数字，最长 72 位。</div></div>
      <div class="mb-4"><label class="form-label" for="confirmPassword">确认新密码<span class="req" aria-hidden="true">*</span></label><input class="form-control" id="confirmPassword" type="password" name="confirmPassword" required minlength="8" maxlength="72" autocomplete="new-password"></div>
      <button class="btn btn-primary w-100" type="submit">更新密码</button>
    </form>
  </div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
