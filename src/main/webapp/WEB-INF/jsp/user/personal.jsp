<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="个人中心"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="account-page-main">
  <div class="page-heading">
    <div><span class="eyebrow-label"><ui:icon name="user"/>个人空间</span><h1>个人中心</h1><p class="text-secondary mb-0">管理你的发布、收藏、留言、认领和账号资料。</p></div>
    <a class="btn btn-primary" href="${ctx}/item/publish"><ui:icon name="edit"/> 发布新信息</a>
  </div>
  <ui:personal-nav active="home"/>
  <section class="account-hero">
    <div class="account-hero-icon"><ui:icon name="user"/></div>
    <div class="flex-grow-1">
      <span class="account-role-badge">${sessionScope.loginRole eq 'admin' ? '管理员账号' : '普通用户账号'}</span>
      <h2>你好，<c:out value="${sessionScope.loginUsername}"/></h2>
      <p>在这里集中查看你发布的线索、认领申请和互动记录，也可以随时维护个人资料与登录密码。</p>
    </div>
    <div class="account-hero-actions d-flex flex-wrap gap-2">
      <a class="btn btn-light btn-sm" href="${ctx}/user/profile">资料设置</a>
      <a class="btn btn-outline-light btn-sm" href="${ctx}/user/password">安全设置</a>
    </div>
  </section>
  <section class="account-hub-grid" aria-label="个人功能入口">
    <a class="account-hub-card" href="${ctx}/personal/posts"><div class="hub-icon tone-teal"><ui:icon name="package"/></div><h2>我的发布</h2><p>查看审核状态、关闭或删除信息</p><span class="hub-link">进入管理<ui:icon name="arrow-right"/></span></a>
    <a class="account-hub-card" href="${ctx}/personal/favorites"><div class="hub-icon tone-amber"><ui:icon name="star"/></div><h2>我的收藏</h2><p>快速回看关注的失物和拾物</p><span class="hub-link">查看收藏<ui:icon name="arrow-right"/></span></a>
    <a class="account-hub-card" href="${ctx}/personal/comments"><div class="hub-icon tone-blue"><ui:icon name="message"/></div><h2>我的留言</h2><p>查看或删除自己发表的留言</p><span class="hub-link">管理留言<ui:icon name="arrow-right"/></span></a>
    <a class="account-hub-card" href="${ctx}/personal/claims"><div class="hub-icon tone-violet"><ui:icon name="file-text"/></div><h2>我的认领</h2><p>跟踪认领申请、风险提示和结果</p><span class="hub-link">跟踪认领<ui:icon name="arrow-right"/></span></a>
  </section>
  <div class="panel-card account-security-bar mt-4">
    <div class="d-flex align-items-center gap-3"><div class="security-icon"><ui:icon name="shield-check"/></div><div><h2 class="h6 mb-1">账号与安全</h2><p class="small text-secondary mb-0">当前账号：<strong><c:out value="${sessionScope.loginUsername}"/></strong></p></div></div>
    <div class="d-flex flex-wrap gap-2"><a class="btn btn-sm btn-outline-primary" href="${ctx}/user/profile">修改资料</a><a class="btn btn-sm btn-outline-secondary" href="${ctx}/user/password">修改密码</a></div>
  </div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
