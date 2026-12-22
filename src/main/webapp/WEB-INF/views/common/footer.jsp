<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<footer class="footer">
    © 2026 신입 게시판
    <c:if test="${not empty sessionScope.loginUser}">
        <div class="footer-links">
            <a href="${ctx}/user/delete">회원탈퇴</a>
        </div>
    </c:if>
</footer>