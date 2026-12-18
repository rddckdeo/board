<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>새 글 작성 - 게시판</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/common.css">
</head>
<body>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<main class="container">
    <section class="card">
        <h2 class="card-title">새 글 작성</h2>

        <form id="writeForm" action="${ctx}/board/write" method="post">
            <div class="form-group">
                <label for="title" class="form-label">제목</label>
                <input type="text" id="title" name="title" class="form-control"
                       placeholder="제목을 입력하세요" maxlength="100" required>
            </div>

            <div class="form-group">
                <label for="content" class="form-label">내용</label>
                <textarea id="content" name="content" class="form-control"
                          placeholder="내용을 입력하세요" required></textarea>
            </div>

            <div class="form-actions">
                <a href="${ctx}/board/list" class="btn">취소</a>
                <button type="submit" class="btn btn-primary">등록</button>
            </div>
        </form>
    </section>
    
    <script>
    	const writeForm = document.getElementById("writeForm");
    	const title = document.getElementById("title");
    	const content = document.getElementById("content");
    	
    	// submit
    	writeForm.addEventListener("submit", function(e){
    		const titleValue = title.value.trim();
    		const contentValue = content.value.trim();
    		// 제목 및 내용 빈 값 확인
	    	if(titleValue == "" || contentValue == ""){
	    		e.preventDefault();
	    		alert("제목 및 내용을 입력해주세요.");
	    		return;
	    	}
    	})
    </script>
    
</main>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
</body>
</html>
