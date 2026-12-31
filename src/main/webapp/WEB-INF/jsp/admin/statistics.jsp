<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="统计图表"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="admin-work-main">
<div id="statisticsRoot" data-range="${empty range ? 7 : range}">
  <div class="page-heading">
    <div><span class="eyebrow-label"><ui:icon name="chart"/>数据洞察</span><h1>数据统计</h1><p class="text-secondary mb-0">地点、分类、类型、状态与完成率为累计口径；发布趋势支持近 7 / 30 天切换。</p></div>
    <span class="notice-count-chip">实时数据库查询</span>
  </div>
  <div class="row g-4">
    <div class="col-lg-6"><div class="panel-card h-100 chart-panel"><div class="section-title-row"><h2 class="h6 fw-bold">各地点物品数量</h2><span class="chart-unit">累计 · 件</span></div><div id="locationChart" class="chart-box" role="img" aria-label="各地点物品数量柱状图"></div></div></div>
    <div class="col-lg-6"><div class="panel-card h-100 chart-panel"><div class="section-title-row"><h2 class="h6 fw-bold">热门物品分类</h2><span class="chart-unit">累计 · 件</span></div><div id="categoryChart" class="chart-box" role="img" aria-label="热门物品分类柱状图"></div></div></div>
    <div class="col-lg-4"><div class="panel-card h-100 chart-panel"><div class="section-title-row"><h2 class="h6 fw-bold">失物 / 拾物对比</h2><span class="chart-unit">累计占比</span></div><div id="typeChart" class="chart-box" role="img" aria-label="失物与拾物对比饼图"></div></div></div>
    <div class="col-lg-4"><div class="panel-card h-100 chart-panel"><div class="section-title-row"><h2 class="h6 fw-bold">物品状态分布</h2><span class="chart-unit">状态占比</span></div><div id="statusChart" class="chart-box" role="img" aria-label="物品状态分布饼图"></div></div></div>
    <div class="col-lg-4"><div class="panel-card h-100 chart-panel"><div class="section-title-row"><h2 class="h6 fw-bold">认领处理完成率</h2><span class="chart-unit">当前值</span></div><div id="completionChart" class="chart-box" role="img" aria-label="认领处理完成率仪表盘"></div><p class="small text-secondary chart-footnote">口径：已通过和已拒绝占已进入处理结果申请的比例，不含已取消。</p></div></div>
    <div class="col-12"><div class="panel-card chart-panel"><div class="section-title-row trend-card-head"><div><h2 class="h6 fw-bold mb-1">发布趋势</h2><p class="small text-secondary mb-0">7/30 天切换仅作用于本趋势图，其余图表保持累计口径</p></div><div class="btn-group btn-group-sm" role="group" aria-label="统计范围"><button class="btn btn-outline-primary ${(empty range ? 7 : range) == 7 ? 'active' : ''}" type="button" data-range="7">近 7 天</button><button class="btn btn-outline-primary ${(empty range ? 7 : range) == 30 ? 'active' : ''}" type="button" data-range="30">近 30 天</button></div></div><div id="trendChart" class="chart-box chart-trend" role="img" aria-label="失物与拾物发布趋势折线图"></div></div></div>
  </div>
</div>
<script src="${ctx}/webjars/echarts/5.5.1/dist/echarts.min.js"></script>
<script src="${ctx}/static/js/statistics.js?v=20261230.8"></script>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
