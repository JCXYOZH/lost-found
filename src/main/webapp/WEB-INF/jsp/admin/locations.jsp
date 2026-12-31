<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="地点管理"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="admin-work-main">
  <div class="page-heading"><div><span class="eyebrow-label"><ui:icon name="map-pin"/>地点字典</span><h1>校园地点管理</h1><p class="text-secondary mb-0">受控地点字典用于统计和匹配 · 可维护启停状态与展示排序</p></div></div>
  <section class="panel-card mb-4 dict-create-card">
    <div class="section-title-row"><h2 class="h5">新增地点</h2><span class="small text-secondary">受控字典用于匹配与统计</span></div>
    <form action="${ctx}/admin/location/save" method="post" class="row g-3 align-items-end" data-ajax="true" data-reload="true">
      <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
      <div class="col-md-3"><label class="form-label small" for="newLocName">名称<span class="req" aria-hidden="true">*</span></label><input class="form-control" id="newLocName" name="name" required maxlength="100"></div>
      <div class="col-md-5"><label class="form-label small" for="newLocDesc">说明 <span class="optional-label">（选填）</span></label><input class="form-control" id="newLocDesc" name="description" maxlength="255" placeholder="地点位置或使用说明"></div>
      <div class="col-md-2 col-sm-6"><label class="form-label small" for="newLocSort">排序</label><input class="form-control" id="newLocSort" type="number" min="0" name="sortNo" value="100"></div>
      <div class="col-md-2 col-sm-6 d-grid"><button class="btn btn-primary" type="submit">新增</button></div>
    </form>
  </section>
  <div class="panel-card admin-table-panel">
    <div class="table-responsive"><table class="table table-hover mb-0 dict-table">
      <thead><tr><th>名称</th><th>说明</th><th>排序</th><th>状态</th><th class="text-end">保存</th></tr></thead>
      <tbody>
        <c:forEach items="${locations}" var="loc">
          <tr>
            <td><form id="locForm${loc.id}" action="${ctx}/admin/location/save" method="post" data-ajax="true" data-reload="true"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="id" value="${loc.id}"><input class="form-control form-control-sm" name="name" value="<c:out value='${loc.name}'/>" required maxlength="100" aria-label="地点名称"></form></td>
            <td><input form="locForm${loc.id}" class="form-control form-control-sm" name="description" value="<c:out value='${loc.description}'/>" maxlength="255" aria-label="地点说明"></td>
            <td class="dict-sort-cell"><input form="locForm${loc.id}" class="form-control form-control-sm" type="number" min="0" name="sortNo" value="${loc.sortNo}" aria-label="排序号"></td>
            <td class="dict-status-cell"><select form="locForm${loc.id}" class="form-select form-select-sm" name="status" aria-label="地点状态"><option value="active" ${loc.status eq 'active' ? 'selected' : ''}>启用</option><option value="disabled" ${loc.status eq 'disabled' ? 'selected' : ''}>禁用</option></select></td>
            <td class="text-end"><button form="locForm${loc.id}" class="btn btn-sm btn-primary" type="submit">保存</button></td>
          </tr>
        </c:forEach>
      </tbody>
    </table></div>
  </div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
