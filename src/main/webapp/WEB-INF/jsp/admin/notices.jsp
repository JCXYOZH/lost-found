<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="公告管理"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="admin-work-main">
  <div class="page-heading"><div><span class="eyebrow-label"><ui:icon name="notice"/>信息发布</span><h1>公告管理</h1><p class="text-secondary mb-0">共 ${page.total} 条公告 · 草稿与下线公告不公开展示</p></div><a class="btn btn-outline-primary" href="${ctx}/notice/list" target="_blank" rel="noopener">查看公开公告</a></div>
  <section class="panel-card mb-4 notice-create-card">
    <div class="section-title-row"><h2 class="h5">发布新公告</h2><span class="badge text-bg-light border">支持立即发布或保存草稿</span></div>
    <form action="${ctx}/admin/notice/save" method="post" data-ajax="true" data-reload="true">
      <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
      <div class="row g-3">
        <div class="col-md-8"><label class="form-label small" for="newNoticeTitle">公告标题<span class="req" aria-hidden="true">*</span></label><input class="form-control" id="newNoticeTitle" name="title" required maxlength="120" placeholder="公告标题"></div>
        <div class="col-md-4"><label class="form-label small" for="newNoticeStatus">发布方式</label><select class="form-select" id="newNoticeStatus" name="status"><option value="published">立即发布</option><option value="draft">保存草稿</option></select></div>
        <div class="col-12"><label class="form-label small" for="newNoticeContent">公告正文<span class="req" aria-hidden="true">*</span></label><textarea class="form-control" id="newNoticeContent" name="content" rows="4" required placeholder="公告正文"></textarea></div>
        <div class="col-12 d-flex flex-wrap align-items-center gap-3"><button class="btn btn-primary" type="submit">保存公告</button><span class="small text-secondary">带 * 为必填项，标题最长 120 字</span></div>
      </div>
    </form>
  </section>
  <div class="panel-card admin-table-panel notice-manage-panel">
    <c:forEach items="${page.items}" var="n">
      <details class="notice-manage-item">
        <summary class="notice-manage-summary"><span class="fw-semibold"><c:out value="${n.title}"/></span><span class="d-inline-flex flex-wrap align-items-center gap-2"><ui:status kind="notice" value="${n.status}"/><span class="small text-secondary">${fn:replace(n.createdAt, 'T', ' ')}</span></span></summary>
        <form action="${ctx}/admin/notice/save" method="post" class="mt-3" data-ajax="true" data-reload="true">
          <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="id" value="${n.id}">
          <div class="row g-3">
            <div class="col-md-8"><label class="form-label small" for="noticeTitle${n.id}">公告标题<span class="req" aria-hidden="true">*</span></label><input class="form-control" id="noticeTitle${n.id}" name="title" value="<c:out value='${n.title}'/>" required maxlength="120"></div>
            <div class="col-md-4"><label class="form-label small" for="noticeStatus${n.id}">公告状态</label><select class="form-select" id="noticeStatus${n.id}" name="status"><option value="draft" ${n.status eq 'draft' ? 'selected' : ''}>草稿</option><option value="published" ${n.status eq 'published' ? 'selected' : ''}>发布</option><option value="offline" ${n.status eq 'offline' ? 'selected' : ''}>下线</option></select></div>
            <div class="col-12"><label class="form-label small" for="noticeContent${n.id}">公告正文<span class="req" aria-hidden="true">*</span></label><textarea class="form-control" id="noticeContent${n.id}" name="content" rows="5" required><c:out value="${n.content}"/></textarea></div>
            <div class="col-12 d-flex flex-wrap gap-2 align-items-center justify-content-between"><button class="btn btn-primary btn-sm" type="submit">保存修改</button><span class="small text-secondary">公告编号 #${n.id}</span></div>
          </div>
        </form>
        <form action="${ctx}/admin/notice/delete" method="post" class="mt-2" data-ajax="true" data-confirm="确定永久删除这条公告吗？" data-reload="true"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="id" value="${n.id}"><button class="btn btn-sm btn-outline-danger" type="submit">删除公告</button></form>
      </details>
    </c:forEach>
    <c:if test="${empty page.items}"><div class="empty-state">暂无公告</div></c:if>
    <%@ include file="/WEB-INF/jsp/common/pagination.jspf" %>
  </div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
