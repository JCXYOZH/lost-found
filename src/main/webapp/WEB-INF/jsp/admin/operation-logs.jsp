<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="操作日志"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="admin-work-main">
  <div class="page-heading"><div><span class="eyebrow-label"><ui:icon name="file-text"/>操作审计</span><h1>操作日志</h1><p class="text-secondary mb-0">共 ${page.total} 条 · 关键管理与用户操作全程留痕</p></div></div>
  <div class="panel-card admin-table-panel">
    <div class="table-responsive"><table class="table table-hover mb-0 log-table">
      <thead><tr><th>时间</th><th>用户</th><th>操作</th><th>目标</th><th>结果</th><th>URI / IP</th><th>详情</th></tr></thead>
      <tbody>
        <c:forEach items="${page.items}" var="l">
          <tr><td class="small text-nowrap">${fn:replace(l.createdAt, 'T', ' ')}</td><td class="text-nowrap"><c:choose><c:when test="${empty l.userId}">系统/匿名</c:when><c:otherwise>用户 #${l.userId}</c:otherwise></c:choose></td><td><code><c:out value="${l.operationType}"/></code></td><td class="small text-nowrap"><c:out value="${l.targetType}"/> ${empty l.targetId ? '' : '#'}${l.targetId}</td><td><ui:status kind="common" value="${l.result}"/></td><td class="small log-uri-cell"><div><c:out value="${l.requestUri}"/></div><div class="text-secondary"><c:out value="${l.ipAddress}"/></div></td><td class="small log-detail-cell"><code class="log-detail-code"><c:out value="${l.detail}"/></code></td></tr>
        </c:forEach>
      </tbody>
    </table></div>
    <c:if test="${empty page.items}"><div class="empty-state">暂无操作日志</div></c:if>
    <%@ include file="/WEB-INF/jsp/common/pagination.jspf" %>
  </div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
