<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="操作日志"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main class="container py-4 py-lg-5">
<div class="page-heading"><div><h1>操作日志</h1><p class="text-secondary mb-0">共 ${page.total} 条</p></div></div>
<div class="panel-card"><div class="table-responsive"><table class="table table-hover mb-0"><thead><tr><th>时间</th><th>用户</th><th>操作</th><th>目标</th><th>结果</th><th>URI / IP</th><th>详情</th></tr></thead><tbody><c:forEach items="${page.items}" var="l"><tr><td class="small">${fn:replace(l.createdAt, 'T', ' ')}</td><td><c:choose><c:when test="${empty l.userId}">系统/匿名</c:when><c:otherwise>用户 #${l.userId}</c:otherwise></c:choose></td><td><code><c:out value="${l.operationType}"/></code></td><td class="small"><c:out value="${l.targetType}"/> ${empty l.targetId ? '' : '#'}${l.targetId}</td><td><span class="badge ${l.result eq 'success' ? 'text-bg-success' : 'text-bg-danger'}"><c:out value="${l.result}"/></span></td><td class="small"><div><c:out value="${l.requestUri}"/></div><div class="text-secondary"><c:out value="${l.ipAddress}"/></div></td><td class="small" style="max-width:360px"><code><c:out value="${l.detail}"/></code></td></tr></c:forEach></tbody></table></div><c:if test="${empty page.items}"><div class="empty-state">暂无操作日志</div></c:if><%@ include file="/WEB-INF/jsp/common/pagination.jspf" %></div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
