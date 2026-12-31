<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="智能搜索"/>
<jsp:useBean id="search" class="com.lzh.dto.ItemSearchDTO" scope="request"/>
<c:set var="searchPath" value="/item/search"/>
<c:url var="ps10Url" value="${searchPath}"><c:param name="keyword" value="${search.keyword}"/><c:param name="itemType" value="${search.itemType}"/><c:param name="categoryId" value="${search.categoryId}"/><c:param name="locationId" value="${search.locationId}"/><c:param name="startTime" value="${search.startTime}"/><c:param name="endTime" value="${search.endTime}"/><c:param name="page" value="1"/><c:param name="pageSize" value="10"/></c:url>
<c:url var="ps20Url" value="${searchPath}"><c:param name="keyword" value="${search.keyword}"/><c:param name="itemType" value="${search.itemType}"/><c:param name="categoryId" value="${search.categoryId}"/><c:param name="locationId" value="${search.locationId}"/><c:param name="startTime" value="${search.startTime}"/><c:param name="endTime" value="${search.endTime}"/><c:param name="page" value="1"/><c:param name="pageSize" value="20"/></c:url>
<c:url var="ps50Url" value="${searchPath}"><c:param name="keyword" value="${search.keyword}"/><c:param name="itemType" value="${search.itemType}"/><c:param name="categoryId" value="${search.categoryId}"/><c:param name="locationId" value="${search.locationId}"/><c:param name="startTime" value="${search.startTime}"/><c:param name="endTime" value="${search.endTime}"/><c:param name="page" value="1"/><c:param name="pageSize" value="50"/></c:url>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="catalog-main">
  <div class="page-heading"><div><span class="eyebrow-label"><ui:icon name="compass"/>多维度组合检索</span><h1>智能搜索</h1><p class="text-secondary mb-0">组合时间、地点和物品特征，缩小候选范围</p></div></div>
  <section class="panel-card filter-panel mb-4" aria-label="智能搜索条件">
    <div class="filter-panel-head"><span class="filter-panel-title"><ui:icon name="filter"/>组合筛选条件</span><a class="small text-decoration-none" href="${ctx}/item/search">清空条件</a></div>
    <form action="${ctx}/item/search" method="get" class="row g-3 align-items-end">
      <div class="col-md-6 col-xl-4"><label class="form-label" for="keyword">关键词</label><input class="form-control" id="keyword" name="keyword" maxlength="80" value="<c:out value='${search.keyword}'/>" placeholder="例如：黑色耳机、图书馆"></div>
      <div class="col-6 col-md-3 col-xl-2"><label class="form-label" for="itemType">类型</label><select class="form-select" id="itemType" name="itemType"><option value="">全部</option><option value="LOST" ${search.itemType eq 'LOST' ? 'selected' : ''}>失物</option><option value="FOUND" ${search.itemType eq 'FOUND' ? 'selected' : ''}>拾物</option></select></div>
      <div class="col-6 col-md-6 col-xl-3"><label class="form-label" for="categoryId">分类</label><select class="form-select" id="categoryId" name="categoryId"><option value="">全部分类</option><c:forEach items="${categories}" var="cat"><option value="${cat.id}" ${search.categoryId == cat.id ? 'selected' : ''}><c:out value="${cat.name}"/></option></c:forEach></select></div>
      <div class="col-12 col-md-6 col-xl-3"><label class="form-label" for="locationId">地点</label><select class="form-select" id="locationId" name="locationId"><option value="">全部地点</option><c:forEach items="${locations}" var="loc"><option value="${loc.id}" ${search.locationId == loc.id ? 'selected' : ''}><c:out value="${loc.name}"/></option></c:forEach></select></div>
      <div class="col-md-6 col-lg-4"><label class="form-label" for="startTime">时间范围起</label><div class="datetime-field ${not empty search.startTime ? 'has-value' : ''}"><input class="form-control" id="startTime" type="datetime-local" name="startTime" value="${search.startTime}"><span class="datetime-placeholder" aria-hidden="true">选择开始时间</span></div></div>
      <div class="col-md-6 col-lg-4"><label class="form-label" for="endTime">时间范围止</label><div class="datetime-field ${not empty search.endTime ? 'has-value' : ''}"><input class="form-control" id="endTime" type="datetime-local" name="endTime" value="${search.endTime}"><span class="datetime-placeholder" aria-hidden="true">选择结束时间</span></div></div>
      <div class="col-lg-4 d-flex gap-2"><button class="btn btn-primary flex-grow-1" type="submit">开始搜索</button><a class="btn btn-outline-secondary" href="${ctx}/item/search">重置</a></div>
    </form>
  </section>
  <div class="results-toolbar">
    <div class="result-count">搜索结果 <strong>${page.total}</strong> 条</div>
    <div class="page-size-box"><span class="page-size-label">每页显示</span><div class="btn-group btn-group-sm" aria-label="每页数量"><a class="btn btn-outline-primary ${page.pageSize == 10 ? 'active' : ''}" href="${ps10Url}">10</a><a class="btn btn-outline-primary ${page.pageSize == 20 ? 'active' : ''}" href="${ps20Url}">20</a><a class="btn btn-outline-primary ${page.pageSize == 50 ? 'active' : ''}" href="${ps50Url}">50</a></div></div>
  </div>
  <c:choose>
    <c:when test="${empty page.items}"><div class="panel-card empty-state"><div class="empty-icon"><ui:icon name="compass"/></div><p>暂无匹配结果，可尝试减少筛选条件</p><a class="btn btn-outline-primary btn-sm" href="${ctx}/item/search">重置搜索条件</a></div></c:when>
    <c:otherwise><div class="row g-4 item-grid"><c:forEach items="${page.items}" var="it"><div class="col-md-6 col-xl-4"><ui:item-card item="${it}"/></div></c:forEach></div></c:otherwise>
  </c:choose>
  <%@ include file="/WEB-INF/jsp/common/pagination.jspf" %>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
