<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="用户登录"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="auth-main">
  <div class="auth-shell">
    <aside class="auth-aside d-none d-lg-flex">
      <div>
        <span class="hero-badge"><ui:icon name="lock"/>账号安全登录</span>
        <h2>欢迎回到拾光，<br>继续寻找那条重要线索。</h2>
        <p>登录后即可发布失物与拾物线索、跟踪审核状态，并通过受保护的方式提交认领申请。</p>
      </div>
      <ul class="auth-benefits">
        <li><span class="auth-benefit-icon"><ui:icon name="edit"/></span>发布信息经审核后公开，过程可追踪</li>
        <li><span class="auth-benefit-icon"><ui:icon name="shield-check"/></span>关键认领与处理记录统一留痕</li>
        <li><span class="auth-benefit-icon"><ui:icon name="lock"/></span>联系方式按角色与所有权自动脱敏</li>
      </ul>
    </aside>
    <section class="auth-form-side">
      <div class="auth-icon-tile"><ui:icon name="user"/></div>
      <h1 class="auth-title">用户登录</h1>
      <p class="auth-subtitle">登录后可发布、收藏、留言和申请认领</p>
      <form action="${ctx}/user/login" method="post" data-ajax="true" data-success-redirect="${ctx}/home">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
        <div class="mb-3">
          <label class="form-label" for="username">用户名<span class="req" aria-hidden="true">*</span></label>
          <input class="form-control form-control-lg" id="username" name="username" value="<c:out value='${rememberedUsername}'/>" required maxlength="30" autocomplete="username" placeholder="请输入用户名">
        </div>
        <div class="mb-3">
          <label class="form-label" for="password">密码<span class="req" aria-hidden="true">*</span></label>
          <input class="form-control form-control-lg" id="password" name="password" type="password" required maxlength="72" autocomplete="current-password" placeholder="请输入密码">
        </div>
        <div class="form-check mb-4"><input class="form-check-input" type="checkbox" id="rememberMe" name="rememberMe"><label class="form-check-label" for="rememberMe">记住用户名</label></div>
        <button class="btn btn-primary btn-lg w-100" type="submit">登录</button>
      </form>
      <p class="auth-footer-link">还没有账号？<a href="${ctx}/user/register">立即注册</a></p>
    </section>
  </div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
