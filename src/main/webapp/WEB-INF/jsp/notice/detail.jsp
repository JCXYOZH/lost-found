<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="${notice.title}"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="content-container">
  <div class="notice-wrap">
    <nav aria-label="breadcrumb"><ol class="breadcrumb"><li class="breadcrumb-item"><a href="${ctx}/home">首页</a></li><li class="breadcrumb-item"><a href="${ctx}/notice/list">公告</a></li><li class="breadcrumb-item active" aria-current="page">详情</li></ol></nav>
    <article class="notice-article">
      <span class="eyebrow-label"><ui:icon name="notice"/>平台公告</span>
      <h1 class="notice-article-title"><c:out value="${notice.title}"/></h1>
      <div class="notice-article-meta"><ui:icon name="clock"/><span>发布时间：${fn:replace(notice.publishedAt, 'T', ' ')}</span></div>
      <div class="notice-body"><c:out value="${notice.content}"/></div>
      <div class="mt-5 pt-4 border-top"><a class="btn btn-outline-primary" href="${ctx}/notice/list"><ui:icon name="arrow-left"/> 返回公告列表</a></div>
    </article>
  </div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>

