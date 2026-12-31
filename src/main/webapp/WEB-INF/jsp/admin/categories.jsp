<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="分类管理"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="admin-work-main">
  <div class="page-heading"><div><span class="eyebrow-label"><ui:icon name="tag"/>字典配置</span><h1>物品分类管理</h1><p class="text-secondary mb-0">新增、编辑、启用或禁用分类 · 仅启用分类出现在发布与筛选选项中</p></div></div>
  <section class="panel-card mb-4 dict-create-card">
    <div class="section-title-row"><h2 class="h5">新增分类</h2><span class="small text-secondary">排序号越小越靠前</span></div>
    <form action="${ctx}/admin/category/save" method="post" class="row g-3 align-items-end" data-ajax="true" data-reload="true">
      <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
      <div class="col-md-3"><label class="form-label small" for="newCatName">名称<span class="req" aria-hidden="true">*</span></label><input class="form-control" id="newCatName" name="name" required maxlength="80"></div>
      <div class="col-md-5"><label class="form-label small" for="newCatDesc">说明 <span class="optional-label">（选填）</span></label><input class="form-control" id="newCatDesc" name="description" maxlength="255" placeholder="分类使用说明"></div>
      <div class="col-md-2 col-sm-6"><label class="form-label small" for="newCatSort">排序</label><input class="form-control" id="newCatSort" type="number" min="0" name="sortNo" value="100"></div>
      <div class="col-md-2 col-sm-6 d-grid"><button class="btn btn-primary" type="submit">新增</button></div>
    </form>
  </section>
  <div class="panel-card admin-table-panel">
    <div class="table-responsive"><table class="table table-hover mb-0 dict-table">
      <thead><tr><th>名称</th><th>说明</th><th>排序</th><th>状态</th><th class="text-end">保存</th></tr></thead>
      <tbody>
        <c:forEach items="${categories}" var="cat">
          <tr>
            <td><form id="catForm${cat.id}" action="${ctx}/admin/category/save" method="post" data-ajax="true" data-reload="true"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="id" value="${cat.id}"><input class="form-control form-control-sm" name="name" value="<c:out value='${cat.name}'/>" required maxlength="80" aria-label="分类名称"></form></td>
            <td><input form="catForm${cat.id}" class="form-control form-control-sm" name="description" value="<c:out value='${cat.description}'/>" maxlength="255" aria-label="分类说明"></td>
            <td class="dict-sort-cell"><input form="catForm${cat.id}" class="form-control form-control-sm" type="number" min="0" name="sortNo" value="${cat.sortNo}" aria-label="排序号"></td>
            <td class="dict-status-cell"><select form="catForm${cat.id}" class="form-select form-select-sm" name="status" aria-label="分类状态"><option value="active" ${cat.status eq 'active' ? 'selected' : ''}>启用</option><option value="disabled" ${cat.status eq 'disabled' ? 'selected' : ''}>禁用</option></select></td>
            <td class="text-end"><button form="catForm${cat.id}" class="btn btn-sm btn-primary" type="submit">保存</button></td>
          </tr>
        </c:forEach>
      </tbody>
    </table></div>
  </div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
