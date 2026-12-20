<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="我的留言"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main class="container py-4 py-lg-5">
<div class="page-heading"><div><h1>我的留言</h1><p class="text-secondary mb-0">共 ${page.total} 条留言</p></div></div>
<div class="panel-card"><c:choose><c:when test="${empty page.items}"><div class="empty-state"><span class="emoji">💬</span><p>还没有发表留言</p></div></c:when><c:otherwise>
<div class="list-group list-group-flush"><c:forEach items="${page.items}" var="cm"><div class="list-group-item px-0 py-3"><div class="d-flex flex-column flex-md-row justify-content-between gap-2"><div><div class="mb-1"><c:out value="${cm.content}"/></div><div class="small text-secondary">物品 #${cm.itemId} · ${fn:replace(cm.createdAt, 'T', ' ')}</div></div><div class="d-flex align-items-start gap-2"><span class="badge ${cm.status eq 'visible' ? 'text-bg-success' : 'text-bg-secondary'}">${cm.status eq 'visible' ? '正常' : '已删除'}</span><a class="btn btn-sm btn-outline-primary" href="${ctx}/item/detail?id=${cm.itemId}">查看物品</a><c:if test="${cm.status eq 'visible'}"><form action="${ctx}/comment/delete" method="post" data-ajax="true" data-confirm="确定删除这条留言吗？" data-reload="true"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="id" value="${cm.id}"><button class="btn btn-sm btn-outline-danger" type="submit">删除</button></form></c:if></div></div></div></c:forEach></div></c:otherwise></c:choose>
<%@ include file="/WEB-INF/jsp/common/pagination.jspf" %></div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
