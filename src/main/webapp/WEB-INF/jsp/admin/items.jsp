<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="物品管理"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="admin-work-main">
  <div class="page-heading">
    <div><span class="eyebrow-label"><ui:icon name="package"/>物品全周期</span><h1>物品管理</h1><p class="text-secondary mb-0">共 ${page.total} 条记录</p></div>
    <a class="btn btn-outline-primary" href="${ctx}/admin/review">待审核列表</a>
  </div>
  <section class="panel-card filter-panel mb-3" aria-label="物品筛选">
    <div class="filter-panel-head"><span class="filter-panel-title"><ui:icon name="filter"/>检索与状态筛选</span><a class="small text-decoration-none" href="${ctx}/admin/items">重置</a></div>
    <form class="row g-2 align-items-end" action="${ctx}/admin/items" method="get">
      <div class="col-md-4"><label class="form-label small" for="adminItemKeyword">关键词</label><input class="form-control" id="adminItemKeyword" name="keyword" value="<c:out value='${param.keyword}'/>" placeholder="标题或描述关键词"></div>
      <div class="col-md-2 col-sm-6"><label class="form-label small" for="adminItemStatus">状态</label><select class="form-select" id="adminItemStatus" name="status"><option value="">全部状态</option><option value="pending" ${param.status eq 'pending' ? 'selected' : ''}>待审核</option><option value="published" ${param.status eq 'published' ? 'selected' : ''}>已发布</option><option value="matched" ${param.status eq 'matched' ? 'selected' : ''}>已匹配</option><option value="claimed" ${param.status eq 'claimed' ? 'selected' : ''}>认领中</option><option value="completed" ${param.status eq 'completed' ? 'selected' : ''}>已完成</option><option value="closed" ${param.status eq 'closed' ? 'selected' : ''}>已关闭</option><option value="rejected" ${param.status eq 'rejected' ? 'selected' : ''}>已驳回</option></select></div>
      <div class="col-md-2 col-sm-6"><label class="form-label small" for="adminItemType">类型</label><select class="form-select" id="adminItemType" name="itemType"><option value="">全部类型</option><option value="LOST" ${param.itemType eq 'LOST' ? 'selected' : ''}>失物</option><option value="FOUND" ${param.itemType eq 'FOUND' ? 'selected' : ''}>拾物</option></select></div>
      <div class="col-md-3 col-sm-8"><label class="form-label small" for="adminItemCategory">分类</label><select class="form-select" id="adminItemCategory" name="categoryId"><option value="">全部分类</option><c:forEach items="${categories}" var="cat"><option value="${cat.id}" ${param.categoryId == cat.id ? 'selected' : ''}><c:out value="${cat.name}"/></option></c:forEach></select></div>
      <div class="col-md-1 col-sm-4 d-grid"><button class="btn btn-primary" type="submit">筛选</button></div>
    </form>
  </section>
  <div class="panel-card admin-table-panel">
    <div class="table-responsive"><table class="table table-hover mb-0">
      <thead><tr><th>物品</th><th>类型</th><th>时间地点</th><th>状态</th><th class="text-end">操作</th></tr></thead>
      <tbody>
        <c:forEach items="${page.items}" var="it">
          <tr>
            <td><div class="admin-item-cell"><c:if test="${not empty it.coverImage}"><img class="admin-item-thumb" src="${ctx}/media/${it.coverImage}" alt="" loading="lazy" decoding="async"></c:if><div><a class="fw-semibold text-decoration-none" href="${ctx}/item/detail?id=${it.id}" target="_blank" rel="noopener"><c:out value="${it.title}"/></a><div class="small text-secondary text-clamp-2"><c:out value="${it.summary}"/></div></div></div></td>
            <td><span class="badge ${it.itemType eq 'LOST' ? 'text-bg-danger' : 'text-bg-success'}">${it.itemType eq 'LOST' ? '失物' : '拾物'}</span></td>
            <td class="small"><div><c:out value="${it.locationName}"/></div><div class="text-secondary">${fn:replace(it.eventTime, 'T', ' ')}</div></td>
            <td><ui:status kind="item" value="${it.status}"/></td>
            <td class="text-end"><div class="table-actions">
              <a class="btn btn-sm btn-outline-primary" href="${ctx}/item/detail?id=${it.id}" target="_blank" rel="noopener">详情</a>
              <c:if test="${it.status eq 'published' || it.status eq 'matched'}"><form class="d-inline" action="${ctx}/admin/match/generate" method="post" data-ajax="true" data-reload="true"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="itemId" value="${it.id}"><button class="btn btn-sm btn-outline-info" type="submit">生成匹配</button></form></c:if>
              <c:if test="${it.status eq 'claimed'}"><form class="d-inline" action="${ctx}/admin/item/complete" method="post" data-ajax="true" data-confirm="确认双方已完成交接吗？" data-reload="true"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="itemId" value="${it.id}"><button class="btn btn-sm btn-outline-success" type="submit">完成交接</button></form></c:if>
              <c:if test="${it.status ne 'completed' && it.status ne 'closed'}"><form class="d-inline" action="${ctx}/item/close" method="post" data-ajax="true" data-confirm="确定关闭该信息吗？" data-reload="true"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="id" value="${it.id}"><button class="btn btn-sm btn-outline-secondary" type="submit">关闭</button></form></c:if>
            </div></td>
          </tr>
        </c:forEach>
      </tbody>
    </table></div>
    <c:if test="${empty page.items}"><div class="empty-state">没有符合条件的物品</div></c:if>
    <%@ include file="/WEB-INF/jsp/common/pagination.jspf" %>
  </div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
