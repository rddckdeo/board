<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>유비앤티스랩_신입게시판</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/common.css">
</head>
<body>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<main class="container container-narrow">
    <section class="card auth-card">
        <h2 class="card-title">로그인</h2>
        <p class="card-desc">게시판 이용을 위해 로그인해 주세요.</p>

        <c:if test="${not empty errorMsg}">
            <div class="alert alert-error"><c:out value="${errorMsg}" /></div>
        </c:if>

        <form action="${ctx}/user/login" method="post">
            <div class="form-group">
                <label for="loginId" class="form-label">아이디</label>
                <input type="text" id="loginId" name="loginId" class="form-control"
                       placeholder="아이디를 입력하세요" maxlength="100" required autofocus>
            </div>

            <div class="form-group">
                <label for="password" class="form-label">비밀번호</label>
                <input type="password" id="password" name="password" class="form-control"
                       placeholder="비밀번호를 입력하세요" required>
            </div>

            <button type="submit" class="btn btn-primary btn-block">로그인</button>
        </form>

        <p class="auth-footer">
            아직 회원이 아니신가요?<a href="${ctx}/user/register">회원가입</a>
        </p>
    </section>
</main>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
</body>
</html>
