package board.interceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.web.servlet.HandlerInterceptor;

public class LoginInterceptor implements HandlerInterceptor{
	
	@Override
	public boolean preHandle(
			HttpServletRequest request, 
			HttpServletResponse response,
			Object handler)
					throws Exception {
		// 1. 세션 가져오기
		HttpSession session = request.getSession(false);
		// 2. 세션이 없거나, 로그인 정보가 없을 경우
		if(session == null || session.getAttribute("loginUser") == null) {
			// 3. 로그인 페이지로 보내고 Controller 실행 중단
			response.sendRedirect(request.getContextPath() + "/user/login");
			return false;
		}
		// 4. 로그인한 사용자 -> Controller 실행
		return true;
	}
	
}
