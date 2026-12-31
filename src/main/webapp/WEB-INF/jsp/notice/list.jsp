<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="平台公告"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="content-container">
  <nav aria-label="breadcrumb"><ol class="breadcrumb"><li class="breadcrumb-item"><a href="${ctx}/home">首页</a></li><li class="breadcrumb-item active" aria-current="page">平台公告</li></ol></nav>
  <div class="page-heading">
    <div><span class="eyebrow-label"><ui:icon name="notice"/>平台通知</span><h1>平台公告</h1><p class="text-secondary mb-0">了解平台规则、维护通知和重要提醒</p></div>
    <span class="notice-count-chip">共 ${page.total} 条公告</span>
  </div>
  <c:choose>
    <c:when test="${empty page.items}">
      <div class="panel-card empty-state"><div class="empty-icon"><ui:icon name="notice"/></div><p>暂时没有已发布公告</p><a class="btn btn-outline-primary btn-sm" href="${ctx}/home">返回首页</a></div>
    </c:when>
    <c:otherwise>
      <div class="notice-list">
        <c:forEach items="${page.items}" var="n">
          <article class="panel-card notice-card">
            <div class="notice-icon"><ui:icon name="notice"/></div>
            <div class="flex-grow-1">
              <h2><a href="${ctx}/notice/detail?id=${n.id}"><c:out value="${n.title}"/></a></h2>
              <p class="notice-excerpt text-clamp-2"><c:out value="${fn:substring(n.content, 0, 140)}"/></p>
              <div class="notice-meta"><ui:icon name="calendar"/><span>发布于 ${fn:replace(n.publishedAt, 'T', ' ')}</span></div>
            </div>
            <div class="notice-card-action"><a class="btn btn-sm btn-outline-primary px-3" href="${ctx}/notice/detail?id=${n.id}">查看全文<ui:icon name="chevron-right"/></a></div>
          </article>
        </c:forEach>
      </div>
    </c:otherwise>
  </c:choose>
  <%@ include file="/WEB-INF/jsp/common/pagination.jspf" %>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
