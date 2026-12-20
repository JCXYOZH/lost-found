<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="修改资料"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<main class="container py-4 py-lg-5">
<div class="row justify-content-center"><div class="col-lg-8"><div class="panel-card">
  <div class="page-heading"><div><h1 class="h3">修改个人资料</h1><p class="text-secondary mb-0">用户名：<c:out value="${user.username}"/></p></div><a class="btn btn-outline-secondary" href="${ctx}/personal">返回个人中心</a></div>
  <form action="${ctx}/user/profile/update" method="post" data-ajax="true" data-success-redirect="${ctx}/user/profile">
    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
    <div class="mb-3"><label class="form-label" for="nickname">昵称</label><input class="form-control" id="nickname" name="nickname" value="<c:out value='${user.nickname}'/>" required maxlength="50"></div>
    <div class="row g-3"><div class="col-md-6"><label class="form-label" for="email">邮箱</label><input class="form-control" id="email" type="email" name="email" value="<c:out value='${user.email}'/>" maxlength="120"></div><div class="col-md-6"><label class="form-label" for="phone">手机号</label><input class="form-control" id="phone" name="phone" value="<c:out value='${user.phone}'/>" maxlength="30"></div></div>
    <button class="btn btn-primary mt-4" type="submit">保存资料</button>
  </form>
</div></div></div>
</main>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
