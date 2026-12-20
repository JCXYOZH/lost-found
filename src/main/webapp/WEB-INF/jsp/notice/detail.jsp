<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="${notice.title}"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main class="container py-4 py-lg-5">
<nav aria-label="breadcrumb"><ol class="breadcrumb"><li class="breadcrumb-item"><a href="${ctx}/home">首页</a></li><li class="breadcrumb-item"><a href="${ctx}/notice/list">公告</a></li><li class="breadcrumb-item active">详情</li></ol></nav>
<article class="panel-card mx-auto" style="max-width: 900px;"><h1 class="h2 fw-bold"><c:out value="${notice.title}"/></h1><p class="text-secondary small border-bottom pb-3">发布时间：${fn:replace(notice.publishedAt, 'T', ' ')}</p><div class="lh-lg" style="white-space:pre-wrap"><c:out value="${notice.content}"/></div><div class="mt-4"><a class="btn btn-outline-primary" href="${ctx}/notice/list">返回公告列表</a></div></article>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
