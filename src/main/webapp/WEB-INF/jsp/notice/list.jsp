<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="平台公告"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main class="container py-4 py-lg-5">
<div class="page-heading"><div><h1>平台公告</h1><p class="text-secondary mb-0">了解平台规则、维护通知和重要提醒</p></div></div>
<c:choose><c:when test="${empty page.items}"><div class="panel-card empty-state"><span class="emoji">📢</span><p>暂时没有已发布公告</p></div></c:when><c:otherwise><div class="vstack gap-3"><c:forEach items="${page.items}" var="n"><article class="panel-card"><div class="d-flex flex-column flex-md-row justify-content-between gap-2"><div><h2 class="h5"><a class="text-decoration-none" href="${ctx}/notice/detail?id=${n.id}"><c:out value="${n.title}"/></a></h2><p class="text-secondary small mb-1 text-clamp-2"><c:out value="${fn:substring(n.content, 0, 140)}"/></p><span class="small text-secondary">发布于 ${fn:replace(n.publishedAt, 'T', ' ')}</span></div><a class="btn btn-sm btn-outline-primary align-self-start" href="${ctx}/notice/detail?id=${n.id}">查看全文</a></div></article></c:forEach></div></c:otherwise></c:choose>
<%@ include file="/WEB-INF/jsp/common/pagination.jspf" %>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
