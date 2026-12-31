<%@ tag pageEncoding="UTF-8" %>
<%@ attribute name="item" required="true" type="com.lzh.vo.ItemListVO" %>
<%@ attribute name="cancelFavorite" required="false" type="java.lang.Boolean" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="cardCtx" value="${pageContext.request.contextPath}"/>
<article class="card item-card">
  <div class="item-card-media">
    <c:choose>
      <c:when test="${not empty item.coverImage}">
        <img class="item-cover" src="${cardCtx}/media/${item.coverImage}" alt="<c:out value='${item.title}'/>" loading="lazy" decoding="async">
      </c:when>
      <c:otherwise>
        <div class="item-cover item-cover-art ${item.itemType eq 'LOST' ? 'lost-art' : 'found-art'}">
          <span class="cover-art-emblem"><ui:icon name="${item.itemType eq 'LOST' ? 'search' : 'backpack'}"/></span>
          <span class="cover-art-caption">${item.itemType eq 'LOST' ? '寻找遗失线索' : '等待认领归还'}</span>
        </div>
      </c:otherwise>
    </c:choose>
    <span class="card-type-badge ${item.itemType eq 'LOST' ? 'type-lost' : 'type-found'}">${item.itemType eq 'LOST' ? '失物' : '拾物'}</span>
  </div>
  <div class="card-body d-flex flex-column">
    <div class="item-card-tags d-flex flex-wrap align-items-center justify-content-between gap-2 mb-2">
      <span class="category-pill"><ui:icon name="tag"/><c:out value="${item.categoryName}"/></span>
      <ui:status kind="item" value="${item.status}"/>
    </div>
    <h2 class="h5 item-card-title"><a href="${cardCtx}/item/detail?id=${item.id}"><c:out value="${item.title}"/></a></h2>
    <p class="item-card-summary text-clamp-2"><c:out value="${item.summary}"/></p>
    <div class="item-meta-list">
      <div class="item-meta-row"><ui:icon name="map-pin"/><span><c:out value="${item.locationName}"/><c:if test="${not empty item.locationDetail}"> · <c:out value="${item.locationDetail}"/></c:if></span></div>
      <div class="item-meta-row"><ui:icon name="clock"/><span>${fn:replace(item.eventTime, 'T', ' ')}</span></div>
    </div>
    <div class="item-card-footer mt-auto pt-3">
      <c:choose>
        <c:when test="${cancelFavorite}">
          <form action="${cardCtx}/item/favorite" method="post" data-ajax="true" data-confirm="确定取消收藏吗？" data-success-redirect="${cardCtx}/personal/favorites">
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <input type="hidden" name="id" value="${item.id}">
            <button class="btn btn-outline-danger btn-sm w-100" type="submit">取消收藏</button>
          </form>
        </c:when>
        <c:otherwise>
          <a class="btn btn-outline-primary item-detail-btn w-100" href="${cardCtx}/item/detail?id=${item.id}">查看详情<ui:icon name="arrow-right"/></a>
        </c:otherwise>
      </c:choose>
    </div>
  </div>
</article>
