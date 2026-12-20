<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="个人中心"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main class="container py-4 py-lg-5">
<div class="page-heading"><div><h1>个人中心</h1><p class="text-secondary mb-0">管理你的发布、收藏、留言、认领和账号资料。</p></div><a class="btn btn-primary" href="${ctx}/item/publish">发布新信息</a></div>
<div class="row g-3">
  <div class="col-md-6 col-xl-3"><a class="text-decoration-none" href="${ctx}/personal/posts"><div class="card feature-card"><div class="card-body"><div class="fs-2">📦</div><h2 class="h5 mt-2">我的发布</h2><p class="text-secondary small mb-0">查看审核状态、关闭或删除信息</p></div></div></a></div>
  <div class="col-md-6 col-xl-3"><a class="text-decoration-none" href="${ctx}/personal/favorites"><div class="card feature-card"><div class="card-body"><div class="fs-2">⭐</div><h2 class="h5 mt-2">我的收藏</h2><p class="text-secondary small mb-0">快速回看关注的失物和拾物</p></div></div></a></div>
  <div class="col-md-6 col-xl-3"><a class="text-decoration-none" href="${ctx}/personal/comments"><div class="card feature-card"><div class="card-body"><div class="fs-2">💬</div><h2 class="h5 mt-2">我的留言</h2><p class="text-secondary small mb-0">查看或删除自己发表的留言</p></div></div></a></div>
  <div class="col-md-6 col-xl-3"><a class="text-decoration-none" href="${ctx}/personal/claims"><div class="card feature-card"><div class="card-body"><div class="fs-2">🧾</div><h2 class="h5 mt-2">我的认领</h2><p class="text-secondary small mb-0">跟踪认领申请、风险提示和结果</p></div></div></a></div>
</div>
<div class="panel-card mt-4 d-flex flex-column flex-md-row justify-content-between align-items-md-center gap-3">
  <div><h2 class="h5 mb-1">账号与安全</h2><p class="text-secondary small mb-0">当前账号：<c:out value="${sessionScope.loginUsername}"/></p></div>
  <div class="d-flex gap-2"><a class="btn btn-outline-primary" href="${ctx}/user/profile">修改资料</a><a class="btn btn-outline-secondary" href="${ctx}/user/password">修改密码</a></div>
</div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
