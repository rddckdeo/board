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

    <%-- ===== 게시글 ===== --%>
    <article class="card">
        <h1 class="post-title"><c:out value="${board.title}" /></h1>
		<c:if test="${not empty errorMsg}">
			<script>alert('${errorMsg}');</script>
		</c:if>
        <div class="post-meta">
            <span class="badge"><c:out value="${board.writer}" /></span>
            <span>${board.createdAtText}</span>
            <span>조회 ${board.view}</span>
        </div>

        <div class="post-content"><c:out value="${board.content}" /></div>

        <div class="post-actions">
            <a href="${ctx}/board/list" class="btn">← 목록</a>

            <div class="right">
            	<c:choose>
            		<c:when test="${sessionScope.loginUser.userId == board.userId}">
	            		<a href="${ctx}/board/edit?boardId=${board.boardId}" class="btn">수정</a>
		                <form id="deleteForm" action="${ctx}/board/delete" method="post">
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
	    <h2 class="comment-title">댓글 <span class="count" id="commentCount">0</span></h2>
		<%-- ===== 댓글 Content ===== --%>
	    <ul class="comment-list" id="commentList"></ul>
	    <form id="commentForm" class="comment-form">
	        <input type="hidden" id="boardId" value="${board.boardId}">
	        <input type="hidden" id="loginUser" value="${sessionScope.loginUser.userId}">
	        <textarea id="commentContent" class="form-control" placeholder="댓글을 입력하세요" maxlength="1000" required></textarea>
	        <button type="submit" class="btn btn-primary">등록</button>
	    </form>
	</section>
	
	<script>
		const commentList = document.getElementById('commentList');			// 댓글 컨텐츠
		const commentCount = document.getElementById('commentCount'); 		// 댓글 개수
		const commentForm = document.getElementById('commentForm');			// 댓글 form
		const commentContent = document.getElementById('commentContent');	// 댓글 입력란
		const boardId = document.getElementById('boardId').value;			// 게시판 번호
		const userId = document.getElementById("loginUser").value.trim();	// 사용자 id
		
		// 게시글 삭제 confirm
		const deleteForm = document.getElementById('deleteForm');
		if(deleteForm){
			deleteForm.addEventListener('submit', function(e){
				if(!confirm('게시글을 삭제하시겠습니까?')){
					e.preventDefault();
				}
			});
		}
		
		// 목록 가져오기
		function loadComments(){
			fetch('/comment/list?boardId=' + boardId,{method : 'GET'}) 
				.then(response => response.json())
				.then(result =>{
					// 요청 성공
					if(result.code === "SUCCESS"){
						renderComments(result.data);
					}
				})
				.catch(error => {
					console.error(error);
					alert("서버와 통신 중 오류가 발생했습니다.");
				})
		}
		// 렌더링
		function renderComments(list){
			// ul 비우기
			commentList.innerHTML = '';
			// 댓글 수 채우기
			commentCount.textContent = list.length;
			// 댓글이 없을 경우 : 첫 댓글을 남겨주세요 li 넣기
			if(list.length === 0){
				const li = document.createElement('li');
				li.className = 'empty';
				li.textContent = '첫 댓글을 남겨보세요.';
				commentList.appendChild(li);
				return;
			}
			// 리스트 반복문
			list.forEach(comment => {
				const li = document.createElement('li');
				li.className = 'comment-item';
				
				const head = document.createElement('div');
				head.className = 'comment-head';
				
				const left = document.createElement('div');
				left.className = 'left';
				
				const right = document.createElement('div');
				right.className = 'right';
				
				const writer = document.createElement('span');
				writer.className = 'badge';
				writer.textContent = comment.writer;
				
				const date = document.createElement('span');
				date.className = 'comment-date';
				date.textContent = comment.createdAtText;
				// 요소 자식 선언
				left.appendChild(writer);
				left.appendChild(date);
				head.appendChild(left);
				// 작성자 본인만 수정 및 삭제 버튼이 보이게 설정
				if(String(comment.userId) === userId){
					// 수정 버튼
					const editBtn = document.createElement('button');
					editBtn.className = 'btn btn-text';
					editBtn.textContent = '수정';
					editBtn.type = 'button';	
					// 삭제 버튼
					const removeBtn = document.createElement('button');
					removeBtn.className = 'btn btn-text danger';
					removeBtn.textContent = '삭제';
					removeBtn.type = 'button';
					// 이벤트 설정
					editBtn.addEventListener('click',() => editComment(comment, li));
					removeBtn.addEventListener('click', () => deleteComment(comment));
					// 자식 설정
					right.appendChild(editBtn);
					right.appendChild(removeBtn);
					head.appendChild(right);
				}
				
				const content = document.createElement('p');
				content.className = 'comment-content';
				content.textContent = comment.content;
				
				li.appendChild(head);
				li.appendChild(content);
				commentList.appendChild(li);
			})
		}
		// 등록 submit : form submit
		commentForm.addEventListener("submit", function(e){
			e.preventDefault();
			// 로그인 여부 확인하기
			if(userId == ""){
				alert("로그인을 하신 후 이용하실 수 있습니다.")
				return;
			}
			// 게시글 필수값 확인
			if(commentContent.value.trim() == ""){
				alert("내용을 입력해주세요.");
				e.preventDefault();
				return;
			}
			fetch('/comment/write',{
					method : 'POST',
					headers : {'Content-Type' : 'application/json'},
					body : JSON.stringify({
						boardId : boardId,
						content : commentContent.value
					})
				})
				.then(response => response.json())
				.then(result =>{
					// 요청 성공
					if(result.code === "SUCCESS"){
						alert("댓글 작성이 완료되었습니다.");
						loadComments();
						// 댓글 입력칸 비우기
						commentContent.value = "";
					// 요청 실패
					}else{
						alert(result.message);
					}
				})
				.catch(error => {
					console.error(error);
					alert("서버와 통신 중 오류가 발생했습니다.");
				})
		})
		
		// 함수 모음
		// 댓글 수정 함수
		function editComment(comment, li){
			// textarea가 열려있을 경우 return
			if(li.querySelector('.comment-edit')){
				return;
			}
			// 수정칸 묶음 div 만들기
			const editBox = document.createElement('div');
			editBox.className = 'comment-edit';
			
			// textarea 생성
			const textarea = document.createElement('textarea');
			textarea.className = 'form-control';
			textarea.maxLength = 1000;
			textarea.value = comment.content;
			
			// 버튼 묶음 생성
			const actions = document.createElement('div');
			actions.className = 'comment-edit-actions';
			
			// 취소 버튼 생성
			const cancelBtn = document.createElement('button');
			cancelBtn.type = 'button';
			cancelBtn.className = 'btn btn-sm';
			cancelBtn.textContent = '취소';
			
			// 저장 버튼 생성
			const saveBtn = document.createElement('button');
			saveBtn.type = 'button';
			saveBtn.className = 'btn btn-primary btn-sm';
			saveBtn.textContent = '저장';
			
			// 자식 설정
			actions.appendChild(cancelBtn);
			actions.appendChild(saveBtn);
			editBox.appendChild(textarea);
			editBox.appendChild(actions);
			li.appendChild(editBox);
			
			textarea.focus();
			
			// 저장 버튼 클릭 시
			saveBtn.addEventListener('click', () => {
				fetch('/comment/edit', {
					method : 'POST',
					headers : {'Content-Type' : 'application/json'},
					body : JSON.stringify({
						boardId : boardId,
						commentId : comment.commentId,
						content : textarea.value
					})
				})
				.then(response => response.json())
				.then(result => {
					if(result.code === "SUCCESS"){
						alert(result.message);
						loadComments();
					}else{
						alert(result.message);
					}
				})
				.catch(error => {
					console.log(error);
				})
			})
			// 취소 버튼 클릭 시
			cancelBtn.addEventListener('click', () => editBox.remove())
		}
		// 댓글 삭제 버튼
		function deleteComment(comment){
			if(!confirm('댓글을 삭제하시겠습니까?')){
				return;
			}
			fetch('/comment/delete', {
				method : 'POST',
				headers : {'Content-Type' : 'application/json'},
				body : JSON.stringify({
					boardId : boardId,
					commentId : comment.commentId
				})
			})
			.then(response => response.json())
			.then(result => {
				if(result.code === 'SUCCESS'){
					alert(result.message);
					loadComments();
				}else{
					alert(result.message);
				}
			})
			.catch(error => {
				console.log(error);
				alert('서버와 통신 중 오류가 발생했습니다.');
			})
		}
		// 페이지가 열리면 한 번 실행
		loadComments();
	</script>

</main>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
</body>
</html>
