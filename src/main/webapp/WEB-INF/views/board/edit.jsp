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

<main class="container">
    <section class="card">
        <h2 class="card-title">글 수정</h2>

        <%-- TODO: Controller에서 model.addAttribute("board", 수정할 게시글) 으로 넘겨주세요 --%>
        <form action="${ctx}/board/edit" method="post">
            <input type="hidden" name="boardId" value="${board.boardId}">
			<c:if test="${not empty errorMsg}">
				<script>alert('${errorMsg}');</script>
			</c:if>
            <div class="form-group">
                <label for="title" class="form-label">제목</label>
                <input type="text" id="title" name="title" class="form-control"
                       value="<c:out value='${board.title}' />"
                       placeholder="제목을 입력하세요" maxlength="100" required>
            </div>

            <div class="form-group">
                <label for="content" class="form-label">내용</label>
                <textarea id="content" name="content" class="form-control"
                          placeholder="내용을 입력하세요" required><c:out value="${board.content}" /></textarea>
            </div>

            <div class="form-actions">
                <a href="${ctx}/board/detail?boardId=${board.boardId}" class="btn">취소</a>
                <button type="submit" class="btn btn-primary">수정</button>
            </div>
        </form>
    </section>
</main>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
</body>
</html>
