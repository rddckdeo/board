<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<header class="header">
    <div class="header-inner">
        <a href="${ctx}/board/list" class="logo">
            <span class="logo-mark">B</span>
            <span>게시판</span>
        </a>

        <nav class="header-menu">
            <%-- TODO: 세션에 저장할 로그인 정보 이름(loginUser)은 직접 정한 이름으로 바꾸세요 --%>
            <c:choose>
                <c:when test="${not empty sessionScope.loginUser}">
                    <span class="header-user"><c:out value="${sessionScope.loginUser.name}" />님</span>
                    <a href="${ctx}/user/logout" class="btn">로그아웃</a>
                </c:when>
                <c:otherwise>
                    <a href="${ctx}/user/login" class="btn">로그인</a>
                    <a href="${ctx}/user/register" class="btn">회원가입</a>
                </c:otherwise>
            </c:choose>
            <a href="${ctx}/board/write" class="btn btn-primary">✏️ 글쓰기</a>
        </nav>
    </div>
</header>
