<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="修改资料"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="account-page-main">
  <div class="page-heading"><div><span class="eyebrow-label"><ui:icon name="user"/>账号资料</span><h1>修改个人资料</h1><p class="text-secondary mb-0">完善联系方式与昵称，公开页面的联系方式展示仍受脱敏规则保护。</p></div><a class="btn btn-outline-secondary" href="${ctx}/personal">返回个人中心</a></div>
  <ui:personal-nav active="profile"/>
  <div class="form-card panel-card">
    <div class="form-card-head"><div class="auth-icon-tile mb-0"><ui:icon name="user"/></div><div><h2 class="h5 mb-1">基本资料</h2><p class="small text-secondary mb-0">登录用户名：<strong><c:out value="${user.username}"/></strong></p></div></div>
    <form action="${ctx}/user/profile/update" method="post" data-ajax="true" data-success-redirect="${ctx}/user/profile">
      <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
      <div class="mb-3"><label class="form-label" for="nickname">昵称<span class="req" aria-hidden="true">*</span></label><input class="form-control" id="nickname" name="nickname" value="<c:out value='${user.nickname}'/>" required maxlength="50"><div class="form-text">最长 50 个字符，用于个人展示。</div></div>
      <div class="row g-3">
        <div class="col-md-6"><label class="form-label" for="email">邮箱 <span class="optional-label">（选填）</span></label><input class="form-control" id="email" type="email" name="email" value="<c:out value='${user.email}'/>" maxlength="120" placeholder="name@example.com"><div class="form-text">最长 120 个字符。</div></div>
        <div class="col-md-6"><label class="form-label" for="phone">手机号 <span class="optional-label">（选填）</span></label><input class="form-control" id="phone" name="phone" value="<c:out value='${user.phone}'/>" maxlength="30" placeholder="便于平台核对"><div class="form-text">最长 30 个字符。</div></div>
      </div>
      <div class="d-flex flex-wrap align-items-center gap-3 mt-4 pt-3 border-top"><button class="btn btn-primary px-4" type="submit">保存资料</button><span class="small text-secondary">保存成功后页面将自动刷新最新信息</span></div>
    </form>
  </div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
