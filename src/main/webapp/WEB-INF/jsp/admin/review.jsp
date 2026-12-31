<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="物品审核"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="admin-work-main">
  <div class="page-heading">
    <div><span class="eyebrow-label"><ui:icon name="clipboard-check"/>发布准入</span><h1>物品审核</h1><p class="text-secondary mb-0">待审核 ${page.total} 条 · 通过后公开，驳回时需说明原因</p></div>
    <a class="btn btn-outline-primary" href="${ctx}/admin/items">全部物品</a>
  </div>
  <c:choose>
    <c:when test="${empty page.items}">
      <div class="panel-card empty-state"><div class="empty-icon"><ui:icon name="check-circle"/></div><p>当前没有待审核信息</p><a class="btn btn-outline-primary btn-sm" href="${ctx}/admin/items">查看物品管理</a></div>
    </c:when>
    <c:otherwise>
      <div class="review-list">
        <c:forEach items="${page.items}" var="it">
          <article class="panel-card review-card">
            <div class="row g-4 align-items-start">
              <div class="col-lg-8">
                <div class="review-head">
                  <c:choose><c:when test="${not empty it.coverImage}"><img class="review-thumb" src="${ctx}/media/${it.coverImage}" alt="待审核物品缩略图" loading="lazy" decoding="async"></c:when><c:otherwise><div class="review-thumb review-noimg"><ui:icon name="${it.itemType eq 'LOST' ? 'search' : 'backpack'}"/></div></c:otherwise></c:choose>
                  <div class="flex-grow-1">
                    <div class="d-flex flex-wrap gap-2 align-items-center mb-2"><span class="badge ${it.itemType eq 'LOST' ? 'text-bg-danger' : 'text-bg-success'}">${it.itemType eq 'LOST' ? '失物' : '拾物'}</span><ui:status kind="item" value="${it.status}"/><span class="badge text-bg-light border"><c:out value="${it.categoryName}"/></span></div>
                    <h2 class="h5 mb-2"><a class="text-decoration-none" href="${ctx}/item/detail?id=${it.id}" target="_blank" rel="noopener"><c:out value="${it.title}"/></a></h2>
                    <p class="small text-secondary mb-2 review-summary"><c:out value="${it.summary}"/></p>
                    <div class="review-meta"><span><ui:icon name="map-pin"/> <c:out value="${it.locationName}"/><c:if test="${not empty it.locationDetail}"> · <c:out value="${it.locationDetail}"/></c:if></span><span><ui:icon name="clock"/> ${fn:replace(it.eventTime, 'T', ' ')}</span><a href="${ctx}/item/detail?id=${it.id}" target="_blank" rel="noopener" class="ms-auto">打开完整详情<ui:icon name="external"/></a></div>
                  </div>
                </div>
              </div>
              <div class="col-lg-4">
                <div class="review-form-panel">
                  <form action="${ctx}/admin/review/item" method="post" data-ajax="true" data-confirm="确定提交审核决定吗？" data-reload="true">
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="itemId" value="${it.id}">
                    <div class="mb-2"><label class="form-label small" for="reviewDecision${it.id}">审核决定<span class="req" aria-hidden="true">*</span></label><select class="form-select form-select-sm" id="reviewDecision${it.id}" name="decision" required><option value="approve">通过并发布</option><option value="reject">驳回</option></select></div>
                    <div class="mb-3"><label class="form-label small" for="reviewReason${it.id}">原因（驳回必填）</label><textarea class="form-control form-control-sm" id="reviewReason${it.id}" name="reason" rows="2" maxlength="500" placeholder="驳回时请说明需要补充或修改的内容"></textarea><div class="form-text">最长 500 字；选择通过时无需填写。</div></div>
                    <button class="btn btn-primary btn-sm w-100" type="submit">提交审核</button>
                  </form>
                </div>
              </div>
            </div>
          </article>
        </c:forEach>
      </div>
    </c:otherwise>
  </c:choose>
  <%@ include file="/WEB-INF/jsp/common/pagination.jspf" %>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
