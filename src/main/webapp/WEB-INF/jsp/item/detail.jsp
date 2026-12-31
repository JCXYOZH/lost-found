<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="${detail.item.title}"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="detail-main">
  <nav aria-label="breadcrumb"><ol class="breadcrumb"><li class="breadcrumb-item"><a href="${ctx}/home">首页</a></li><li class="breadcrumb-item"><a href="${ctx}/item/list">失物招领</a></li><li class="breadcrumb-item active" aria-current="page">详情</li></ol></nav>
  <div class="row g-4 align-items-start">
    <div class="col-lg-7">
      <c:choose>
        <c:when test="${not empty detail.images}">
          <div id="itemCarousel" class="carousel slide panel-card gallery-card mb-3">
            <div class="carousel-inner rounded-3">
              <c:forEach items="${detail.images}" var="img" varStatus="s"><div class="carousel-item ${s.first ? 'active' : ''}"><img class="detail-image" src="${ctx}/media/${img.id}" alt="物品图片 ${s.index + 1}"></div></c:forEach>
            </div>
            <c:if test="${fn:length(detail.images) > 1}">
              <button class="carousel-control-prev" type="button" data-bs-target="#itemCarousel" data-bs-slide="prev"><span class="carousel-control-prev-icon"></span></button>
              <button class="carousel-control-next" type="button" data-bs-target="#itemCarousel" data-bs-slide="next"><span class="carousel-control-next-icon"></span></button>
            </c:if>
          </div>
        </c:when>
        <c:otherwise>
          <div class="no-image-hero mb-3"><div class="no-image-icon"><ui:icon name="${detail.item.itemType eq 'LOST' ? 'search' : 'backpack'}"/></div><span class="small">发布者未上传图片</span></div>
        </c:otherwise>
      </c:choose>
      <article class="panel-card detail-info-card">
        <h1 class="detail-title"><c:out value="${detail.item.title}"/></h1>
        <div class="detail-badges">
          <span class="badge ${detail.item.itemType eq 'LOST' ? 'text-bg-danger' : 'text-bg-success'}">${detail.item.itemType eq 'LOST' ? '失物' : '拾物'}</span>
          <span class="badge text-bg-light border"><c:out value="${detail.categoryName}"/></span>
          <ui:status kind="item" value="${detail.item.status}"/>
        </div>
        <div class="detail-description"><c:out value="${detail.item.description}"/></div>
        <div class="row g-3">
          <div class="col-sm-6"><div class="meta-tile"><div class="meta-label"><ui:icon name="map-pin"/>地点</div><div class="meta-value"><c:out value="${detail.locationName}"/><c:if test="${not empty detail.item.locationDetail}"> · <c:out value="${detail.item.locationDetail}"/></c:if></div></div></div>
          <div class="col-sm-6"><div class="meta-tile"><div class="meta-label"><ui:icon name="clock"/>时间</div><div class="meta-value">${fn:replace(detail.item.eventTime, 'T', ' ')}</div></div></div>
          <div class="col-sm-6"><div class="meta-tile"><div class="meta-label"><ui:icon name="tag"/>颜色 / 品牌</div><div class="meta-value"><c:out value="${empty detail.item.color ? '未填写' : detail.item.color}"/> / <c:out value="${empty detail.item.brand ? '未填写' : detail.item.brand}"/></div></div></div>
          <div class="col-sm-6"><div class="meta-tile"><div class="meta-label"><ui:icon name="user"/>发布者与联系方式</div><div class="meta-value"><c:out value="${detail.publisherNickname}"/> · <c:out value="${detail.maskedContact}"/></div></div></div>
        </div>
      </article>
    </div>
    <div class="col-lg-5">
      <c:if test="${not empty detail.confirmedMatches}">
        <div class="panel-card mb-3">
          <div class="section-title-row"><h2 class="h5 mb-0">已确认匹配</h2><span class="badge text-bg-light border">${fn:length(detail.confirmedMatches)}</span></div>
          <c:forEach items="${detail.confirmedMatches}" var="m"><a class="match-link" href="${ctx}/item/detail?id=${m.id}"><span><c:out value="${m.title}"/></span><span class="badge text-bg-info">查看</span></a></c:forEach>
        </div>
      </c:if>
      <div class="panel-card mb-3">
        <div class="section-title-row"><h2 class="h5 mb-0">操作</h2><ui:icon name="shield-check"/></div>
        <c:choose>
          <c:when test="${empty sessionScope.loginUserId}">
            <p class="small text-secondary">登录后可收藏、留言或申请认领。</p>
            <a class="btn btn-primary w-100" href="${ctx}/user/login">登录后操作</a>
          </c:when>
          <c:otherwise>
            <div class="action-stack">
              <form action="${ctx}/item/favorite" method="post" data-ajax="true" data-reload="true">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <input type="hidden" name="id" value="${detail.item.id}">
                <button class="btn ${detail.favorited ? 'btn-warning' : 'btn-outline-primary'}" type="submit">${detail.favorited ? '★ 已收藏' : '☆ 收藏'}</button>
              </form>
              <c:if test="${detail.item.userId ne sessionScope.loginUserId && (detail.item.status eq 'published' || detail.item.status eq 'matched')}">
                <button class="btn btn-success" type="button" data-bs-toggle="collapse" data-bs-target="#claimForm">申请认领</button>
              </c:if>
              <button class="btn btn-outline-secondary" type="button" data-bs-toggle="collapse" data-bs-target="#reportForm">举报该信息</button>
            </div>
            <c:if test="${detail.item.userId ne sessionScope.loginUserId && (detail.item.status eq 'published' || detail.item.status eq 'matched')}">
              <div class="collapse mt-3" id="claimForm">
                <div class="collapse-form-box">
                  <h3>提交认领申请</h3>
                  <p class="small text-secondary">同一用户对同一物品只能保留一条待处理或已通过的申请；被驳回或取消后可重新申请，其他用户仍可提交供管理员核验。</p>
                  <form action="${ctx}/claim/submit" method="post" data-ajax="true" data-success-redirect="${ctx}/claim/my">
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="itemId" value="${detail.item.id}">
                    <div class="mb-2"><label class="form-label small" for="claimReason">认领说明<span class="req" aria-hidden="true">*</span></label><textarea class="form-control" id="claimReason" name="claimReason" rows="2" required maxlength="1000"></textarea></div>
                    <div class="mb-3"><label class="form-label small" for="proofText">证明描述<span class="req" aria-hidden="true">*</span></label><textarea class="form-control" id="proofText" name="proofText" rows="3" required maxlength="2000" placeholder="描述只有真正主人知道的特征"></textarea></div>
                    <button class="btn btn-success w-100" type="submit">提交申请</button>
                  </form>
                </div>
              </div>
            </c:if>
            <div class="collapse mt-3" id="reportForm">
              <div class="collapse-form-box">
                <h3>举报内容</h3>
                <p class="small text-secondary">请基于事实提交举报，重复或不实举报将影响平台处理秩序。</p>
                <form action="${ctx}/report/submit" method="post" data-ajax="true" data-success-redirect="${ctx}/home">
                  <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="itemId" value="${detail.item.id}">
                  <div class="mb-2"><label class="form-label small" for="reportReason">原因<span class="req" aria-hidden="true">*</span></label><input class="form-control" id="reportReason" name="reason" required maxlength="120"></div>
                  <div class="mb-3"><label class="form-label small" for="reportDescription">补充说明 <span class="optional-label">（选填）</span></label><textarea class="form-control" id="reportDescription" name="description" rows="2" maxlength="1000"></textarea></div>
                  <button class="btn btn-outline-danger w-100" type="submit">提交举报</button>
                </form>
              </div>
            </div>
          </c:otherwise>
        </c:choose>
      </div>
      <div class="panel-card">
        <div class="section-title-row"><h2 class="h5 mb-0">留言</h2><span class="badge text-bg-light border">${fn:length(detail.comments)} 条</span></div>
        <c:choose>
          <c:when test="${empty detail.comments}"><p class="small text-secondary">暂时没有留言。</p></c:when>
          <c:otherwise><div class="comment-list"><c:forEach items="${detail.comments}" var="cm"><div class="comment-item"><div class="comment-content"><c:out value="${cm.content}"/></div><div class="comment-meta">用户 #${cm.userId} · ${fn:replace(cm.createdAt, 'T', ' ')}</div></div></c:forEach></div></c:otherwise>
        </c:choose>
        <c:if test="${not empty sessionScope.loginUserId}">
          <form class="comment-composer" action="${ctx}/comment/add" method="post" data-ajax="true" data-reload="true">
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}"><input type="hidden" name="itemId" value="${detail.item.id}">
            <label class="form-label small" for="commentContent">写下留言<span class="req" aria-hidden="true">*</span></label>
            <textarea class="form-control mb-2" id="commentContent" name="content" rows="2" required maxlength="1000"></textarea>
            <button class="btn btn-primary w-100" type="submit">发表留言</button>
          </form>
        </c:if>
      </div>
    </div>
  </div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
