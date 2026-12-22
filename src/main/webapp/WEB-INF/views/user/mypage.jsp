<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>마이페이지 - 게시판</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/common.css">
</head>
<body>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<main class="container container-narrow">
    <section class="card">
        <h2 class="card-title">내 정보</h2>

        <dl class="info-list">
		    <dt>아이디</dt>
		    <dd><c:out value="${user.loginId}" /></dd>
		
		    <dt>이름</dt>
		    <dd><c:out value="${user.name}" /></dd>
		
		    <dt>이메일</dt>
		    <dd><c:out value="${user.email}" /></dd>
		
		    <dt>생년월일</dt>
		    <dd><c:out value="${user.birth}" /></dd>
		
		    <dt>주소</dt>
		    <dd><c:out value="${user.address}" /></dd>
		
		    <dt>가입일</dt>
		    <dd><c:out value="${user.createdAtText}" /></dd>
		</dl>

        <div class="form-actions">
            <a href="${ctx}/board/list" class="btn">목록으로</a>
            <a href="${ctx}/user/delete" class="btn btn-danger">회원탈퇴</a>
        </div>
    </section>
</main>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
</body>
</html>