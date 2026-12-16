<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${board.title}" /> - 게시판</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/common.css">
</head>
<body>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<main class="container">

    <%-- ===== 게시글 ===== --%>
    <%-- TODO: Controller에서 model.addAttribute("board", 게시글) 으로 넘겨주세요 --%>
    <article class="card">
        <h1 class="post-title"><c:out value="${board.title}" /></h1>
		<c:if test="${not empty errorMsg}">
			<script>alert('${errorMsg}');</script>
		</c:if>
        <div class="post-meta">
            <span class="badge"><c:out value="${board.writer}" /></span>
            <span>${board.createdAt}</span>
            <span>조회 ${board.view}</span>
        </div>

        <div class="post-content"><c:out value="${board.content}" /></div>

        <div class="post-actions">
            <a href="${ctx}/board/list" class="btn">← 목록</a>

            <%-- TODO: 작성자 본인일 때만 보이도록 조건을 걸어주세요 (예: sessionScope.loginUser.userId == board.userId) --%>
            <div class="right">
            	<c:choose>
            		<c:when test="${sessionScope.loginUser.userId == board.userId}">
	            		<a href="${ctx}/board/edit?boardId=${board.boardId}" class="btn">수정</a>
		                <form action="${ctx}/board/delete" method="post">
		                    <input type="hidden" name="boardId" value="${board.boardId}">
		                    <button type="submit" class="btn btn-danger">삭제</button>
		                </form>
            		</c:when>
            		<c:otherwise></c:otherwise>
                </c:choose>
            </div>
        </div>
    </article>

    <%-- ===== 댓글 ===== --%>
    <section class="card">
        <h2 class="comment-title">댓글 <span class="count">${commentList.size()}</span></h2>

        <ul class="comment-list">
            <c:forEach var="comment" items="${commentList}">
                <li class="comment-item">
                    <div class="comment-head">
                        <div class="left">
                            <span class="badge"><c:out value="${comment.writer}" /></span>
                            <span class="comment-date">${comment.createdAt}</span>
                        </div>

                        <%-- TODO: 댓글 작성자 본인일 때만 보이도록 조건을 걸어주세요 --%>
                        <div class="left">
                            <button type="button" class="btn btn-text">수정</button>
                            <form action="${ctx}/comment/delete" method="post">
                                <input type="hidden" name="commentId" value="${comment.commentId}">
                                <input type="hidden" name="boardId" value="${board.boardId}">
                                <button type="submit" class="btn btn-text danger">삭제</button>
                            </form>
                        </div>
                    </div>
                    <p class="comment-content"><c:out value="${comment.content}" /></p>
                </li>
            </c:forEach>

            <c:if test="${empty commentList}">
                <li class="empty">첫 댓글을 남겨보세요.</li>
            </c:if>
        </ul>

        <form action="${ctx}/comment/write" method="post" class="comment-form">
            <input type="hidden" name="boardId" value="${board.boardId}">
            <textarea name="content" class="form-control" placeholder="댓글을 입력하세요" maxlength="1000" required></textarea>
            <button type="submit" class="btn btn-primary">등록</button>
        </form>
    </section>

</main>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
</body>
</html>
