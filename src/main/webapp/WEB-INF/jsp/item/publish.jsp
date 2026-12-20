<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="editing" value="${not empty param.itemId}"/><c:set var="pageTitle" value="${editing ? '编辑待审核信息' : '发布信息'}"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main class="container py-4 py-lg-5">
<div class="page-heading"><div><h1>${editing ? '编辑失物或拾物' : '发布失物或拾物'}</h1><p class="text-secondary mb-0">${editing ? '修改后重新进入待审核状态；为保护已审核内容，请在当前页重新核对并填写完整信息。' : '提交后进入待审核状态，管理员审核通过后公开展示。'}</p></div><a class="btn btn-outline-secondary" href="${ctx}/personal/posts">我的发布</a></div>
<div class="row g-4"><div class="col-xl-8"><div class="panel-card">
<form id="publishForm" action="${ctx}/item/publish" method="post" enctype="multipart/form-data" data-ajax="true" data-success-redirect="${ctx}/personal/posts">
  <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><c:if test="${editing}"><input type="hidden" name="itemId" value="${param.itemId}"></c:if>
  <div class="row g-3">
    <div class="col-md-6"><label class="form-label" for="itemType">信息类型</label><select class="form-select" id="itemType" name="itemType" required><option value="LOST" ${param.itemType eq 'LOST' ? 'selected' : ''}>我丢失了物品</option><option value="FOUND" ${param.itemType eq 'FOUND' ? 'selected' : ''}>我捡到了物品</option></select></div>
    <div class="col-md-6"><label class="form-label" for="categoryId">物品分类</label><select class="form-select" id="categoryId" name="categoryId" required><option value="">请选择</option><c:forEach items="${categories}" var="cat"><option value="${cat.id}" ${param.categoryName == cat.name ? 'selected' : ''}><c:out value="${cat.name}"/></option></c:forEach></select></div>
    <div class="col-12"><label class="form-label" for="title">标题</label><input class="form-control" id="title" name="title" required maxlength="120" value="<c:out value='${param.title}'/>" placeholder="简洁说明物品名称和显著特征"></div>
    <div class="col-12"><label class="form-label" for="description">详细描述</label><textarea class="form-control" id="description" name="description" rows="5" required maxlength="5000" placeholder="描述外观、特征、发现或丢失经过，但不要公开全部隐私信息"></textarea></div>
    <div class="col-md-6"><label class="form-label" for="locationId">校园地点</label><select class="form-select" id="locationId" name="locationId" required><option value="">请选择</option><c:forEach items="${locations}" var="loc"><option value="${loc.id}" ${param.locationName == loc.name ? 'selected' : ''}><c:out value="${loc.name}"/></option></c:forEach></select></div>
    <div class="col-md-6"><label class="form-label" for="locationDetail">具体位置</label><input class="form-control" id="locationDetail" name="locationDetail" maxlength="120" value="<c:out value='${param.locationDetail}'/>" placeholder="例如：三楼靠窗座位"></div>
    <div class="col-md-6"><label class="form-label" for="eventTime">丢失/拾取时间</label><input class="form-control" id="eventTime" type="datetime-local" name="eventTime" value="<c:out value='${param.eventTime}'/>" required></div>
    <div class="col-md-3"><label class="form-label" for="color">颜色</label><input class="form-control" id="color" name="color" maxlength="50" placeholder="黑色"></div>
    <div class="col-md-3"><label class="form-label" for="brand">品牌</label><input class="form-control" id="brand" name="brand" maxlength="80" placeholder="选填"></div>
    <div class="col-12"><label class="form-label" for="contactInfo">联系方式</label><input class="form-control" id="contactInfo" name="contactInfo" required maxlength="200" placeholder="手机号、邮箱或其他联系说明"><div class="form-text">游客和非发布者只看到脱敏内容。</div></div>
    <div class="col-12"><label class="form-label" for="images">物品图片</label><input class="form-control" id="images" type="file" name="images" accept=".jpg,.jpeg,.png,.webp,image/jpeg,image/png,image/webp" multiple data-image-input="imagePreview" data-max-files="3" data-max-bytes="2097152"><div class="form-text">最多 3 张，单张不超过 2MB；支持 JPG、PNG、WebP。</div><div id="imagePreview" class="mt-2"></div></div>
  </div>
  <div class="d-flex flex-wrap gap-2 mt-4"><button class="btn btn-primary px-4" type="submit">${editing ? '保存修改并重新提交' : '提交审核'}</button><button class="btn btn-outline-secondary" type="button" id="aiPreviewButton" data-form="publishForm" data-output="aiOutput">AI 辅助检查</button></div>
</form>
</div></div>
<div class="col-xl-4"><div class="panel-card mb-4"><h2 class="h5">发布建议</h2><ul class="small text-secondary mb-0 ps-3"><li>时间越准确，规则匹配越可靠。</li><li>描述显著划痕、配件或特殊标记，便于认领核验。</li><li>不要在描述中公开证件号码、验证码等敏感信息。</li><li>图片和文字将经过安全检查并进入审核。</li></ul></div><div class="panel-card"><h2 class="h5">AI 建议结果</h2><div id="aiOutput" class="ai-output small text-secondary">点击“AI 辅助检查”生成分类、关键词和缺失字段提示。断开 AI 时自动使用规则结果。</div></div></div></div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
