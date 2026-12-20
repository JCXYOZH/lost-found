<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="我的发布"/>
<%-- c:url 自动补上下文路径；改用变量避免 IDEA 将字面路径当文件解析 --%>
<c:set var="publishPath" value="/item/publish"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main class="container py-4 py-lg-5">
<div class="page-heading"><div><h1>我的发布</h1><p class="text-secondary mb-0">共 ${page.total} 条信息</p></div><a class="btn btn-primary" href="${ctx}/item/publish">发布新信息</a></div>
<div class="panel-card">
<c:choose><c:when test="${empty page.items}"><div class="empty-state"><span class="emoji">📭</span><p>还没有发布记录</p><a class="btn btn-primary btn-sm" href="${ctx}/item/publish">发布第一条</a></div></c:when><c:otherwise>
<div class="table-responsive"><table class="table table-hover align-middle mb-0"><thead><tr><th>物品</th><th>类型</th><th>时间地点</th><th>状态</th><th class="text-end">操作</th></tr></thead><tbody>
<c:forEach items="${page.items}" var="it"><c:url var="editUrl" value="${publishPath}"><c:param name="itemId" value="${it.id}"/><c:param name="itemType" value="${it.itemType}"/><c:param name="categoryName" value="${it.categoryName}"/><c:param name="locationName" value="${it.locationName}"/><c:param name="locationDetail" value="${it.locationDetail}"/><c:param name="eventTime" value="${fn:substring(it.eventTime, 0, 16)}"/><c:param name="title" value="${it.title}"/></c:url><tr>
<td><a class="fw-semibold text-decoration-none" href="${ctx}/item/detail?id=${it.id}"><c:out value="${it.title}"/></a><div class="small text-secondary text-clamp-2"><c:out value="${it.summary}"/></div></td>
<td><span class="badge ${it.itemType eq 'LOST' ? 'text-bg-danger' : 'text-bg-success'}">${it.itemType eq 'LOST' ? '失物' : '拾物'}</span></td>
<td class="small"><div><c:out value="${it.locationName}"/></div><div class="text-secondary">${fn:replace(it.eventTime, 'T', ' ')}</div></td>
<td><c:choose><c:when test="${it.status eq 'pending'}"><span class="badge text-bg-warning">待审核</span></c:when><c:when test="${it.status eq 'published'}"><span class="badge text-bg-primary">已发布</span></c:when><c:when test="${it.status eq 'matched'}"><span class="badge text-bg-info">已匹配</span></c:when><c:when test="${it.status eq 'claimed'}"><span class="badge text-bg-secondary">认领中</span></c:when><c:when test="${it.status eq 'completed'}"><span class="badge text-bg-success">已完成</span></c:when><c:when test="${it.status eq 'rejected'}"><span class="badge text-bg-danger">已驳回</span><div class="small text-danger mt-1"><c:out value="${it.status}"/></div></c:when><c:otherwise><span class="badge text-bg-dark">已关闭</span></c:otherwise></c:choose></td>
<td class="text-end text-nowrap"><a class="btn btn-sm btn-outline-primary" href="${ctx}/item/detail?id=${it.id}">查看</a><c:if test="${it.status eq 'pending' || it.status eq 'rejected'}"><a class="btn btn-sm btn-outline-warning" href="${editUrl}">编辑</a></c:if>
<c:if test="${it.status ne 'completed' && it.status ne 'claimed' && it.status ne 'closed'}"><form class="d-inline" action="${ctx}/item/close" method="post" data-ajax="true" data-confirm="确定关闭这条信息吗？" data-reload="true"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="id" value="${it.id}"><button class="btn btn-sm btn-outline-secondary" type="submit">关闭</button></form></c:if>
<c:if test="${it.status ne 'completed' && it.status ne 'claimed'}"><form class="d-inline" action="${ctx}/item/delete" method="post" data-ajax="true" data-confirm="删除后不会公开展示，确定继续吗？" data-reload="true"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="id" value="${it.id}"><button class="btn btn-sm btn-outline-danger" type="submit">删除</button></form></c:if>
</td></tr></c:forEach>
</tbody></table></div></c:otherwise></c:choose>
<%@ include file="/WEB-INF/jsp/common/pagination.jspf" %>
</div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
