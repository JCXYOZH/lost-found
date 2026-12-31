<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="AI 建议"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="admin-work-main">
  <div class="page-heading">
    <div><span class="eyebrow-label"><ui:icon name="sparkles"/>智能辅助审阅</span><h1>AI 建议管理</h1><p class="text-secondary mb-0">正式建议需采纳后生效；辅助信息仅供审核参考。</p></div>
    <a class="btn btn-outline-primary" href="${ctx}/admin/ai-logs">调用日志</a>
  </div>
  <section class="panel-card filter-panel mb-3" aria-label="AI 建议筛选">
    <form class="row g-2 align-items-end" action="${ctx}/admin/ai-suggestions" method="get">
      <div class="col-sm-5 col-md-3"><label class="form-label small" for="aiSuggestionStatus">建议状态</label><select class="form-select" id="aiSuggestionStatus" name="status"><option value="">全部状态</option><option value="pending" ${param.status eq 'pending' ? 'selected' : ''}>待确认</option><option value="adopted" ${param.status eq 'adopted' ? 'selected' : ''}>已采纳</option><option value="rejected" ${param.status eq 'rejected' ? 'selected' : ''}>已驳回</option><option value="informational" ${param.status eq 'informational' ? 'selected' : ''}>辅助信息</option></select></div>
      <div class="col-sm-3 col-md-2 d-grid"><button class="btn btn-primary" type="submit">筛选</button></div>
    </form>
  </section>
  <c:forEach items="${page.items}" var="s">
    <article class="panel-card ai-suggestion-card mb-3">
      <div class="ai-suggestion-top">
        <div class="d-flex flex-wrap gap-2 align-items-center"><code class="scenario-code"><c:out value="${s.scenario}"/></code><ui:status kind="ai" value="${s.status}"/><c:if test="${s.degraded}"><span class="badge text-bg-secondary">规则降级</span></c:if></div>
        <div class="ai-suggestion-meta">目标：${s.targetType} #${s.targetId} · 模型：<c:out value="${s.modelName}"/> · ${fn:replace(s.createdAt, 'T', ' ')}</div>
      </div>
      <div class="row g-2 small ai-field-grid">
        <c:if test="${not empty s.categorySuggestions}"><div class="col-md-6"><div class="ai-field-box"><div class="ai-field-label">分类建议</div><code class="ai-json"><c:out value="${s.categorySuggestions}"/></code></div></div></c:if>
        <c:if test="${not empty s.keywords}"><div class="col-md-6"><div class="ai-field-box"><div class="ai-field-label">关键词</div><code class="ai-json"><c:out value="${s.keywords}"/></code></div></div></c:if>
        <c:if test="${not empty s.matchReason}"><div class="col-12"><div class="ai-field-box"><div class="ai-field-label">匹配分数 ${s.matchScore} · 理由</div><div class="ai-field-text"><c:out value="${s.matchReason}"/></div></div></div></c:if>
        <c:if test="${not empty s.riskReason}"><div class="col-md-6"><div class="ai-field-box"><div class="ai-field-label">风险等级：<c:out value="${s.riskLevel}"/></div><div class="ai-field-text"><c:out value="${s.riskReason}"/></div></div></div></c:if>
        <c:if test="${not empty s.missingFields}"><div class="col-md-6"><div class="ai-field-box"><div class="ai-field-label">缺失字段</div><code class="ai-json"><c:out value="${s.missingFields}"/></code></div></div></c:if>
        <c:if test="${not empty s.sensitiveWords}"><div class="col-md-6"><div class="ai-field-box"><div class="ai-field-label">敏感词</div><code class="ai-json"><c:out value="${s.sensitiveWords}"/></code></div></div></c:if>
        <c:if test="${not empty s.recommendations}"><div class="col-md-6"><div class="ai-field-box"><div class="ai-field-label">推荐/候选</div><code class="ai-json"><c:out value="${s.recommendations}"/></code></div></div></c:if>
      </div>
      <c:if test="${s.status eq 'pending'}">
        <form class="row g-2 align-items-center ai-review-bar" action="${ctx}/admin/ai/suggestion/review" method="post" data-ajax="true" data-confirm="确定提交对 AI 建议的处理吗？" data-reload="true">
          <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="suggestionId" value="${s.id}">
          <div class="col-md-3"><label class="visually-hidden" for="suggestionAdopt${s.id}">处理决定</label><select class="form-select form-select-sm" id="suggestionAdopt${s.id}" name="adopt"><option value="true">采纳并生效</option><option value="false">驳回建议</option></select></div>
          <div class="col-md-7"><label class="visually-hidden" for="suggestionReason${s.id}">处理理由</label><input class="form-control form-control-sm" id="suggestionReason${s.id}" name="reason" placeholder="驳回时必填理由"></div>
          <div class="col-md-2 d-grid"><button class="btn btn-sm btn-primary" type="submit">提交</button></div>
        </form>
      </c:if>
      <c:if test="${not empty s.reviewReason}"><div class="review-reason-foot">审核说明：<c:out value="${s.reviewReason}"/></div></c:if>
    </article>
  </c:forEach>
  <c:if test="${empty page.items}"><div class="panel-card empty-state">暂无 AI 建议</div></c:if>
  <%@ include file="/WEB-INF/jsp/common/pagination.jspf" %>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
