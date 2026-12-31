<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="后台首页"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="admin-work-main">
  <div class="page-heading">
    <div><span class="eyebrow-label"><ui:icon name="grid"/>运营总览</span><h1>后台工作台</h1><p class="text-secondary mb-0">审核、认领、匹配与 AI 建议统一处理入口。</p></div>
    <a class="btn btn-outline-primary" href="${ctx}/admin/statistics"><ui:icon name="chart"/> 查看统计图表</a>
  </div>
  <div class="row g-3 mb-4 admin-stat-grid">
    <div class="col-sm-6 col-xl-3"><div class="card stat-card admin-stat-card"><div class="card-body"><div class="d-flex justify-content-between align-items-start"><span class="stat-label">认领处理完成率</span><span class="admin-stat-icon"><ui:icon name="check-circle"/></span></div><div class="stat-value mt-2">${stats.claimCompletionRate}%</div><a class="stat-link" href="${ctx}/admin/claims">查看认领<ui:icon name="arrow-right"/></a></div></div></div>
    <div class="col-sm-6 col-xl-3"><div class="card stat-card admin-stat-card"><div class="card-body"><div class="d-flex justify-content-between align-items-start"><span class="stat-label">已发布物品分类数</span><span class="admin-stat-icon warm"><ui:icon name="tag"/></span></div><div class="stat-value mt-2">${stats.categoryDistribution.size()}</div><a class="stat-link" href="${ctx}/admin/items">物品管理<ui:icon name="arrow-right"/></a></div></div></div>
    <div class="col-sm-6 col-xl-3"><div class="card stat-card admin-stat-card"><div class="card-body"><div class="d-flex justify-content-between align-items-start"><span class="stat-label">校园地点分布项</span><span class="admin-stat-icon"><ui:icon name="map-pin"/></span></div><div class="stat-value mt-2">${stats.locationDistribution.size()}</div><a class="stat-link" href="${ctx}/admin/statistics">统计图表<ui:icon name="arrow-right"/></a></div></div></div>
    <div class="col-sm-6 col-xl-3"><div class="card stat-card admin-stat-card"><div class="card-body"><div class="d-flex justify-content-between align-items-start"><span class="stat-label">近 7 天趋势点</span><span class="admin-stat-icon warm"><ui:icon name="calendar"/></span></div><div class="stat-value mt-2">${stats.publishTrend.size()}</div><a class="stat-link" href="${ctx}/admin/statistics">查看趋势<ui:icon name="arrow-right"/></a></div></div></div>
  </div>
  <div class="section-title-row mb-3"><div><span class="eyebrow-label mb-1">核心工作流</span><h2 class="h5 fw-bold">常用管理入口</h2></div><span class="small text-secondary">点击进入对应工作页面</span></div>
  <div class="row g-3">
    <div class="col-md-6 col-xl-4"><a class="admin-hub-card" href="${ctx}/admin/review"><span class="hub-card-icon"><ui:icon name="clipboard-check"/></span><h2 class="h5 mt-3">物品审核</h2><p class="small text-secondary mb-3">通过或驳回待审核失物、拾物信息</p><span class="hub-card-link">进入审核<ui:icon name="arrow-right"/></span></a></div>
    <div class="col-md-6 col-xl-4"><a class="admin-hub-card" href="${ctx}/admin/claims"><span class="hub-card-icon"><ui:icon name="file-text"/></span><h2 class="h5 mt-3">认领处理</h2><p class="small text-secondary mb-3">核对说明、风险提示并确认交接</p><span class="hub-card-link">处理认领<ui:icon name="arrow-right"/></span></a></div>
    <div class="col-md-6 col-xl-4"><a class="admin-hub-card" href="${ctx}/admin/matches"><span class="hub-card-icon"><ui:icon name="link"/></span><h2 class="h5 mt-3">匹配记录</h2><p class="small text-secondary mb-3">查看规则与 AI 候选并确认</p><span class="hub-card-link">查看匹配<ui:icon name="arrow-right"/></span></a></div>
    <div class="col-md-6 col-xl-4"><a class="admin-hub-card" href="${ctx}/admin/ai-suggestions"><span class="hub-card-icon"><ui:icon name="sparkles"/></span><h2 class="h5 mt-3">AI 建议</h2><p class="small text-secondary mb-3">采纳分类关键词或评估辅助信息</p><span class="hub-card-link">审阅建议<ui:icon name="arrow-right"/></span></a></div>
    <div class="col-md-6 col-xl-4"><a class="admin-hub-card" href="${ctx}/admin/notices"><span class="hub-card-icon"><ui:icon name="notice"/></span><h2 class="h5 mt-3">公告管理</h2><p class="small text-secondary mb-3">发布、编辑、上线或下线平台公告</p><span class="hub-card-link">管理公告<ui:icon name="arrow-right"/></span></a></div>
    <div class="col-md-6 col-xl-4"><a class="admin-hub-card" href="${ctx}/admin/reports"><span class="hub-card-icon"><ui:icon name="flag"/></span><h2 class="h5 mt-3">举报处理</h2><p class="small text-secondary mb-3">核查举报并执行下架或删除</p><span class="hub-card-link">核查举报<ui:icon name="arrow-right"/></span></a></div>
    <div class="col-md-6 col-xl-4"><a class="admin-hub-card" href="${ctx}/admin/statistics"><span class="hub-card-icon"><ui:icon name="chart"/></span><h2 class="h5 mt-3">统计图表</h2><p class="small text-secondary mb-3">地点、类型、状态、完成率和趋势</p><span class="hub-card-link">打开图表<ui:icon name="arrow-right"/></span></a></div>
  </div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
