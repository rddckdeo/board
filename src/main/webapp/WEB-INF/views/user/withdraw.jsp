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
        <h2 class="card-title">회원탈퇴</h2>
        <p class="card-desc">탈퇴를 위해 비밀번호를 한 번 더 확인합니다.</p>

        <c:if test="${not empty errorMsg}">
            <div class="alert alert-error"><c:out value="${errorMsg}" /></div>
        </c:if>

        <div class="alert alert-error withdraw-notice">
            <strong>탈퇴 전 확인해 주세요.</strong>
            <ul>
                <li>탈퇴하면 같은 계정으로 다시 로그인할 수 없습니다.</li>
                <li>작성한 게시글과 댓글은 삭제되지 않습니다.</li>
            </ul>
        </div>

        <form id="withdrawForm" action="${ctx}/user/delete" method="post">
            <div class="form-group">
                <label for="password" class="form-label">비밀번호<span class="required">*</span></label>
                <input type="password" id="password" name="password" class="form-control"
                       placeholder="비밀번호를 입력하세요" maxlength="64" required autofocus>
            </div>

            <div class="form-group">
                <label for="passwordConfirm" class="form-label">비밀번호 확인<span class="required">*</span></label>
                <input type="password" id="passwordConfirm" name ="passwordConfirm" class="form-control"
                       placeholder="비밀번호를 한 번 더 입력하세요" maxlength="64" required>
                <p id="passwordMsg" class="form-error" style="display:none;">비밀번호가 일치하지 않습니다.</p>
            </div>

            <div class="form-actions">
                <a href="${ctx}/board/list" class="btn">취소</a>
                <button type="submit" class="btn btn-danger">탈퇴하기</button>
            </div>
        </form>
    </section>
    
    <script>
    	const withdrawForm = document.getElementById("withdrawForm");
        const passwordMsg = document.getElementById("passwordMsg");
    	withdrawForm.addEventListener("submit", function(e){
    		const password = document.getElementById("password").value.trim();
        	const passwordConfirm = document.getElementById("passwordConfirm").value.trim();
    		// 빈 값 확인
    		if(password === "" || passwordConfirm === ""){
    			e.preventDefault();
    			alert("비밀번호를 입력해주세요");
    			return;
    		}
    		// 두 값이 같은지 확인
			if(password !== passwordConfirm){
				e.preventDefault();
	            passwordMsg.style.display = "block";
    			return;
    		}
    		// Confirm
    		if(!confirm("정말 탈퇴하시겠습니까? 탈퇴 후에는 되돌릴 수 없습니다.")){
    			e.preventDefault();
    			return;
    		}
    	})
    </script>
    
</main>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
</body>
</html>