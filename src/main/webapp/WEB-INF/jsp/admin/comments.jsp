<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="留言管理"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main class="container py-4 py-lg-5">
<div class="page-heading"><div><h1>留言管理</h1><p class="text-secondary mb-0">共 ${page.total} 条留言</p></div></div>
<div class="panel-card"><div class="table-responsive"><table class="table table-hover mb-0"><thead><tr><th>留言</th><th>用户/物品</th><th>敏感词提示</th><th>状态</th><th class="text-end">操作</th></tr></thead><tbody><c:forEach items="${page.items}" var="cm"><tr><td><div><c:out value="${cm.content}"/></div><div class="small text-secondary">${fn:replace(cm.createdAt, 'T', ' ')}</div></td><td class="small">用户 #${cm.userId}<br><a href="${ctx}/item/detail?id=${cm.itemId}" target="_blank">物品 #${cm.itemId}</a></td><td class="small"><c:out value="${empty cm.sensitiveWords ? '—' : cm.sensitiveWords}"/></td><td><span class="badge ${cm.status eq 'visible' ? 'text-bg-success' : 'text-bg-secondary'}">${cm.status eq 'visible' ? '正常' : '已删除'}</span></td><td class="text-end"><c:if test="${cm.status eq 'visible'}"><form action="${ctx}/admin/comment/delete" method="post" data-ajax="true" data-confirm="确定删除这条留言吗？" data-reload="true"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="id" value="${cm.id}"><button class="btn btn-sm btn-outline-danger" type="submit">删除</button></form></c:if></td></tr></c:forEach></tbody></table></div><c:if test="${empty page.items}"><div class="empty-state">暂无留言</div></c:if><%@ include file="/WEB-INF/jsp/common/pagination.jspf" %></div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
