<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="失物招领"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main class="container py-4 py-lg-5">
<div class="page-heading"><div><h1>失物招领</h1><p class="text-secondary mb-0">共找到 ${page.total} 条公开信息</p></div><a class="btn btn-primary" href="${ctx}/item/publish">发布信息</a></div>
<div class="panel-card mb-4"><form action="${ctx}/item/list" method="get" class="row g-3 align-items-end">
  <div class="col-lg-5"><label class="form-label" for="keyword">关键词</label><input class="form-control" id="keyword" name="keyword" value="<c:out value='${search.keyword}'/>" placeholder="标题、描述、颜色、品牌"></div>
  <div class="col-6 col-lg-2"><label class="form-label" for="itemType">类型</label><select class="form-select" id="itemType" name="itemType"><option value="">全部</option><option value="LOST" ${search.itemType eq 'LOST' ? 'selected' : ''}>失物</option><option value="FOUND" ${search.itemType eq 'FOUND' ? 'selected' : ''}>拾物</option></select></div>
  <div class="col-6 col-lg-2"><label class="form-label" for="categoryId">分类</label><select class="form-select" id="categoryId" name="categoryId"><option value="">全部分类</option><c:forEach items="${categories}" var="cat"><option value="${cat.id}" ${search.categoryId == cat.id ? 'selected' : ''}><c:out value="${cat.name}"/></option></c:forEach></select></div>
  <div class="col-6 col-lg-2"><label class="form-label" for="locationId">地点</label><select class="form-select" id="locationId" name="locationId"><option value="">全部地点</option><c:forEach items="${locations}" var="loc"><option value="${loc.id}" ${search.locationId == loc.id ? 'selected' : ''}><c:out value="${loc.name}"/></option></c:forEach></select></div>
  <div class="col-6 col-lg-1 d-grid"><button class="btn btn-primary" type="submit">筛选</button></div>
</form></div>
<c:choose><c:when test="${empty page.items}"><div class="panel-card empty-state"><span class="emoji">🔎</span><p>没有找到符合条件的公开信息</p><a class="btn btn-outline-primary btn-sm" href="${ctx}/item/list">清除筛选</a></div></c:when><c:otherwise><div class="row g-4"><c:forEach items="${page.items}" var="it"><div class="col-md-6 col-xl-4"><article class="card item-card h-100"><div class="cover-placeholder">${it.itemType eq 'LOST' ? '🔎' : '🎒'}</div><div class="card-body d-flex flex-column"><div class="d-flex justify-content-between gap-2 mb-2"><span class="badge ${it.itemType eq 'LOST' ? 'text-bg-danger' : 'text-bg-success'}">${it.itemType eq 'LOST' ? '失物' : '拾物'}</span><span class="badge text-bg-light border"><c:out value="${it.categoryName}"/></span></div><h2 class="h5"><a class="text-decoration-none" href="${ctx}/item/detail?id=${it.id}"><c:out value="${it.title}"/></a></h2><p class="small text-secondary text-clamp-2"><c:out value="${it.summary}"/></p><div class="small text-secondary mt-auto"><div>📍 <c:out value="${it.locationName}"/><c:if test="${not empty it.locationDetail}"> · <c:out value="${it.locationDetail}"/></c:if></div><div>🕒 ${fn:replace(it.eventTime, 'T', ' ')}</div></div><a class="btn btn-outline-primary w-100 mt-3" href="${ctx}/item/detail?id=${it.id}">查看详情</a></div></article></div></c:forEach></div></c:otherwise></c:choose>
<%@ include file="/WEB-INF/jsp/common/pagination.jspf" %>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
