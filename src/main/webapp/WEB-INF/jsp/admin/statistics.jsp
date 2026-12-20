<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="统计图表"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main class="container py-4 py-lg-5">
<div id="statisticsRoot" data-range="${empty range ? 7 : range}">
<div class="page-heading"><div><h1>数据统计</h1><p class="text-secondary mb-0">数据来自实时数据库查询，图表随容器宽度自动调整。</p></div><div class="btn-group" role="group" aria-label="统计范围"><button class="btn btn-outline-primary" type="button" data-range="7">近 7 天</button><button class="btn btn-outline-primary" type="button" data-range="30">近 30 天</button></div></div>
<div class="row g-4">
  <div class="col-lg-6"><div class="panel-card h-100"><h2 class="h5">各地点物品数量</h2><div id="locationChart" class="chart-box"></div></div></div>
  <div class="col-lg-6"><div class="panel-card h-100"><h2 class="h5">热门物品分类</h2><div id="categoryChart" class="chart-box"></div></div></div>
  <div class="col-lg-4"><div class="panel-card h-100"><h2 class="h5">失物 / 拾物对比</h2><div id="typeChart" class="chart-box"></div></div></div>
  <div class="col-lg-4"><div class="panel-card h-100"><h2 class="h5">物品状态分布</h2><div id="statusChart" class="chart-box"></div></div></div>
  <div class="col-lg-4"><div class="panel-card h-100"><h2 class="h5">认领处理完成率</h2><div id="completionChart" class="chart-box"></div><p class="small text-secondary mb-0">口径：已通过和已拒绝占已进入处理结果申请的比例，不含已取消。</p></div></div>
  <div class="col-12"><div class="panel-card"><h2 class="h5">发布趋势</h2><div id="trendChart" class="chart-box" style="height:360px"></div></div></div>
</div>
</div>
<script src="${ctx}/webjars/echarts/5.5.1/dist/echarts.min.js"></script>
<script src="${ctx}/static/js/statistics.js"></script>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
