<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="我的发布"/>
<c:set var="publishPath" value="/item/publish"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="account-page-main wide-account-main">
  <div class="page-heading">
    <div><span class="eyebrow-label"><ui:icon name="package"/>发布管理</span><h1>我的发布</h1><p class="text-secondary mb-0">共 ${page.total} 条信息</p></div>
    <a class="btn btn-primary" href="${ctx}/item/publish"><ui:icon name="edit"/> 发布新信息</a>
  </div>
  <ui:personal-nav active="posts"/>
  <div class="panel-card table-panel">
    <c:choose>
      <c:when test="${empty page.items}">
        <div class="empty-state"><div class="empty-icon"><ui:icon name="package"/></div><p>还没有发布记录</p><a class="btn btn-primary btn-sm" href="${ctx}/item/publish">发布第一条</a></div>
      </c:when>
      <c:otherwise>
        <div class="table-responsive"><table class="table table-hover mb-0">
          <thead><tr><th>物品</th><th>类型</th><th>时间地点</th><th>状态</th><th class="text-end">操作</th></tr></thead>
          <tbody>
            <c:forEach items="${page.items}" var="it">
              <c:url var="editUrl" value="${publishPath}"><c:param name="itemId" value="${it.id}"/></c:url>
              <tr>
                <td><a class="fw-semibold text-decoration-none" href="${ctx}/item/detail?id=${it.id}"><c:out value="${it.title}"/></a><div class="small text-secondary text-clamp-2 mt-1"><c:out value="${it.summary}"/></div></td>
                <td><span class="badge ${it.itemType eq 'LOST' ? 'text-bg-danger' : 'text-bg-success'}">${it.itemType eq 'LOST' ? '失物' : '拾物'}</span></td>
                <td class="small"><div><c:out value="${it.locationName}"/></div><div class="text-secondary">${fn:replace(it.eventTime, 'T', ' ')}</div></td>
                <td><ui:status kind="item" value="${it.status}"/><c:if test="${it.status eq 'rejected'}"><div class="status-subnote">可编辑后重新提交</div></c:if></td>
                <td class="text-end"><div class="table-actions">
                  <a class="btn btn-sm btn-outline-primary" href="${ctx}/item/detail?id=${it.id}">查看</a>
                  <c:if test="${it.status eq 'pending' || it.status eq 'rejected'}"><a class="btn btn-sm btn-outline-warning" href="${editUrl}">编辑</a></c:if>
                  <c:if test="${it.status ne 'completed' && it.status ne 'claimed' && it.status ne 'closed'}"><form class="d-inline" action="${ctx}/item/close" method="post" data-ajax="true" data-confirm="确定关闭这条信息吗？" data-reload="true"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="id" value="${it.id}"><button class="btn btn-sm btn-outline-secondary" type="submit">关闭</button></form></c:if>
                  <c:if test="${it.status ne 'completed' && it.status ne 'claimed'}"><form class="d-inline" action="${ctx}/item/delete" method="post" data-ajax="true" data-confirm="删除后不会公开展示，确定继续吗？" data-reload="true"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="id" value="${it.id}"><button class="btn btn-sm btn-outline-danger" type="submit">删除</button></form></c:if>
                </div></td>
              </tr>
            </c:forEach>
          </tbody>
        </table></div>
      </c:otherwise>
    </c:choose>
    <%@ include file="/WEB-INF/jsp/common/pagination.jspf" %>
  </div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
