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
        <h2 class="card-title">전체 글<span class="count">${totalBoard}개</span></h2>
        <!-- 검색 및 정렬 -->
        <form action="${ctx}/board/list" method="get" class="board-toolbar">
		    <div class="search-box">
		        <select name="searchType" class="form-control form-select">
		            <option value="title"   ${param.searchType == 'title'   ? 'selected' : ''}>제목</option>
		            <option value="content" ${param.searchType == 'content' ? 'selected' : ''}>내용</option>
		            <option value="writer"  ${param.searchType == 'writer'  ? 'selected' : ''}>작성자</option>
		        </select>
		        <input type="text" name="keyword" class="form-control"
		               value="<c:out value='${param.keyword}' />" placeholder="검색어를 입력하세요">
		        <button type="submit" class="btn btn-primary">검색</button>
		    </div>
		
		    <select name="sort" class="form-control form-select sort-select" onchange="this.form.submit()">
		        <option value="latest" ${param.sort == 'latest' ? 'selected' : ''}>최신순</option>
		        <option value="oldest" ${param.sort == 'oldest' ? 'selected' : ''}>오래된순</option>
		        <option value="view"   ${param.sort == 'view'   ? 'selected' : ''}>조회순</option>
		    </select>
		</form>
		<c:if test="${not empty errorMsg}">
			<script>alert('${errorMsg}');</script>
		</c:if>
        <table class="board-table">
            <thead>
                <tr>
                    <th class="col-no">번호</th>
                    <th>제목</th>
                    <th class="col-writer">작성자</th>
                    <th class="col-date">작성일</th>
                    <th class="col-view">조회</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="board" items="${boardList}">
                    <tr>
                        <td class="col-no">${board.boardId}</td>
                        <td class="col-title">
                            <a href="${ctx}/board/detail?boardId=${board.boardId}" class="title-link">
                                <c:out value="${board.title}" />
                            </a>
                        </td>
                        <td class="col-writer"><span class="badge"><c:out value="${board.writer}" /></span></td>
                        <td class="col-date">${board.createdAtText}</td>
                        <td class="col-view">${board.view}</td>
                    </tr>
                </c:forEach>

                <c:if test="${empty boardList}">
                    <tr>
                        <td colspan="5" class="empty">등록된 게시글이 없습니다.</td>
                    </tr>
                </c:if>
            </tbody>
        </table>
        <%-- ===== 페이징 ===== --%>
		<c:set var="cur" value="${boardSearchDTO.page}" />
		<nav class="pagination">
		    <%-- 이전 --%>
		    <c:if test="${cur > 1}">
		        <c:url var="prevUrl" value="/board/list">
		            <c:param name="page" value="${cur - 1}" />
		            <c:param name="searchType" value="${param.searchType}" />
		            <c:param name="keyword" value="${param.keyword}" />
		            <c:param name="sort" value="${param.sort}" />
		        </c:url>
		        <a href="${prevUrl}" class="page-btn">‹</a>
		    </c:if>
		
		    <%-- 번호 --%>
		    <c:forEach var="i" begin="1" end="${totalPage}">
		        <c:url var="pageUrl" value="/board/list">
		            <c:param name="page" value="${i}" />
		            <c:param name="searchType" value="${param.searchType}" />
		            <c:param name="keyword" value="${param.keyword}" />
		            <c:param name="sort" value="${param.sort}" />
		        </c:url>
		        <c:choose>
		            <c:when test="${i == cur}">
		                <span class="page-btn active">${i}</span>
		            </c:when>
		            <c:otherwise>
		                <a href="${pageUrl}" class="page-btn">${i}</a>
		            </c:otherwise>
		        </c:choose>
		    </c:forEach>
		
		    <%-- 다음 --%>
		    <c:if test="${cur < totalPage}">
		        <c:url var="nextUrl" value="/board/list">
		            <c:param name="page" value="${cur + 1}" />
		            <c:param name="searchType" value="${param.searchType}" />
		            <c:param name="keyword" value="${param.keyword}" />
		            <c:param name="sort" value="${param.sort}" />
		        </c:url>
		        <a href="${nextUrl}" class="page-btn">›</a>
		    </c:if>
		</nav>
    </section>
</main>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
</body>
</html>
