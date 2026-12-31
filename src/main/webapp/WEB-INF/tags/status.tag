<%@ tag pageEncoding="UTF-8" %>
<%@ attribute name="value" required="false" type="java.lang.String" %>
<%@ attribute name="kind" required="false" type="java.lang.String" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="k" value="${empty kind ? 'item' : kind}"/>
<c:set var="label" value=""/>
<c:set var="tone" value="status-closed"/>
<c:choose>
  <c:when test="${k eq 'item'}">
    <c:choose>
      <c:when test="${value eq 'pending'}"><c:set var="label" value="待审核"/><c:set var="tone" value="status-pending"/></c:when>
      <c:when test="${value eq 'published'}"><c:set var="label" value="已发布"/><c:set var="tone" value="status-published"/></c:when>
      <c:when test="${value eq 'matched'}"><c:set var="label" value="已匹配"/><c:set var="tone" value="status-matched"/></c:when>
      <c:when test="${value eq 'claimed'}"><c:set var="label" value="认领中"/><c:set var="tone" value="status-claimed"/></c:when>
      <c:when test="${value eq 'completed'}"><c:set var="label" value="已完成"/><c:set var="tone" value="status-completed"/></c:when>
      <c:when test="${value eq 'rejected'}"><c:set var="label" value="已驳回"/><c:set var="tone" value="status-rejected"/></c:when>
      <c:when test="${value eq 'closed'}"><c:set var="label" value="已关闭"/><c:set var="tone" value="status-closed"/></c:when>
      <c:otherwise><c:set var="label" value="${empty value ? '已关闭' : value}"/><c:set var="tone" value="status-closed"/></c:otherwise>
    </c:choose>
  </c:when>
  <c:when test="${k eq 'claim'}">
    <c:choose>
      <c:when test="${value eq 'pending'}"><c:set var="label" value="待处理"/><c:set var="tone" value="status-pending"/></c:when>
      <c:when test="${value eq 'approved'}"><c:set var="label" value="已通过"/><c:set var="tone" value="status-published"/></c:when>
      <c:when test="${value eq 'rejected'}"><c:set var="label" value="已拒绝"/><c:set var="tone" value="status-rejected"/></c:when>
      <c:when test="${value eq 'canceled'}"><c:set var="label" value="已取消"/><c:set var="tone" value="status-closed"/></c:when>
      <c:otherwise><c:set var="label" value="${empty value ? '待处理' : value}"/></c:otherwise>
    </c:choose>
  </c:when>
  <c:when test="${k eq 'risk'}">
    <c:choose>
      <c:when test="${value eq 'low'}"><c:set var="label" value="低风险"/><c:set var="tone" value="status-published"/></c:when>
      <c:when test="${value eq 'medium'}"><c:set var="label" value="中风险"/><c:set var="tone" value="status-pending"/></c:when>
      <c:when test="${value eq 'high'}"><c:set var="label" value="高风险"/><c:set var="tone" value="status-rejected"/></c:when>
      <c:otherwise><c:set var="label" value="待评估"/></c:otherwise>
    </c:choose>
  </c:when>
  <c:when test="${k eq 'notice'}">
    <c:choose>
      <c:when test="${value eq 'draft'}"><c:set var="label" value="草稿"/></c:when>
      <c:when test="${value eq 'published'}"><c:set var="label" value="已发布"/><c:set var="tone" value="status-published"/></c:when>
      <c:otherwise><c:set var="label" value="已下线"/></c:otherwise>
    </c:choose>
  </c:when>
  <c:when test="${k eq 'report'}">
    <c:choose>
      <c:when test="${value eq 'pending'}"><c:set var="label" value="待处理"/><c:set var="tone" value="status-pending"/></c:when>
      <c:when test="${value eq 'processed'}"><c:set var="label" value="已处理"/><c:set var="tone" value="status-published"/></c:when>
      <c:otherwise><c:set var="label" value="已驳回"/><c:set var="tone" value="status-rejected"/></c:otherwise>
    </c:choose>
  </c:when>
  <c:when test="${k eq 'ai'}">
    <c:choose>
      <c:when test="${value eq 'pending'}"><c:set var="label" value="待确认"/><c:set var="tone" value="status-pending"/></c:when>
      <c:when test="${value eq 'adopted'}"><c:set var="label" value="已采纳"/><c:set var="tone" value="status-published"/></c:when>
      <c:when test="${value eq 'rejected'}"><c:set var="label" value="已驳回"/><c:set var="tone" value="status-rejected"/></c:when>
      <c:when test="${value eq 'informational'}"><c:set var="label" value="辅助信息"/><c:set var="tone" value="status-matched"/></c:when>
      <c:otherwise><c:set var="label" value="${empty value ? '待确认' : value}"/></c:otherwise>
    </c:choose>
  </c:when>
  <c:when test="${k eq 'match'}">
    <c:choose>
      <c:when test="${value eq 'pending'}"><c:set var="label" value="待确认"/><c:set var="tone" value="status-pending"/></c:when>
      <c:when test="${value eq 'confirmed'}"><c:set var="label" value="已确认"/><c:set var="tone" value="status-published"/></c:when>
      <c:when test="${value eq 'rejected'}"><c:set var="label" value="已驳回"/><c:set var="tone" value="status-rejected"/></c:when>
      <c:otherwise><c:set var="label" value="已失效"/></c:otherwise>
    </c:choose>
  </c:when>
  <c:otherwise>
    <c:choose>
      <c:when test="${value eq 'normal' or value eq 'active' or value eq 'success' or value eq 'visible'}"><c:set var="label" value="${value eq 'normal' ? '正常' : (value eq 'active' ? '启用' : (value eq 'visible' ? '正常' : '成功'))}"/><c:set var="tone" value="status-published"/></c:when>
      <c:when test="${value eq 'disabled' or value eq 'deleted' or value eq 'failure'}"><c:set var="label" value="${value eq 'disabled' ? '已禁用' : (value eq 'deleted' ? '已删除' : '失败')}"/><c:set var="tone" value="status-rejected"/></c:when>
      <c:otherwise><c:set var="label" value="${empty value ? '—' : value}"/></c:otherwise>
    </c:choose>
  </c:otherwise>
</c:choose>
<span class="status-badge ${tone}"><c:out value="${label}"/></span>
