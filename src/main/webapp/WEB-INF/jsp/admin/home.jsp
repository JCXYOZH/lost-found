<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="后台首页"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main class="container py-4 py-lg-5">
<div class="page-heading"><div><h1>后台工作台</h1><p class="text-secondary mb-0">审核、认领、匹配与 AI 建议统一处理入口。</p></div></div>
<div class="row g-3 mb-4">
<div class="col-6 col-lg-3"><div class="card stat-card"><div class="card-body"><div class="text-secondary small">认领处理完成率</div><div class="stat-value">${stats.claimCompletionRate}%</div><a class="small" href="${ctx}/admin/claims">查看认领</a></div></div></div>
<div class="col-6 col-lg-3"><div class="card stat-card"><div class="card-body"><div class="text-secondary small">已发布物品分类数</div><div class="stat-value">${stats.categoryDistribution.size()}</div><a class="small" href="${ctx}/admin/items">物品管理</a></div></div></div>
<div class="col-6 col-lg-3"><div class="card stat-card"><div class="card-body"><div class="text-secondary small">校园地点分布项</div><div class="stat-value">${stats.locationDistribution.size()}</div><a class="small" href="${ctx}/admin/statistics">统计图表</a></div></div></div>
<div class="col-6 col-lg-3"><div class="card stat-card"><div class="card-body"><div class="text-secondary small">近 7 天趋势点</div><div class="stat-value">${stats.publishTrend.size()}</div><a class="small" href="${ctx}/admin/statistics">查看趋势</a></div></div></div>
</div>
<div class="row g-3">
<div class="col-md-6 col-xl-4"><a class="text-decoration-none" href="${ctx}/admin/review"><div class="card feature-card"><div class="card-body"><div class="fs-2">✅</div><h2 class="h5 mt-2">物品审核</h2><p class="small text-secondary mb-0">通过或驳回待审核失物、拾物信息</p></div></div></a></div>
<div class="col-md-6 col-xl-4"><a class="text-decoration-none" href="${ctx}/admin/claims"><div class="card feature-card"><div class="card-body"><div class="fs-2">🧾</div><h2 class="h5 mt-2">认领处理</h2><p class="small text-secondary mb-0">核对说明、风险提示并确认交接</p></div></div></a></div>
<div class="col-md-6 col-xl-4"><a class="text-decoration-none" href="${ctx}/admin/matches"><div class="card feature-card"><div class="card-body"><div class="fs-2">🔗</div><h2 class="h5 mt-2">匹配记录</h2><p class="small text-secondary mb-0">查看规则与 AI 候选并确认</p></div></div></a></div>
<div class="col-md-6 col-xl-4"><a class="text-decoration-none" href="${ctx}/admin/ai-suggestions"><div class="card feature-card"><div class="card-body"><div class="fs-2">🤖</div><h2 class="h5 mt-2">AI 建议</h2><p class="small text-secondary mb-0">采纳分类关键词或评估辅助信息</p></div></div></a></div>
<div class="col-md-6 col-xl-4"><a class="text-decoration-none" href="${ctx}/admin/notices"><div class="card feature-card"><div class="card-body"><div class="fs-2">📢</div><h2 class="h5 mt-2">公告管理</h2><p class="small text-secondary mb-0">发布、编辑、上线或下线平台公告</p></div></div></a></div>
<div class="col-md-6 col-xl-4"><a class="text-decoration-none" href="${ctx}/admin/reports"><div class="card feature-card"><div class="card-body"><div class="fs-2">🚩</div><h2 class="h5 mt-2">举报处理</h2><p class="small text-secondary mb-0">核查举报并执行下架或删除</p></div></div></a></div>
<div class="col-md-6 col-xl-4"><a class="text-decoration-none" href="${ctx}/admin/statistics"><div class="card feature-card"><div class="card-body"><div class="fs-2">📊</div><h2 class="h5 mt-2">统计图表</h2><p class="small text-secondary mb-0">地点、类型、状态、完成率和趋势</p></div></div></a></div>
</div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
