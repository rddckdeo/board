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
        <h2 class="card-title">회원가입</h2>
        <p class="card-desc">아래 정보를 입력해 주세요.</p>

        <c:if test="${not empty errorMsg}">
            <div class="alert alert-error"><c:out value="${errorMsg}" /></div>
        </c:if>

        <form id="registerForm" action="${ctx}/user/register" method="post">
			<div class="form-group">
			    <label for="loginId" class="form-label">아이디<span class="required">*</span></label>
			    <div class="form-row">
			        <input type="text" id="loginId" name="loginId" class="form-control"
			               placeholder="아이디를 입력하세요" maxlength="100" required>
			        <button type="button" class="btn" onclick="checkLoginId()">중복확인</button>
			    </div>
			    <p id="loginIdMsg" class="form-hint"></p>
			</div>

            <div class="form-group">
                <label for="password" class="form-label">비밀번호<span class="required">*</span></label>
                <input type="password" id="password" name="password" class="form-control"
                       placeholder="비밀번호를 입력하세요" required>
                <p id="passwordRegMsg" class="form-error">비밀번호는 영문, 숫자, 특수문자를 각각 1개 이상 포함해 8~64자로 입력해 주세요.</p>
            </div>

            <div class="form-group">
                <label for="passwordConfirm" class="form-label">비밀번호 확인<span class="required">*</span></label>
                <input type="password" id="passwordConfirm" class="form-control"
                       placeholder="비밀번호를 한 번 더 입력하세요" required>
                <p id="passwordMsg" class="form-error">비밀번호가 일치하지 않습니다.</p>
            </div>

            <div class="form-group">
                <label for="name" class="form-label">이름<span class="required">*</span></label>
                <input type="text" id="name" name="name" class="form-control"
                       placeholder="이름을 입력하세요" maxlength="50" required>
            </div>

            <div class="form-group">
			    <label for="email" class="form-label">이메일<span class="required">*</span></label>
			    <div class="form-row">
			        <input type="email" id="email" name="email" class="form-control"
			               placeholder="example@email.com" maxlength="100" required>
			        <button type="button" class="btn" onclick="checkLoginEmail()">중복확인</button>
			    </div>
			    <p id="loginEmailMsg" class="form-hint"></p>
			</div>

            <div class="form-group">
                <label for="birth" class="form-label">생년월일<span class="required">*</span></label>
                <input type="date" id="birth" name="birth" class="form-control" required>
            </div>

            <div class="form-group">
			    <label for="postcode" class="form-label">주소<span class="required">*</span></label>
			
			    <div class="form-row">
			        <input type="text" id="postcode" class="form-control postcode-input"
			               placeholder="우편번호" readonly onclick="kakaoAddressBtn()">
			        <button type="button" class="btn" onclick="kakaoAddressBtn()">우편번호 찾기</button>
			    </div>
			
			    <div class="form-row">
			        <input type="text" id="baseAddress" class="form-control"
			               placeholder="주소" readonly onclick="kakaoAddressBtn()">
			    </div>
			
			    <div class="form-row">
			        <input type="text" id="detailAddress" class="form-control"
			               placeholder="상세주소" maxlength="30">
			        <input type="text" id="extraAddress" class="form-control"
			               placeholder="참고항목" readonly>
			    </div>
			
			    <input type="hidden" id="address" name="address">
			</div>

            <button type="submit" class="btn btn-primary btn-block">가입하기</button>
        </form>

        <p class="auth-footer">
            이미 계정이 있으신가요?<a href="${ctx}/user/login">로그인</a>
        </p>
    </section>
</main>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
<script src="//t1.kakaocdn.net/mapjsapi/bundle/postcode/prod/postcode.v2.js"></script>
<script>
	// validation
	let checkedLoginId = false; 		// 중복확인 ID
	let checkedLoginEmail = false; 		// 중복확인 Email
	let checkedLoginPassword = false; 	// 비밀번호 확인
	
	// 아이디 중복 확인
	function checkLoginId(){
		// 로그인 아이디 정보
		let loginId = document.getElementById("loginId").value.trim();
		let loginIdMsg = document.getElementById("loginIdMsg")
		// 아이디 칸이 비어있을 경우
		if(loginId == ""){
			alert("아이디를 입력해주세요");
			return;
		}
		// 정규표현식 : 아이디 검사
		const idPattern = /^[a-zA-Z0-9]{8,20}$/;

		if (!idPattern.test(loginId)) {
		    alert("아이디는 영문, 숫자 8~20자로 입력해 주세요.");
		    return;
		}
		
		// 요청 : 중복 아이디 검증
		fetch('/user/checkLoginId?loginId=' + loginId)
			.then(response => response.json())
			.then(result =>{
				if(result.code == "SUCCESS"){
					checkedLoginId = true;
					loginIdMsg.textContent= "사용 가능한 아이디입니다.";
					loginIdMsg.className = "msg-success";
				}else{
					checkedLoginId = false;
					loginIdMsg.textContent = "중복된 아이디입니다.";
					loginIdMsg.className = "msg-error";
				}
			})
	       .catch(e => {
	            alert("서버와 통신 중 오류가 발생했습니다.");
	        });
	}
	
	// 이메일 중복 확인
	function checkLoginEmail(){
		let email = document.getElementById("email").value.trim();
		let loginEmailMsg = document.getElementById("loginEmailMsg")
		// 이메일 칸이 비어있을 경우
		if(email == ""){
			alert("이메일을 입력해주세요");
			return;
		}
		// 정규 표현식 이메일 검사
		const emailPattern = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;

		if (!emailPattern.test(email)) {
		    alert("이메일 형식을 확인해 주세요.");
		    return;
		}
		
		fetch('/user/checkLoginEmail?email=' + email)
			.then(response => response.json())
			.then(result =>{
				if(result.code == "SUCCESS"){
					checkedLoginEmail = true;
					loginEmailMsg.textContent = "사용 가능한 이메일입니다.";
					loginEmailMsg.className = "msg-success";
				}else{
					checkedLoginEmail = false;
					loginEmailMsg.textContent = "중복된 이메일입니다.";
					loginEmailMsg.className = "msg-error";
				}
			})
			.catch(e => {
				alert("서버와 통신 중 오류가 발생했습니다.");
			})
	}
	
	// 비밀번호 검증
	function checkPassword(){
		let passwordMsg = document.getElementById("passwordMsg");
		let pwd = document.getElementById("password").value;
		let rePwd = document.getElementById("passwordConfirm").value;	
		// 비밀번호 정규 표현식 검사
		const pwdPattern = /^(?=.*[A-Za-z])(?=.*\d)(?=.*[^A-Za-z0-9])[!-~]{8,64}$/;
		let passwordRegMsg = document.getElementById("passwordRegMsg")
		if (!pwdPattern.test(pwd)) {
		    passwordRegMsg.textContent = "비밀번호는 영문, 숫자, 특수문자를 각각 1개 이상 포함해 8~64자로 입력해 주세요.";
		    return;
		}else{
			passwordRegMsg.textContent = "";
		}
		// 비밀번호 동일
		if(pwd === rePwd){
			checkedLoginPassword = true;
			passwordMsg.style.display = "none";
		}else{
			checkedLoginPassword = false;
			passwordMsg.style.display = "block";
		}
	}
	
	document.getElementById("registerForm").addEventListener("submit", function(e){
		// 주소 검사
		setFullAddress();
		// ID 중복 체크
		if(checkedLoginId == false){
			e.preventDefault();
			alert("ID 중복 체크를 해주세요");
			return;
		}
		// 이메일 중복 체크
		if(checkedLoginEmail == false){
			e.preventDefault();
			alert("이메일 중복 체크를 해주세요");
			return;
		}
		// 비밀번호 재확인
		if(checkedLoginPassword == false){
			e.preventDefault();
			alert("비밀번호 확인을 완료해주세요");
			return;
		}
		// 이름, 생년월일, 주소 값이 비어있는지 확인
		let checkedName = document.getElementById("name").value.trim();
		let checkedBirth = document.getElementById("birth").value.trim();
		let checkedAddress = document.getElementById("address").value.trim();
		if(checkedName == "" || checkedBirth == "" || checkedAddress == ""){
			e.preventDefault();
			alert("비어있는 칸이 있습니다 확인해주시길 바랍니다.")
		}
		
	})
	// 아이디 변경 시 초기화
	// [ 중복 체크를 하고 다시 아이디를 변경한 다음에 submit 하는 것을 방지]
	document.getElementById("loginId").addEventListener("input", function() {
	    checkedLoginId = false;
	    document.getElementById("loginIdMsg").textContent = "";
	});
	// 이메일 변경 시 초기화
	document.getElementById("email").addEventListener("input", function() {
		checkedLoginEmail = false;
	    document.getElementById("loginEmailMsg").textContent = "";
	});
	
	document.getElementById("password").addEventListener("input", checkPassword);
	document.getElementById("passwordConfirm").addEventListener("input", checkPassword);
	
	/* ================== 
	 카카오 주소 API
	================== */
	function kakaoAddressBtn(){
		new kakao.Postcode({
			// 검색 결과에서 특정 항목을 클릭했을 경우
			oncomplete: function(data){
				const postcode = document.getElementById("postcode");			// 우편번호
				const baseAddress = document.getElementById("baseAddress");		// 주소
				const extraAddress = document.getElementById("extraAddress");	// 참고사항
				
				if(data.userSelectedType  === "R"){
					// 도로명
					baseAddress.value = data.roadAddress;
					
					// 참고항목
					let extra = "";
					// 법정동 : "동·로·가"로 끝날 때만
					if(data.bname !== "" && /[동|로|가]$/g.test(data.bname)){
						extra += data.bname;
					}
					// 건물명 : 공동주택일 때만
					if(data.buildingName !== "" && data.apartment === "Y"){
						extra += (extra !== "" ? ", " + data.buildingName : data.buildingName);
					}
					// 값이 있으면 괄호로 감싸기
					extraAddress.value = (extra !== "") ? "(" + extra + ")" : "";
				}else{
					// 지번
					baseAddress.value = data.jibunAddress;
					
					extraAddress.value = "";
				}
				
				postcode.value = data.zonecode;
				
				// 상세주소 커서로 이동
				document.getElementById("detailAddress").focus();
			}
		}).open();
	}
	
	// 우편번호 + 기본주소 + 상세주소 + 참고항목 → hidden address
	function setFullAddress(){
	    const postcode = document.getElementById("postcode").value.trim();
	    const base = document.getElementById("baseAddress").value.trim();
	    const detail = document.getElementById("detailAddress").value.trim();
	    const extra = document.getElementById("extraAddress").value.trim();
	    const address = document.getElementById("address");

	    // 주소 검색을 안 했으면 빈 값 (→ 기존 빈 칸 검사에서 걸림)
	    if(postcode === "" || base === ""){
	        address.value = "";
	        return;
	    }

	    // 빈 칸은 빼고 띄어쓰기로 연결
	    const parts = [base, detail, extra].filter(v => v !== "");
	    address.value = "(" + postcode + ") " + parts.join(" ");
	}
	
</script>

</body>
</html>
