<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="我的收藏"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main class="container py-4 py-lg-5">
<div class="page-heading"><div><h1>我的收藏</h1><p class="text-secondary mb-0">共 ${page.total} 条收藏</p></div><a class="btn btn-outline-primary" href="${ctx}/item/list">继续浏览</a></div>
<c:choose><c:when test="${empty page.items}"><div class="panel-card empty-state"><span class="emoji">⭐</span><p>还没有收藏任何信息</p></div></c:when><c:otherwise><div class="row g-4"><c:forEach items="${page.items}" var="it"><div class="col-md-6 col-xl-4"><article class="card item-card h-100"><div class="cover-placeholder">${it.itemType eq 'LOST' ? '🔎' : '🎒'}</div><div class="card-body d-flex flex-column"><div class="d-flex justify-content-between gap-2 mb-2"><span class="badge ${it.itemType eq 'LOST' ? 'text-bg-danger' : 'text-bg-success'}">${it.itemType eq 'LOST' ? '失物' : '拾物'}</span><span class="badge text-bg-light border"><c:out value="${it.categoryName}"/></span></div><h2 class="h5"><a class="text-decoration-none" href="${ctx}/item/detail?id=${it.id}"><c:out value="${it.title}"/></a></h2><p class="small text-secondary text-clamp-2"><c:out value="${it.summary}"/></p><div class="small text-secondary mb-3"><div>📍 <c:out value="${it.locationName}"/></div></div><form class="mt-auto" action="${ctx}/item/favorite" method="post" data-ajax="true" data-confirm="确定取消收藏吗？" data-success-redirect="${ctx}/personal/favorites"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="id" value="${it.id}"><button class="btn btn-sm btn-outline-danger w-100" type="submit">取消收藏</button></form></div></article></div></c:forEach></div></c:otherwise></c:choose>
<%@ include file="/WEB-INF/jsp/common/pagination.jspf" %>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
