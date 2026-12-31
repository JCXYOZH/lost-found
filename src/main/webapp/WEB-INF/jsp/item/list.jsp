<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="失物招领"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="catalog-main">
  <div class="page-heading">
    <div><span class="eyebrow-label"><ui:icon name="package"/>公开线索库</span><h1>失物招领</h1><p class="text-secondary mb-0">共找到 ${page.total} 条公开信息</p></div>
    <a class="btn btn-primary" href="${ctx}/item/publish"><ui:icon name="edit"/> 发布信息</a>
  </div>
  <section class="panel-card filter-panel mb-4" aria-label="列表筛选">
    <div class="filter-panel-head"><span class="filter-panel-title"><ui:icon name="filter"/>筛选公开信息</span><a class="small text-decoration-none" href="${ctx}/item/list">重置筛选</a></div>
    <form action="${ctx}/item/list" method="get" class="row g-3 align-items-end">
      <div class="col-md-12 col-lg-5"><label class="form-label" for="keyword">关键词</label><input class="form-control" id="keyword" name="keyword" maxlength="80" value="<c:out value='${search.keyword}'/>" placeholder="标题、描述、颜色、品牌"></div>
      <div class="col-6 col-md-3 col-lg-2"><label class="form-label" for="itemType">类型</label><select class="form-select" id="itemType" name="itemType"><option value="">全部</option><option value="LOST" ${search.itemType eq 'LOST' ? 'selected' : ''}>失物</option><option value="FOUND" ${search.itemType eq 'FOUND' ? 'selected' : ''}>拾物</option></select></div>
      <div class="col-6 col-md-4 col-lg-2"><label class="form-label" for="categoryId">分类</label><select class="form-select" id="categoryId" name="categoryId"><option value="">全部分类</option><c:forEach items="${categories}" var="cat"><option value="${cat.id}" ${search.categoryId == cat.id ? 'selected' : ''}><c:out value="${cat.name}"/></option></c:forEach></select></div>
      <div class="col-6 col-md-4 col-lg-2"><label class="form-label" for="locationId">地点</label><select class="form-select" id="locationId" name="locationId"><option value="">全部地点</option><c:forEach items="${locations}" var="loc"><option value="${loc.id}" ${search.locationId == loc.id ? 'selected' : ''}><c:out value="${loc.name}"/></option></c:forEach></select></div>
      <div class="col-6 col-md-4 col-lg-1 d-grid"><button class="btn btn-primary" type="submit">筛选</button></div>
    </form>
  </section>
  <c:choose>
    <c:when test="${empty page.items}">
      <div class="panel-card empty-state"><div class="empty-icon"><ui:icon name="search"/></div><p>没有找到符合条件的公开信息</p><a class="btn btn-outline-primary btn-sm" href="${ctx}/item/list">清除筛选</a></div>
    </c:when>
    <c:otherwise>
      <div class="results-toolbar"><div class="result-count">公开信息 <strong>${page.total}</strong> 条</div><a class="small text-decoration-none" href="${ctx}/item/search"><ui:icon name="compass"/> 需要按时间范围查找？试试智能搜索</a></div>
      <div class="row g-4 item-grid">
        <c:forEach items="${page.items}" var="it"><div class="col-md-6 col-xl-4"><ui:item-card item="${it}"/></div></c:forEach>
      </div>
    </c:otherwise>
  </c:choose>
  <%@ include file="/WEB-INF/jsp/common/pagination.jspf" %>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
