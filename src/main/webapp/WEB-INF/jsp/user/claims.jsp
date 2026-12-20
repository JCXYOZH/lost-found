<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="我的认领"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main class="container py-4 py-lg-5">
<div class="page-heading"><div><h1>我的认领</h1><p class="text-secondary mb-0">共 ${page.total} 条申请</p></div></div>
<div class="panel-card"><c:choose><c:when test="${empty page.items}"><div class="empty-state"><span class="emoji">🧾</span><p>还没有提交认领申请</p></div></c:when><c:otherwise>
<div class="table-responsive"><table class="table table-hover mb-0"><thead><tr><th>物品</th><th>认领说明</th><th>风险提示</th><th>状态</th><th>提交时间</th><th class="text-end">操作</th></tr></thead><tbody>
<c:forEach items="${page.items}" var="cl"><tr><td><a href="${ctx}/item/detail?id=${cl.itemId}">物品 #${cl.itemId}</a></td><td><div class="text-clamp-2"><c:out value="${cl.claimReason}"/></div></td><td><c:choose><c:when test="${cl.riskLevel eq 'low'}"><span class="badge text-bg-success">低风险</span></c:when><c:when test="${cl.riskLevel eq 'medium'}"><span class="badge text-bg-warning">中风险</span></c:when><c:when test="${cl.riskLevel eq 'high'}"><span class="badge text-bg-danger">高风险</span></c:when><c:otherwise><span class="badge text-bg-light border">待评估</span></c:otherwise></c:choose></td><td><c:choose><c:when test="${cl.status eq 'pending'}"><span class="badge text-bg-warning">待处理</span></c:when><c:when test="${cl.status eq 'approved'}"><span class="badge text-bg-success">已通过</span></c:when><c:when test="${cl.status eq 'rejected'}"><span class="badge text-bg-danger">已拒绝</span></c:when><c:otherwise><span class="badge text-bg-secondary">已取消</span></c:otherwise></c:choose><c:if test="${not empty cl.reviewReason}"><div class="small text-secondary mt-1"><c:out value="${cl.reviewReason}"/></div></c:if></td><td class="small">${fn:replace(cl.createdAt, 'T', ' ')}</td><td class="text-end"><c:if test="${cl.status eq 'pending'}"><form action="${ctx}/claim/cancel" method="post" data-ajax="true" data-confirm="确定取消这条认领申请吗？" data-reload="true"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="id" value="${cl.id}"><button class="btn btn-sm btn-outline-danger" type="submit">取消</button></form></c:if></td></tr></c:forEach>
</tbody></table></div></c:otherwise></c:choose>
<%@ include file="/WEB-INF/jsp/common/pagination.jspf" %></div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
