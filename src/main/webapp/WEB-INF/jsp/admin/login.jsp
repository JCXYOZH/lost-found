<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!doctype html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <meta name="csrf-token" content="${sessionScope.csrfToken}">
  <meta name="theme-color" content="#123b3f">
  <title>管理员登录 · 拾光</title>
  <link rel="stylesheet" href="${ctx}/webjars/bootstrap/5.3.3/css/bootstrap.min.css">
  <link rel="stylesheet" href="${ctx}/static/css/app.css?v=20261230.8">
</head>
<body class="admin-auth-page" data-context-path="${ctx}">
<%@ include file="/static/icons/sprite.svg" %>
<main id="mainContent" tabindex="-1" class="admin-auth-main">
  <div class="admin-auth-card">
    <section class="admin-auth-intro">
      <div>
        <div class="admin-auth-badge"><ui:icon name="shield-check"/>管理权限入口</div>
        <div class="mb-4 mt-2"><span class="brand-mark">拾</span></div>
        <h2>校园失物招领<br>管理与核验中心</h2>
        <p>统一处理物品审核、规则与 AI 匹配、认领裁决、举报治理和运营统计。</p>
      </div>
      <ul class="auth-benefits">
        <li><span class="auth-benefit-icon"><ui:icon name="clipboard-check"/></span>审核决定与处理理由全程记录</li>
        <li><span class="auth-benefit-icon"><ui:icon name="shield"/></span>AI 结果仅作辅助，最终由人工确认</li>
      </ul>
    </section>
    <section class="admin-auth-form">
      <div class="auth-icon-tile"><ui:icon name="lock"/></div>
      <h1 class="auth-title">管理后台</h1>
      <p class="auth-subtitle">仅管理员账号可登录，请使用受保护的管理凭据。</p>
      <form action="${ctx}/admin/login" method="post" data-ajax="true" data-success-redirect="${ctx}/admin/home">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
        <div class="mb-3"><label class="form-label" for="username">管理员用户名<span class="req" aria-hidden="true">*</span></label><input class="form-control form-control-lg" id="username" name="username" required maxlength="50" autocomplete="username" placeholder="请输入管理员用户名"></div>
        <div class="mb-4"><label class="form-label" for="password">密码<span class="req" aria-hidden="true">*</span></label><input class="form-control form-control-lg" id="password" name="password" type="password" required maxlength="72" autocomplete="current-password" placeholder="请输入管理员密码"></div>
        <button class="btn btn-primary btn-lg w-100" type="submit">进入后台</button>
      </form>
      <p class="auth-footer-link"><a href="${ctx}/home"><ui:icon name="arrow-left"/> 返回前台首页</a></p>
    </section>
  </div>
</main>
<footer class="app-footer admin-auth-footer"><div class="app-footer-inner"><div class="footer-brand-note"><span class="footer-dot"></span><span>拾光 · 校园失物招领与智能匹配平台</span></div><span class="footer-safety-tip">先核验，再认领；重要物品请通过平台留痕处理。</span></div></footer>
<script src="${ctx}/webjars/bootstrap/5.3.3/js/bootstrap.bundle.min.js"></script>
<script src="${ctx}/static/js/app.js?v=20261230.8"></script>
<script src="${ctx}/static/js/form-enhance.js?v=20261230.8"></script>
</body>
</html>
