<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="注册账号"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="narrow-page-main">
  <div class="narrow-card wizard-card-compact">
    <div class="narrow-card-header">
      <div class="auth-icon-tile mb-0"><ui:icon name="user"/></div>
      <div><span class="eyebrow-label">加入拾光</span><h1 class="h2 fw-bold mb-1">创建账号</h1><p class="text-secondary small mb-0">用户名用于登录，昵称用于展示；邮箱和手机号选填。</p></div>
    </div>
    <p class="wizard-top-note small text-secondary"><span class="req" aria-hidden="true">*</span> 为必填项；分两步填写，通常 1 分钟内即可完成。</p>
    <form action="${ctx}/user/register" method="post" data-ajax="true" data-success-redirect="${ctx}/user/login">
      <div class="wizard-progress" aria-label="注册步骤">
        <div class="wizard-progress-track"><span class="wizard-progress-fill" style="width:50%"></span></div>
        <div class="wizard-step is-active" data-step-indicator="1" aria-current="step">
          <span class="wizard-step-num">1</span>
          <div class="wizard-step-text"><strong>账号与密码</strong><span class="small text-secondary d-block">登录凭据与个人昵称</span></div>
        </div>
        <div class="wizard-step" data-step-indicator="2" aria-current="false">
          <span class="wizard-step-num">2</span>
          <div class="wizard-step-text"><strong>联系方式</strong><span class="small text-secondary d-block">选填，可随时完善</span></div>
        </div>
      </div>
      <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
      <section class="wizard-panel is-active" data-step-panel="1" aria-label="第一步：账号与密码">
        <div class="row g-4">
          <div class="col-md-6"><label class="form-label" for="username">用户名<span class="req" aria-hidden="true">*</span></label><input class="form-control" id="username" name="username" required minlength="4" maxlength="30" pattern="[A-Za-z0-9_]+" autocomplete="username" placeholder="设置登录用户名"><div class="form-text">4–30 位字母、数字或下划线</div></div>
          <div class="col-md-6"><label class="form-label" for="nickname">昵称<span class="req" aria-hidden="true">*</span></label><input class="form-control" id="nickname" name="nickname" required maxlength="50" autocomplete="nickname" placeholder="用于公开展示的称呼"><div class="form-text">最长 50 个字符</div></div>
          <div class="col-md-6">
            <label class="form-label" for="password">密码<span class="req" aria-hidden="true">*</span></label>
            <input class="form-control" id="password" type="password" name="password" required minlength="8" maxlength="72" autocomplete="new-password" placeholder="设置登录密码" aria-describedby="pwdRuleHint">
            <div class="form-text" id="pwdRuleHint">至少 8 位并同时包含字母和数字，最长 72 位</div>
            <div class="pwd-strength" data-pwd-meter="password" aria-live="polite">
              <div class="pwd-strength-head"><span class="pwd-strength-title">密码强度</span><span class="pwd-strength-badge" data-pwd-label data-tone="muted">未输入</span></div>
              <div class="pwd-bar" data-level="0" data-tone="muted"><i></i><i></i><i></i><i></i></div>
              <ul class="pwd-checklist">
                <li data-rule="lenOk"><span class="rule-dot"></span>8 位以上</li>
                <li data-rule="letter"><span class="rule-dot"></span>含字母</li>
                <li data-rule="digit"><span class="rule-dot"></span>含数字</li>
                <li data-rule="complex" class="rule-bonus"><span class="rule-dot"></span>大小写/符号加分</li>
              </ul>
            </div>
          </div>
          <div class="col-md-6"><label class="form-label" for="confirmPassword">确认密码<span class="req" aria-hidden="true">*</span></label><input class="form-control" id="confirmPassword" type="password" name="confirmPassword" required minlength="8" maxlength="72" autocomplete="new-password" placeholder="再次输入密码"></div>
        </div>
        <div class="wizard-security-banner">
          <div class="wizard-security-head"><ui:icon name="shield-check"/><strong>设置安全好密码</strong><span class="security-tag">仅用于本平台登录</span></div>
          <ul class="wizard-security-list">
            <li>不与其他重要账号共用同一密码</li>
            <li>避免生日、手机号或连续数字</li>
            <li>平台绝不会私信索要您的密码</li>
          </ul>
        </div>
      </section>
      <section class="wizard-panel" data-step-panel="2" aria-label="第二步：联系方式">
        <div class="wizard-step-summary small" data-step-summary>账号信息已填写，可按需补充联系方式</div>
        <div class="row g-4">
          <div class="col-md-6"><label class="form-label" for="email">邮箱 <span class="optional-label">（选填）</span></label><input class="form-control" id="email" type="email" name="email" maxlength="120" autocomplete="email" placeholder="name@example.com"><div class="form-text"><ui:icon name="mail"/> 用于接收账号相关核验信息（非公开必填）</div></div>
          <div class="col-md-6"><label class="form-label" for="phone">手机号 <span class="optional-label">（选填）</span></label><input class="form-control" id="phone" name="phone" maxlength="30" autocomplete="tel" placeholder="便于核对联系信息"><div class="form-text"><ui:icon name="phone"/> 用于失物认领核对，支持仅数字或常见分隔符</div></div>
        </div>
        <div class="privacy-guide-card">
          <div class="privacy-guide-head"><ui:icon name="lock"/><strong>联系方式如何被保护？</strong><span class="badge text-bg-light border">可留空直接注册</span></div>
          <ul class="privacy-guide-list">
            <li><ui:icon name="check-circle"/><span><strong>默认脱敏展示：</strong>其他普通用户和游客只能看到脱敏后的联系信息。</span></li>
            <li><ui:icon name="shield-check"/><span><strong>权属核验可见：</strong>仅发布者本人、管理员及授权核验流程按权限查看。</span></li>
            <li><ui:icon name="info"/><span><strong>选填无门槛：</strong>本页两项均可暂时留空，不影响创建账号。</span></li>
          </ul>
        </div>
      </section>
      <div class="d-flex flex-column flex-sm-row align-items-sm-center gap-3 mt-4 pt-2 wizard-submit-row">
        <button class="btn btn-primary btn-lg px-4 wizard-submit-btn" type="submit">注册</button>
        <span class="small text-secondary">已有账号？<a class="fw-semibold text-decoration-none ms-1" href="${ctx}/user/login">返回登录</a></span>
      </div>
    </form>
    <div class="wizard-external-nav" data-wizard-nav hidden>
      <button type="button" class="btn btn-outline-primary btn-lg px-4" data-wizard-prev hidden><ui:icon name="arrow-left"/> 上一步</button>
      <button type="button" class="btn btn-primary btn-lg px-4" data-wizard-next>下一步：联系方式 <ui:icon name="arrow-right"/></button>
    </div>
  </div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
