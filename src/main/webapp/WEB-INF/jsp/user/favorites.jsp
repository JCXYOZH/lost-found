<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="我的收藏"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="catalog-main">
  <div class="page-heading">
    <div><span class="eyebrow-label"><ui:icon name="star"/>我的关注</span><h1>我的收藏</h1><p class="text-secondary mb-0">共 ${page.total} 条收藏</p></div>
    <a class="btn btn-outline-primary" href="${ctx}/item/list">继续浏览</a>
  </div>
  <c:choose>
    <c:when test="${empty page.items}">
      <div class="panel-card empty-state"><div class="empty-icon"><ui:icon name="star"/></div><p>还没有收藏任何信息</p><a class="btn btn-primary btn-sm" href="${ctx}/item/list">去失物招领看看</a></div>
    </c:when>
    <c:otherwise>
      <div class="row g-4 item-grid"><c:forEach items="${page.items}" var="it"><div class="col-md-6 col-xl-4"><ui:item-card item="${it}" cancelFavorite="${true}"/></div></c:forEach></div>
    </c:otherwise>
  </c:choose>
  <%@ include file="/WEB-INF/jsp/common/pagination.jspf" %>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
