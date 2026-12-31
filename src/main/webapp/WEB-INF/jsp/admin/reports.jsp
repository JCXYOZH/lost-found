<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="举报处理"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="admin-work-main">
  <div class="page-heading"><div><span class="eyebrow-label"><ui:icon name="flag"/>社区治理</span><h1>举报处理</h1><p class="text-secondary mb-0">共 ${page.total} 条举报 · 处理与下架操作将保留日志</p></div></div>
  <section class="panel-card filter-panel mb-3" aria-label="举报状态筛选">
    <form class="row g-2 align-items-end" action="${ctx}/admin/reports" method="get">
      <div class="col-sm-5 col-md-3"><label class="form-label small" for="reportStatusFilter">处理状态</label><select class="form-select" id="reportStatusFilter" name="status"><option value="">全部状态</option><option value="pending" ${param.status eq 'pending' ? 'selected' : ''}>待处理</option><option value="processed" ${param.status eq 'processed' ? 'selected' : ''}>已处理</option><option value="rejected" ${param.status eq 'rejected' ? 'selected' : ''}>已驳回</option></select></div>
      <div class="col-sm-3 col-md-2 d-grid"><button class="btn btn-primary" type="submit">筛选</button></div>
    </form>
  </section>
  <div class="panel-card admin-table-panel">
    <c:forEach items="${page.items}" var="r">
      <article class="report-card">
        <div class="d-flex flex-column flex-lg-row justify-content-between gap-3">
          <div class="flex-grow-1">
            <div class="d-flex flex-wrap gap-2 align-items-center mb-2"><ui:status kind="report" value="${r.status}"/><c:choose><c:when test="${not empty r.itemId}"><a class="fw-semibold text-decoration-none" href="${ctx}/item/detail?id=${r.itemId}" target="_blank" rel="noopener">物品 #${r.itemId}<ui:icon name="external"/></a></c:when><c:otherwise><span class="fw-semibold">留言 #${r.commentId}</span></c:otherwise></c:choose><span class="badge text-bg-light border">举报 #${r.id}</span></div>
            <h2 class="h6 report-reason">原因：<c:out value="${r.reason}"/></h2>
            <p class="small text-secondary mb-2 report-desc"><c:out value="${r.description}"/></p>
            <div class="small text-secondary">举报人 #${r.reporterId} · ${fn:replace(r.createdAt, 'T', ' ')}</div>
            <c:if test="${not empty r.processResult}"><div class="process-result-note">处理结果：<c:out value="${r.processResult}"/></div></c:if>
          </div>
          <c:if test="${r.status eq 'pending'}">
            <form class="report-action-panel" action="${ctx}/admin/report/process" method="post" data-ajax="true" data-confirm="确定处理这条举报吗？" data-reload="true">
              <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="reportId" value="${r.id}">
              <label class="form-label small" for="reportDecision${r.id}">处理决定</label>
              <select class="form-select form-select-sm mb-2" id="reportDecision${r.id}" name="decision"><option value="process">确认举报并处理</option><option value="reject">驳回举报</option></select>
              <label class="form-label small" for="reportResult${r.id}">处理结果（确认时必填）</label>
              <textarea class="form-control form-control-sm mb-2" id="reportResult${r.id}" name="result" rows="2" maxlength="500" placeholder="处理结果（确认举报时必填）"></textarea>
              <div class="form-check mb-3"><input class="form-check-input" type="checkbox" name="removeTarget" value="true" id="remove${r.id}"><label class="form-check-label small" for="remove${r.id}">同时下架物品或删除留言</label></div>
              <button class="btn btn-sm btn-primary w-100" type="submit">提交处理</button>
            </form>
          </c:if>
        </div>
      </article>
    </c:forEach>
    <c:if test="${empty page.items}"><div class="empty-state">暂无举报</div></c:if>
    <%@ include file="/WEB-INF/jsp/common/pagination.jspf" %>
  </div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
