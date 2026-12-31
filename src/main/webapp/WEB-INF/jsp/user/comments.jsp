<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="我的留言"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="account-page-main">
  <div class="page-heading"><div><span class="eyebrow-label"><ui:icon name="message"/>互动记录</span><h1>我的留言</h1><p class="text-secondary mb-0">共 ${page.total} 条留言</p></div></div>
  <ui:personal-nav active="comments"/>
  <div class="panel-card table-panel comment-history-panel">
    <c:choose>
      <c:when test="${empty page.items}"><div class="empty-state"><div class="empty-icon"><ui:icon name="message"/></div><p>还没有发表留言</p><a class="btn btn-outline-primary btn-sm" href="${ctx}/item/list">浏览物品详情</a></div></c:when>
      <c:otherwise>
        <div class="list-group comment-history-list">
          <c:forEach items="${page.items}" var="cm">
            <div class="list-group-item comment-history-item">
              <div class="d-flex flex-column flex-md-row justify-content-between gap-3">
                <div class="flex-grow-1"><div class="comment-history-text"><c:out value="${cm.content}"/></div><div class="small text-secondary mt-2">物品 #${cm.itemId} · ${fn:replace(cm.createdAt, 'T', ' ')}</div></div>
                <div class="d-flex flex-wrap align-items-center gap-2 comment-history-actions">
                  <span class="badge ${cm.status eq 'visible' ? 'text-bg-success' : 'text-bg-secondary'}">${cm.status eq 'visible' ? '正常' : '已删除'}</span>
                  <a class="btn btn-sm btn-outline-primary" href="${ctx}/item/detail?id=${cm.itemId}">查看物品</a>
                  <c:if test="${cm.status eq 'visible'}"><form action="${ctx}/comment/delete" method="post" data-ajax="true" data-confirm="确定删除这条留言吗？" data-reload="true"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="id" value="${cm.id}"><button class="btn btn-sm btn-outline-danger" type="submit">删除</button></form></c:if>
                </div>
              </div>
            </div>
          </c:forEach>
        </div>
      </c:otherwise>
    </c:choose>
    <%@ include file="/WEB-INF/jsp/common/pagination.jspf" %>
  </div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
