<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="用户管理"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="admin-work-main">
  <div class="page-heading"><div><span class="eyebrow-label"><ui:icon name="users"/>账号治理</span><h1>用户管理</h1><p class="text-secondary mb-0">共 ${page.total} 个账号 · 禁用账号将无法继续登录，重置密码会生成一次性凭据</p></div></div>
  <section class="panel-card filter-panel mb-3" aria-label="用户筛选">
    <form class="row g-2 align-items-end" action="${ctx}/admin/users" method="get">
      <div class="col-md-8"><label class="form-label small" for="userKeywordFilter">搜索用户</label><input class="form-control" id="userKeywordFilter" name="keyword" value="<c:out value='${param.keyword}'/>" placeholder="用户名、昵称、邮箱或手机号"></div>
      <div class="col-md-2 col-sm-6"><label class="form-label small" for="userStatusFilter">账号状态</label><select class="form-select" id="userStatusFilter" name="status"><option value="">全部状态</option><option value="normal" ${param.status eq 'normal' ? 'selected' : ''}>正常</option><option value="disabled" ${param.status eq 'disabled' ? 'selected' : ''}>禁用</option></select></div>
      <div class="col-md-2 col-sm-6 d-grid"><button class="btn btn-primary" type="submit">查询</button></div>
    </form>
  </section>
  <div class="panel-card admin-table-panel">
    <div class="table-responsive"><table class="table table-hover mb-0">
      <thead><tr><th>用户</th><th>联系方式</th><th>角色</th><th>状态</th><th>最近登录</th><th class="text-end">操作</th></tr></thead>
      <tbody>
        <c:forEach items="${page.items}" var="u">
          <tr>
            <td><div class="fw-semibold"><c:out value="${u.nickname}"/></div><div class="small text-secondary"><c:out value="${u.username}"/> · #${u.id}</div></td>
            <td class="small"><div><c:out value="${empty u.email ? '未填写邮箱' : u.email}"/></div><div class="text-secondary"><c:out value="${empty u.phone ? '未填写手机号' : u.phone}"/></div></td>
            <td><span class="badge ${u.role eq 'admin' ? 'text-bg-dark' : 'text-bg-light border'}">${u.role eq 'admin' ? '管理员' : '普通用户'}</span></td>
            <td><ui:status kind="common" value="${u.status}"/></td>
            <td class="small text-nowrap">${empty u.lastLoginTime ? '从未登录' : fn:replace(u.lastLoginTime, 'T', ' ')}</td>
            <td class="text-end"><div class="table-actions">
              <c:if test="${u.id ne sessionScope.loginUserId}"><form class="d-inline" action="${ctx}/admin/user/status" method="post" data-ajax="true" data-confirm="确定变更该用户状态吗？" data-reload="true"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="userId" value="${u.id}"><input type="hidden" name="status" value="${u.status eq 'normal' ? 'disabled' : 'normal'}"><button class="btn btn-sm ${u.status eq 'normal' ? 'btn-outline-danger' : 'btn-outline-success'}" type="submit">${u.status eq 'normal' ? '禁用' : '启用'}</button></form></c:if>
              <form class="d-inline" action="${ctx}/admin/user/reset" method="post" data-ajax="true" data-reveal-password="true" data-confirm="确定生成新的随机一次性密码吗？"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="userId" value="${u.id}"><button class="btn btn-sm btn-outline-warning" type="submit">重置密码</button></form>
            </div></td>
          </tr>
        </c:forEach>
      </tbody>
    </table></div>
    <c:if test="${empty page.items}"><div class="empty-state">没有符合条件的用户</div></c:if>
    <%@ include file="/WEB-INF/jsp/common/pagination.jspf" %>
  </div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
