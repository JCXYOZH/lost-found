<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="认领处理"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="admin-work-main">
  <div class="page-heading"><div><span class="eyebrow-label"><ui:icon name="file-text"/>认领核验</span><h1>认领处理</h1><p class="text-secondary mb-0">共 ${page.total} 条申请 · AI 风险评估仅作辅助</p></div></div>
  <section class="panel-card filter-panel mb-3" aria-label="认领状态筛选">
    <form class="row g-2 align-items-end" action="${ctx}/admin/claims" method="get">
      <div class="col-sm-5 col-md-3"><label class="form-label small" for="adminClaimStatus">申请状态</label><select class="form-select" id="adminClaimStatus" name="status"><option value="">全部状态</option><option value="pending" ${param.status eq 'pending' ? 'selected' : ''}>待处理</option><option value="approved" ${param.status eq 'approved' ? 'selected' : ''}>已通过</option><option value="rejected" ${param.status eq 'rejected' ? 'selected' : ''}>已拒绝</option><option value="canceled" ${param.status eq 'canceled' ? 'selected' : ''}>已取消</option></select></div>
      <div class="col-sm-3 col-md-2 d-grid"><button class="btn btn-primary" type="submit">筛选</button></div>
      <div class="col-sm-4 col-md-7 text-sm-end small text-secondary pb-2">按处理状态快速筛选待办申请</div>
    </form>
  </section>
  <c:forEach items="${page.items}" var="cl">
    <article class="panel-card claim-work-card mb-3">
      <div class="row g-4 align-items-start">
        <div class="col-lg-7">
          <div class="d-flex flex-wrap gap-2 align-items-center mb-3">
            <a class="fw-semibold text-decoration-none" href="${ctx}/item/detail?id=${cl.itemId}" target="_blank" rel="noopener">物品 #${cl.itemId}<ui:icon name="external"/></a>
            <span class="badge text-bg-light border">申请人 #${cl.claimantId}</span>
            <ui:status kind="claim" value="${cl.status}"/>
            <span id="riskOutput${cl.id}" class="badge ${cl.riskLevel eq 'high' ? 'text-bg-danger' : (cl.riskLevel eq 'medium' ? 'text-bg-warning' : 'text-bg-success')}">风险：<c:choose><c:when test="${cl.riskLevel eq 'high'}">高</c:when><c:when test="${cl.riskLevel eq 'medium'}">中</c:when><c:when test="${cl.riskLevel eq 'low'}">低</c:when><c:otherwise>待评估</c:otherwise></c:choose></span>
          </div>
          <div class="claim-text-grid">
            <div class="claim-text-box"><div class="field-caption">认领说明</div><div class="claim-text"><c:out value="${cl.claimReason}"/></div></div>
            <div class="claim-text-box"><div class="field-caption">证明描述</div><div class="claim-text"><c:out value="${cl.proofText}"/></div></div>
          </div>
          <div class="risk-reason-row"><ui:icon name="shield"/><span>风险理由：<c:out value="${empty cl.riskReason ? '尚未生成' : cl.riskReason}"/></span></div>
          <div class="small text-secondary mt-2">提交于 ${fn:replace(cl.createdAt, 'T', ' ')}</div>
        </div>
        <div class="col-lg-5">
          <c:if test="${cl.status eq 'pending'}">
            <div class="claim-action-panel">
              <form id="riskForm${cl.id}" action="${ctx}/ai/claim-risk" method="post"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="claimId" value="${cl.id}"></form>
              <button class="btn btn-sm btn-outline-primary w-100 mb-3" type="button" data-ajax-action="${ctx}/ai/claim-risk" data-form="riskForm${cl.id}" data-output="riskOutput${cl.id}" data-reload-after="true"><ui:icon name="sparkles"/> AI 辅助评估风险</button>
              <form action="${ctx}/admin/claim/review" method="post" data-ajax="true" data-confirm="确定提交认领处理决定吗？" data-reload="true">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="claimId" value="${cl.id}">
                <label class="form-label small" for="claimDecision${cl.id}">处理决定</label>
                <select class="form-select form-select-sm mb-2" id="claimDecision${cl.id}" name="decision"><option value="approve">通过认领</option><option value="reject">拒绝申请</option></select>
                <label class="form-label small" for="claimDecisionReason${cl.id}">处理理由（拒绝时必填）</label>
                <textarea class="form-control form-control-sm mb-2" id="claimDecisionReason${cl.id}" name="reason" rows="2" maxlength="500" placeholder="拒绝时必填"></textarea>
                <button class="btn btn-primary btn-sm w-100" type="submit">提交处理</button>
              </form>
            </div>
          </c:if>
          <c:if test="${cl.status ne 'pending'}"><div class="processed-note"><ui:icon name="check-circle"/>该申请已完成处理，结果已记录在操作日志中。</div></c:if>
        </div>
      </div>
    </article>
  </c:forEach>
  <c:if test="${empty page.items}"><div class="panel-card empty-state">暂无认领申请</div></c:if>
  <%@ include file="/WEB-INF/jsp/common/pagination.jspf" %>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
