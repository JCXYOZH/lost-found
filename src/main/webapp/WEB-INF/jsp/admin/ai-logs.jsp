<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="AI 调用日志"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="admin-work-main">
  <div class="page-heading"><div><span class="eyebrow-label"><ui:icon name="bot"/>模型审计</span><h1>AI 调用日志</h1><p class="text-secondary mb-0">共 ${page.total} 条 · 记录模型调用、耗时与规则降级情况</p></div><a class="btn btn-outline-primary" href="${ctx}/admin/ai-suggestions">返回建议</a></div>
  <div class="panel-card admin-table-panel">
    <div class="table-responsive"><table class="table table-hover mb-0 log-table">
      <thead><tr><th>时间</th><th>场景</th><th>模型</th><th>耗时</th><th>状态</th><th>降级</th><th>错误摘要</th></tr></thead>
      <tbody>
        <c:forEach items="${page.items}" var="l">
          <tr><td class="small text-nowrap">${fn:replace(l.createdAt, 'T', ' ')}</td><td><code><c:out value="${l.scenario}"/></code></td><td class="small log-model"><c:out value="${l.modelName}"/></td><td class="small text-nowrap">${l.durationMs} ms</td><td><ui:status kind="common" value="${l.status}"/></td><td>${l.degraded ? '是' : '否'}</td><td class="small log-error-text"><c:out value="${l.errorMessage}"/></td></tr>
        </c:forEach>
      </tbody>
    </table></div>
    <c:if test="${empty page.items}"><div class="empty-state">暂无调用日志</div></c:if>
    <%@ include file="/WEB-INF/jsp/common/pagination.jspf" %>
  </div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
