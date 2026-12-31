<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="pageTitle" value="首页"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main id="mainContent" tabindex="-1" class="home-main">
  <section class="hero-banner">
    <div class="row align-items-center g-0">
      <div class="col-lg-7">
        <div class="hero-content">
          <span class="hero-badge"><ui:icon name="sparkles"/>校园失物招领 · 智能匹配</span>
          <h1 class="hero-title">让每一件遗失，<br class="d-none d-sm-inline">都有机会被找回</h1>
          <p class="hero-lead">记录丢失与拾取的时间、地点和细微特征，让分散的线索重新汇合；规则匹配与 AI 提供辅助，管理员核验后完成每一次归还。</p>
          <div class="hero-actions btn-mobile-block">
            <a class="btn btn-lg px-4 btn-hero-primary" href="${ctx}/item/publish"><ui:icon name="edit" cssClass="me-1"/>立即发布</a>
            <a class="btn btn-lg px-4 btn-hero-outline" href="${ctx}/item/list">浏览失物招领<ui:icon name="arrow-right" cssClass="ms-1"/></a>
          </div>
        </div>
      </div>
      <div class="col-lg-5 hero-art-wrap d-none d-lg-block">
        <%@ include file="/static/illustrations/campus-hero.svg" %>
      </div>
    </div>
  </section>

  <section class="home-search-shell" aria-labelledby="homeSearchTitle">
    <div class="panel-card home-search-card">
      <div class="search-card-head"><h2 id="homeSearchTitle">从一个线索开始查找</h2><span>支持物品特征与校园地点关键词</span></div>
      <form action="${ctx}/item/search" method="get" class="row g-3 align-items-end">
        <div class="col-lg-8">
          <label class="form-label" for="homeKeyword">搜索物品线索</label>
          <input class="form-control form-control-lg" id="homeKeyword" name="keyword" maxlength="80" placeholder="例如：黑色耳机、校园卡、图书馆">
        </div>
        <div class="col-lg-2 col-md-6">
          <label class="form-label" for="homeType">类型</label>
          <select class="form-select form-select-lg" id="homeType" name="itemType"><option value="">全部</option><option value="LOST">失物</option><option value="FOUND">拾物</option></select>
        </div>
        <div class="col-lg-2 col-md-6 d-grid"><button class="btn btn-primary btn-lg" type="submit">搜索</button></div>
      </form>
      <div class="quick-links" aria-label="快捷搜索">
        <span class="quick-links-label">常用线索</span>
        <a class="quick-pill" href="${ctx}/item/search?keyword=证件">证件卡类</a>
        <a class="quick-pill" href="${ctx}/item/search?keyword=耳机">电子设备</a>
        <a class="quick-pill" href="${ctx}/item/search?keyword=钥匙">钥匙</a>
        <a class="quick-pill" href="${ctx}/item/search?keyword=雨伞">雨伞水杯</a>
      </div>
    </div>
  </section>

  <div class="home-section-head">
    <div><span class="eyebrow-label">服务闭环</span><h2>从发布到归还，每一步都有迹可循</h2><p>信息经审核后公开，认领在线下核验交接，平台保留关键处理记录。</p></div>
  </div>
  <section class="row g-4" aria-label="平台服务">
    <div class="col-md-4"><div class="card home-feature-card">
      <div class="feature-icon"><ui:icon name="edit"/></div>
      <h3>规范发布</h3><p>填写时间、地点、颜色、品牌与联系方式，图片会经过格式、大小和内容校验。</p>
      <a href="${ctx}/item/publish" class="feature-link">发布信息<ui:icon name="arrow-right"/></a>
    </div></div>
    <div class="col-md-4"><div class="card home-feature-card">
      <div class="feature-icon warm"><ui:icon name="compass"/></div>
      <h3>检索与匹配</h3><p>按类型、分类、地点、时间筛选；规则引擎从六个维度形成候选，AI 提供排序与解释建议。</p>
      <a href="${ctx}/item/list" class="feature-link">查看列表<ui:icon name="arrow-right"/></a>
    </div></div>
    <div class="col-md-4"><div class="card home-feature-card">
      <div class="feature-icon"><ui:icon name="shield-check"/></div>
      <h3>审核与留痕</h3><p>发布信息经管理员审核；认领通过平台申请，高风险提示、审核结果和关键操作均可追溯。</p>
      <a href="${ctx}/notice/list" class="feature-link">查看公告<ui:icon name="arrow-right"/></a>
    </div></div>
  </section>

  <section class="trust-strip" aria-label="安全承诺">
    <div class="trust-item"><ui:icon name="check-circle"/><div><strong>先审核，再公开</strong><small>待审核与已驳回信息不进入公开检索</small></div></div>
    <div class="trust-item"><ui:icon name="lock"/><div><strong>联系方式脱敏保护</strong><small>仅发布者本人和管理员可查看完整联系方式</small></div></div>
    <div class="trust-item"><ui:icon name="shield"/><div><strong>AI 辅助而非裁决</strong><small>分类、匹配与风险建议均由人工最终确认</small></div></div>
  </section>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
