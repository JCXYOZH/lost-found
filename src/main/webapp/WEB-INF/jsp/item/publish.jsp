<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="editing" value="${not empty editItem}"/>
<c:set var="pageTitle" value="${editing ? '编辑待审核信息' : '发布信息'}"/>
<c:set var="formItemType" value="${editing ? editItem.itemType : param.itemType}"/>
<c:set var="formCategoryId" value="${editing ? editItem.categoryId : param.categoryId}"/>
<c:set var="formLocationId" value="${editing ? editItem.locationId : param.locationId}"/>
<c:set var="formTitle" value="${editing ? editItem.title : param.title}"/>
<c:set var="formDescription" value="${editing ? editItem.description : param.description}"/>
<c:set var="formLocationDetail" value="${editing ? editItem.locationDetail : param.locationDetail}"/>
<c:set var="formEventTime" value="${editing ? editEventTime : param.eventTime}"/>
<c:set var="formColor" value="${editing ? editItem.color : param.color}"/>
<c:set var="formBrand" value="${editing ? editItem.brand : param.brand}"/>
<c:set var="formContactInfo" value="${editing ? editItem.contactInfo : param.contactInfo}"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="publish-main">
  <div class="page-heading">
    <div><span class="eyebrow-label"><ui:icon name="${editing ? 'edit' : 'plus'}"/></span><h1>${editing ? '编辑失物或拾物' : '发布失物或拾物'}</h1><p class="text-secondary mb-0">${editing ? '已载入当前信息；修改保存后将重新进入待审核状态。' : '提交后进入待审核状态，管理员审核通过后公开展示。'}</p></div>
    <a class="btn btn-outline-secondary" href="${ctx}/personal/posts">我的发布</a>
  </div>
  <div class="row g-4 align-items-start">
    <div class="col-xl-8">
      <div class="panel-card">
        <form id="publishForm" action="${ctx}/item/publish" method="post" enctype="multipart/form-data" data-ajax="true" data-success-redirect="${ctx}/personal/posts">
          <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><c:if test="${editing}"><input type="hidden" name="itemId" value="${editItem.id}"></c:if>
          <section class="form-section">
            <div class="form-section-head"><span class="section-step">1</span><div><h2>物品基本信息</h2><p>说清是什么物品，并用结构化字段方便他人检索</p></div></div>
            <div class="row g-3">
              <div class="col-md-6"><label class="form-label" for="itemType">信息类型<span class="req" aria-hidden="true">*</span></label><select class="form-select" id="itemType" name="itemType" required><option value="LOST" ${formItemType eq 'LOST' ? 'selected' : ''}>我丢失了物品</option><option value="FOUND" ${formItemType eq 'FOUND' ? 'selected' : ''}>我捡到了物品</option></select></div>
              <div class="col-md-6"><label class="form-label" for="categoryId">物品分类<span class="req" aria-hidden="true">*</span></label><select class="form-select" id="categoryId" name="categoryId" required><option value="">请选择</option><c:forEach items="${categories}" var="cat"><option value="${cat.id}" ${formCategoryId == cat.id ? 'selected' : ''}><c:out value="${cat.name}"/></option></c:forEach></select></div>
              <div class="col-12"><label class="form-label" for="title">标题<span class="req" aria-hidden="true">*</span></label><input class="form-control" id="title" name="title" required maxlength="120" value="<c:out value='${formTitle}'/>" placeholder="简洁说明物品名称和显著特征"><div class="form-text">最多 120 个字符，建议包含物品名称、颜色或品牌</div></div>
              <div class="col-12"><label class="form-label" for="description">详细描述（补充独有特征与经过）<span class="req" aria-hidden="true">*</span></label><textarea class="form-control" id="description" name="description" rows="5" required maxlength="5000" placeholder="只补充其他项没有的信息，如外观成色、配件、划痕、特殊标记、丢失或拾取经过；无需重复标题、分类、地点、时间、颜色和品牌"><c:out value="${formDescription}"/></textarea><div class="form-text">标题、分类、地点、时间、颜色、品牌已单独用于检索和匹配；描述请聚焦可核验的独有细节，不要公开证件号码、验证码等敏感信息。</div></div>
            </div>
          </section>
          <section class="form-section">
            <div class="form-section-head"><span class="section-step">2</span><div><h2>时间、地点与外观特征</h2><p>准确的时间和校园地点能显著提高规则匹配度</p></div></div>
            <div class="row g-3">
              <div class="col-md-6"><label class="form-label" for="locationId">校园地点<span class="req" aria-hidden="true">*</span></label><select class="form-select" id="locationId" name="locationId" required><option value="">请选择</option><c:forEach items="${locations}" var="loc"><option value="${loc.id}" ${formLocationId == loc.id ? 'selected' : ''}><c:out value="${loc.name}"/></option></c:forEach></select></div>
              <div class="col-md-6"><label class="form-label" for="locationDetail">具体位置 <span class="optional-label">（选填）</span></label><input class="form-control" id="locationDetail" name="locationDetail" maxlength="120" value="<c:out value='${formLocationDetail}'/>" placeholder="例如：三楼靠窗座位"><div class="form-text">最长 120 个字符</div></div>
              <div class="col-md-6"><label class="form-label" for="eventTime">丢失/拾取时间<span class="req" aria-hidden="true">*</span></label><div class="datetime-field ${not empty formEventTime ? 'has-value' : ''}"><input class="form-control" id="eventTime" type="datetime-local" name="eventTime" value="<c:out value='${formEventTime}'/>" required><span class="datetime-placeholder" aria-hidden="true">请选择日期和时间</span></div><div class="form-text">按实际丢失或拾取时间选择，精确到分钟，不可晚于当前时间 10 分钟以上。</div></div>
              <div class="col-6 col-md-3"><label class="form-label" for="color">颜色 <span class="optional-label">（选填）</span></label><input class="form-control" id="color" name="color" maxlength="50" value="<c:out value='${formColor}'/>" placeholder="黑色"></div>
              <div class="col-6 col-md-3"><label class="form-label" for="brand">品牌 <span class="optional-label">（选填）</span></label><input class="form-control" id="brand" name="brand" maxlength="80" value="<c:out value='${formBrand}'/>" placeholder="选填"></div>
            </div>
          </section>
          <section class="form-section">
            <div class="form-section-head"><span class="section-step">3</span><div><h2>联系方式与图片</h2><p>联系方式仅对本人和管理员完整展示，图片用于辅助辨认</p></div></div>
            <div class="row g-3">
              <div class="col-12"><label class="form-label" for="contactInfo">联系方式<span class="req" aria-hidden="true">*</span></label><input class="form-control" id="contactInfo" name="contactInfo" required maxlength="200" value="<c:out value='${formContactInfo}'/>" placeholder="手机号、邮箱或其他联系说明"><div class="form-text">游客和非发布者只看到脱敏内容。最长 200 个字符。</div></div>
              <div class="col-12">
                <label class="form-label" for="images">物品图片 <span class="optional-label">（选填）</span></label>
                <input class="form-control" id="images" type="file" name="images" accept=".jpg,.jpeg,.png,.webp,image/jpeg,image/png,image/webp" multiple data-image-input="imagePreview" data-max-files="3" data-max-bytes="2097152">
                <div class="form-text">最多 3 张，单张不超过 2MB；${editing ? '不选择图片将保留原有图片，选择新图片将替换全部原有图片。' : '支持 JPG、PNG、WebP。'}</div>
                <div id="imagePreview" class="mt-2"></div>
                <c:if test="${editing && not empty editImages}">
                  <div class="existing-images">
                    <div class="existing-images-head"><span>当前已保存图片（${fn:length(editImages)} 张）</span><span class="text-secondary fw-normal small">不重新选择文件即可原样保留</span></div>
                    <div class="existing-images-grid"><c:forEach items="${editImages}" var="img" varStatus="s"><img class="existing-thumb" src="${ctx}/media/${img.id}" alt="已上传物品图片 ${s.index + 1}" loading="lazy" decoding="async"></c:forEach></div>
                  </div>
                </c:if>
              </div>
            </div>
          </section>
          <div class="d-flex flex-wrap align-items-center gap-2 mt-4 pt-3 border-top">
            <button class="btn btn-primary px-4" type="submit">${editing ? '保存修改并重新提交' : '提交审核'}</button>
            <button class="btn btn-outline-primary" type="button" id="aiPreviewButton" data-form="publishForm" data-output="aiOutput"><ui:icon name="sparkles"/> AI 辅助检查</button>
            <span class="small text-secondary ms-md-auto">带 <span class="req" aria-hidden="true">*</span> 为必填项</span>
          </div>
        </form>
      </div>
    </div>
    <div class="col-xl-4">
      <div class="publish-aside">
        <div class="panel-card mb-3">
          <h2 class="h5 mb-3">发布流程</h2>
          <div class="publish-flow">
            <div class="publish-flow-item"><span class="publish-flow-num">1</span><span>填写物品特征并上传可选图片</span></div>
            <div class="publish-flow-item"><span class="publish-flow-num">2</span><span>可选使用 AI 检查分类与缺失信息</span></div>
            <div class="publish-flow-item"><span class="publish-flow-num">3</span><span>提交审核，通过后进入公开检索</span></div>
          </div>
        </div>
        <div class="panel-card mb-3">
          <h2 class="h5">发布建议</h2>
          <ul class="publish-tips">
            <li>时间越准确，规则匹配越可靠。</li>
            <li>描述显著划痕、配件或特殊标记，便于认领核验。</li>
            <li>不要在描述中公开证件号码、验证码等敏感信息。</li>
            <li>图片和文字将经过安全检查并进入审核。</li>
          </ul>
        </div>
        <div class="panel-card">
          <div class="section-title-row"><h2 class="h5 mb-0">AI 建议结果</h2><ui:icon name="bot"/></div>
          <div id="aiOutput" class="ai-output small text-secondary">点击“AI 辅助检查”生成分类、关键词和缺失字段提示。断开 AI 时自动使用规则结果。</div>
        </div>
      </div>
    </div>
  </div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
