<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="首页"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main class="container py-4 py-lg-5">
<section class="card hero-card mb-4">
  <div class="card-body p-4 p-lg-5">
    <div class="row align-items-center g-4">
      <div class="col-lg-8">
        <span class="badge text-bg-warning mb-3">校园失物招领 · 智能匹配</span>
        <h1 class="display-5 fw-bold mb-3">让每一件遗失，都有机会被找回</h1>
        <p class="lead text-white-50 mb-4">发布失物或拾物信息，检索校园地点与时间线索；系统辅助匹配、解释候选，管理员确认后生效。</p>
        <div class="d-flex flex-wrap gap-2 btn-mobile-block">
          <a class="btn btn-warning btn-lg px-4" href="${ctx}/item/publish">立即发布</a>
          <a class="btn btn-outline-light btn-lg px-4" href="${ctx}/item/list">浏览失物招领</a>
        </div>
      </div>
      <div class="col-lg-4 text-center d-none d-lg-block"><div style="font-size:7rem;line-height:1">🔎</div></div>
    </div>
  </div>
</section>
<div class="panel-card mb-4">
  <form action="${ctx}/item/search" method="get" class="row g-2 align-items-end">
    <div class="col-lg-8"><label class="form-label fw-semibold" for="homeKeyword">搜索物品线索</label><input class="form-control form-control-lg" id="homeKeyword" name="keyword" placeholder="例如：黑色耳机、校园卡、图书馆"></div>
    <div class="col-lg-2"><label class="form-label" for="homeType">类型</label><select class="form-select form-select-lg" id="homeType" name="itemType"><option value="">全部</option><option value="LOST">失物</option><option value="FOUND">拾物</option></select></div>
    <div class="col-lg-2 d-grid"><button class="btn btn-primary btn-lg" type="submit">搜索</button></div>
  </form>
  <div class="mt-3 d-flex flex-wrap gap-2"><a class="quick-pill" href="${ctx}/item/search?keyword=证件">证件卡类</a><a class="quick-pill" href="${ctx}/item/search?keyword=耳机">电子设备</a><a class="quick-pill" href="${ctx}/item/search?keyword=钥匙">钥匙</a><a class="quick-pill" href="${ctx}/item/search?keyword=雨伞">雨伞水杯</a></div>
</div>
<div class="row g-3">
  <div class="col-md-4"><div class="card feature-card"><div class="card-body"><div class="fs-2 mb-2">📝</div><h2 class="h5">规范发布</h2><p class="text-secondary small mb-3">填写时间、地点、颜色、品牌与联系方式，图片会经过格式、大小和内容校验。</p><a href="${ctx}/item/publish" class="stretched-link text-decoration-none">发布信息</a></div></div></div>
  <div class="col-md-4"><div class="card feature-card"><div class="card-body"><div class="fs-2 mb-2">🧭</div><h2 class="h5">检索与匹配</h2><p class="text-secondary small mb-3">按类型、分类、地点、时间筛选；规则引擎从六个维度形成候选，AI 提供排序与解释建议。</p><a href="${ctx}/item/list" class="stretched-link text-decoration-none">查看列表</a></div></div></div>
  <div class="col-md-4"><div class="card feature-card"><div class="card-body"><div class="fs-2 mb-2">🛡️</div><h2 class="h5">审核与留痕</h2><p class="text-secondary small mb-3">发布信息经管理员审核；认领通过平台申请，高风险提示、审核结果和关键操作均可追溯。</p><a href="${ctx}/notice/list" class="stretched-link text-decoration-none">查看公告</a></div></div></div>
</div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
