<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="匹配记录"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="admin-work-main">
  <div class="page-heading"><div><span class="eyebrow-label"><ui:icon name="link"/>候选配对</span><h1>匹配记录</h1><p class="text-secondary mb-0">共 ${page.total} 条记录 · 确认后关联双方物品状态</p></div></div>
  <section class="panel-card filter-panel mb-3" aria-label="生成匹配候选">
    <div class="filter-panel-head"><span class="filter-panel-title"><ui:icon name="sparkles"/>规则候选生成</span><span class="small text-secondary">输入一件已发布或已匹配物品 ID</span></div>
    <form class="row g-2 align-items-end" action="${ctx}/admin/match/generate" method="post" data-ajax="true" data-reload="true">
      <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
      <div class="col-md-5"><label class="form-label small" for="generateMatchItemId">为已发布物品生成规则候选<span class="req" aria-hidden="true">*</span></label><input class="form-control" id="generateMatchItemId" type="number" min="1" name="itemId" required placeholder="物品 ID"></div>
      <div class="col-md-2 d-grid"><button class="btn btn-primary" type="submit">生成候选</button></div>
    </form>
  </section>
  <div class="panel-card admin-table-panel">
    <div class="table-responsive"><table class="table table-hover mb-0">
      <thead><tr><th>匹配对</th><th>分数/来源</th><th>理由</th><th>状态</th><th class="text-end">操作</th></tr></thead>
      <tbody>
        <c:forEach items="${page.items}" var="m">
          <tr>
            <td><div class="match-pair"><a href="${ctx}/item/detail?id=${m.lostItemId}" target="_blank" rel="noopener">失物 #${m.lostItemId}</a><span class="match-arrow">↔</span><a href="${ctx}/item/detail?id=${m.foundItemId}" target="_blank" rel="noopener">拾物 #${m.foundItemId}</a></div></td>
            <td><span class="fw-bold match-score">${m.matchScore}</span><div><span class="badge text-bg-light border"><c:out value="${m.source}"/></span></div></td>
            <td class="small match-reason-cell"><c:out value="${m.matchReason}"/></td>
            <td><ui:status kind="match" value="${m.status}"/></td>
            <td class="text-end match-action-cell"><div class="match-action-stack">
              <c:if test="${m.status eq 'pending'}">
                <form action="${ctx}/admin/match/confirm" method="post" data-ajax="true" data-confirm="确认匹配后双方将变为已匹配状态，确定继续吗？" data-reload="true"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="matchId" value="${m.id}"><button class="btn btn-sm btn-outline-success w-100" type="submit">确认</button></form>
                <form action="${ctx}/admin/match/reject" method="post" data-ajax="true" data-confirm="确定驳回该候选吗？" data-reload="true"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="matchId" value="${m.id}"><div class="input-group input-group-sm"><input class="form-control" name="reason" required aria-label="驳回原因" placeholder="驳回原因"><button class="btn btn-outline-danger" type="submit">驳回</button></div></form>
              </c:if>
            </div></td>
          </tr>
        </c:forEach>
      </tbody>
    </table></div>
    <c:if test="${empty page.items}"><div class="empty-state">暂无匹配记录</div></c:if>
    <%@ include file="/WEB-INF/jsp/common/pagination.jspf" %>
  </div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
