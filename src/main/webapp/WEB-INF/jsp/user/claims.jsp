<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="我的认领"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="account-page-main wide-account-main">
  <div class="page-heading"><div><span class="eyebrow-label"><ui:icon name="file-text"/>认领记录</span><h1>我的认领</h1><p class="text-secondary mb-0">共 ${page.total} 条申请</p></div><a class="btn btn-outline-primary" href="${ctx}/item/list">继续浏览线索</a></div>
  <ui:personal-nav active="claims"/>
  <div class="panel-card table-panel">
    <c:choose>
      <c:when test="${empty page.items}"><div class="empty-state"><div class="empty-icon"><ui:icon name="file-text"/></div><p>还没有提交认领申请</p><a class="btn btn-primary btn-sm" href="${ctx}/item/list">浏览公开线索</a></div></c:when>
      <c:otherwise>
        <div class="table-responsive"><table class="table table-hover mb-0">
          <thead><tr><th>物品</th><th>认领说明</th><th>风险提示</th><th>状态</th><th>提交时间</th><th class="text-end">操作</th></tr></thead>
          <tbody>
            <c:forEach items="${page.items}" var="cl">
              <tr>
                <td><a class="fw-semibold text-decoration-none text-nowrap" href="${ctx}/item/detail?id=${cl.itemId}">物品 #${cl.itemId}</a></td>
                <td><div class="text-clamp-2 claim-reason-cell"><c:out value="${cl.claimReason}"/></div></td>
                <td><ui:status kind="risk" value="${cl.riskLevel}"/></td>
                <td><ui:status kind="claim" value="${cl.status}"/><c:if test="${not empty cl.reviewReason}"><div class="status-subnote text-secondary"><c:out value="${cl.reviewReason}"/></div></c:if></td>
                <td class="small text-nowrap">${fn:replace(cl.createdAt, 'T', ' ')}</td>
                <td class="text-end"><div class="table-actions"><c:if test="${cl.status eq 'pending'}"><form action="${ctx}/claim/cancel" method="post" data-ajax="true" data-confirm="确定取消这条认领申请吗？" data-reload="true"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="id" value="${cl.id}"><button class="btn btn-sm btn-outline-danger" type="submit">取消</button></form></c:if></div></td>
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
