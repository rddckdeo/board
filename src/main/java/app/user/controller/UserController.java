package app.user.controller;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import app.common.exception.InvalidInputException;
import app.common.exception.NoUserException;
import app.common.exception.PasswordMismatchException;
import app.common.response.ApiResponse;
import app.user.dto.LoginRequestDTO;
import app.user.dto.LoginResponseDTO;
import app.user.dto.MyPageResponseDTO;
import app.user.dto.RegisterRequestDTO;
import app.user.dto.WithdrawRequestDTO;
import app.user.service.UserService;

@Controller
@RequestMapping("/user")
public class UserController {
	// 의존성
	@Autowired
	UserService userService;
	
	/* ============
		화면 이동
	============ */
	@GetMapping("/login")
	public String getLogin() {
		return "/user/login";
	}
	
	@GetMapping("/register")
	public String getRegistry() {
		return "/user/register";	
	}
	
	@GetMapping("/delete")
	public String getWithdraw() {
		return "/user/withdraw";
	}
	
	@GetMapping("/mypage")
	public String getMypage(HttpSession session, Model model) {
		LoginResponseDTO loginUser = (LoginResponseDTO)session.getAttribute("loginUser");
		try {
			MyPageResponseDTO list = userService.getMypage(loginUser.getUserId());
			model.addAttribute("user", list);
			return "/user/mypage";
		}catch(Exception e) {
			e.printStackTrace();
		}
		return "redirect:/board/list";
	}
	
	/* ============ 
	 * 로그인 및 회원가입 처리 요청
	============ */
	// 로그인 메서드
	@PostMapping("/login")
	public String Login(HttpSession session,HttpServletRequest request, LoginRequestDTO data, Model model) {
		LoginResponseDTO result = userService.login(data);
		if(result != null) {
			// 세션 발급 [ 세션 고정 공격 방지 ]
			request.changeSessionId();
			session.setAttribute("loginUser", result);
			return "redirect:/board/list";
		}
		model.addAttribute("errorMsg", "아이디, 비밀번호를 확인해주세요");
		return "user/login";
	}
	
	// 로그아웃 메서드
	@GetMapping("/logout")
	public String logout(HttpSession session) {
		session.invalidate();
		return "redirect:/board/list";
	}
	
	// 회원가입 메서드
	@PostMapping("/register")
	public String registry(RegisterRequestDTO register, Model model) {
		try {
			// 회원가입 성공
			if(userService.registry(register)) {
				return "redirect:/board/list";
			}
		}catch(InvalidInputException e) {
			model.addAttribute("errorMsg", e.getMessage());
			return "user/register";
		}catch(Exception e) {
			e.printStackTrace();
		    model.addAttribute("errorMsg", "회원가입 중 오류가 발생했습니다. 잠시 후 다시 시도해 주세요.");
			return "user/register";
		}
		// 회원가입 실패
		return "user/register";
	}
	
	// 회원탈퇴 메서드
	@PostMapping("/delete")
	public String deletionUser(WithdrawRequestDTO dto, HttpSession session, Model model) {
		LoginResponseDTO loginUser = (LoginResponseDTO)session.getAttribute("loginUser");
		dto.setUserId(loginUser.getUserId());
		try {
			if(userService.deletionUser(dto)) {
				session.invalidate();
				return "redirect:/board/list";
			}
		}catch(NoUserException | PasswordMismatchException | InvalidInputException e) {
			model.addAttribute("errorMsg", e.getMessage());
			return "/user/withdraw";
		}catch(Exception e) {
			model.addAttribute("errorMsg", "서버에 오류가 발생하였습니다. 잠시후 다시 시도해주세요");
			e.printStackTrace();
		}
		return "/user/withdraw";
	}
	
	// 중복 아이디 체크 메서드
	@ResponseBody
	@GetMapping("/checkLoginId")
	public ApiResponse<Void> checkLoginId(@RequestParam("loginId") String loginId) {
		if(!userService.checkLoginId(loginId)) {
			return new ApiResponse<>("FAILS", "이미 사용 중인 아이디입니다.", null);
		}
		return new ApiResponse<>("SUCCESS", "사용 가능한 아이디입니다.", null);
	}
	
	// 중복 이메일 체크 메서드
	@ResponseBody
	@GetMapping("/checkLoginEmail")
	public ApiResponse<Void> checkLoginEmail(@RequestParam("email") String email) {
		if(!userService.checkLoginEmail(email)) {
			return new ApiResponse<>("FAILS", "이미 사용 중인 이메일이 있습니다.", null);
		}
		return new ApiResponse<>("SUCCESS","사용 가능한 이메일입니다.", null);
	}
	
}
