package board.controller;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import board.dto.ApiResponse;
import board.dto.LoginRequestDTO;
import board.dto.LoginResponseDTO;
import board.dto.RegisterRequestDTO;
import board.service.UserService;

@Controller
@RequestMapping("/user")
public class UserController {
	// 의존성
	@Autowired
	UserService userService;
	
	/* ============
		화면 이동
	============ */
	// 로그인 화면
	@GetMapping("/login")
	public String getLogin() {
		return "/user/login";
	}
	// 회원가입 화면
	@GetMapping("/register")
	public String getRegistry() {
		return "/user/register";	
	}
	
	/* ============ 
	 * 로그인 및 회원가입 처리 요청
	============ */
	// 로그인 메서드
	@PostMapping("/login")
	public String Login(HttpSession session, LoginRequestDTO data, Model model) {
		LoginResponseDTO result = userService.login(data);
		// 로그인 성공
		if(result != null) {
			 session.setAttribute("loginUser", result);
			 return "redirect:/board/list";
		}
		// 로그인 실패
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
		// 입력값 검증
		if(!validation(register)) {
			model.addAttribute("errorMsg", "회원가입 중 문제가 발생했습니다. 입력 값을 확인해주세요");
			return "user/register";
		}
		// 정규식 검사
		if(!regEx(register)) {
			model.addAttribute("errorMsg", "회원가입 중 문제가 발생했습니다. 정규식 검사를 다시해주시길 바랍니다.");
			return "user/register";
		}
		// 회원가입 성공
		if(userService.registry(register)) {
			return "redirect:/board/list";
		}
		// 회원가입 실패
		model.addAttribute("errorMsg", "회원가입 중 문제가 발생했습니다. 잠시후 다시 시도해주시길 바랍니다.");
		return "user/register";
	}
	
	// 중복 아이디 체크 메서드
	@ResponseBody
	@GetMapping("/checkLoginId")
	public ApiResponse<Void> checkLoginId(@RequestParam("loginId") String loginId) {
		// 중복된 아이디 검증
		if(!userService.checkLoginId(loginId)) {
			return new ApiResponse<>("FAILS", "이미 사용 중인 아이디입니다.", null);
		}
		// 중복 아이디 체크 허용
		return new ApiResponse<>("SUCCESS", "사용 가능한 아이디입니다.", null);
	}
	
	// 중복 이메일 체크 메서드
	@ResponseBody
	@GetMapping("/checkLoginEmail")
	public ApiResponse<Void> checkLoginEmail(@RequestParam("email") String email) {
		// 중복된 이메일 검증
		if(!userService.checkLoginEmail(email)) {
			return new ApiResponse<>("FAILS", "이미 사용 중인 이메일이 있습니다.", null);
		}
		// 중복 이메일 체크 허용
		return new ApiResponse<>("SUCCESS","사용 가능한 이메일입니다.", null);
	}
	
	/*
	 * 일반 메서드
	*/
	// 입력값 검증
	public boolean validation(RegisterRequestDTO register) {
		// 필수 값 확인 
		// 아이디, 비밀번호, 이름, 생일, 주소
		String loginId = register.getLoginId();
		String password = register.getPassword();
		String name = register.getName();
		String birth = register.getBirth();
		String address = register.getAddress(); 
		String email = register.getEmail();
		
		if(isEmpty(loginId)
				|| isEmpty(password) 
				|| isEmpty(name)
				|| isEmpty(birth)
				|| isEmpty(address)
				|| isEmpty(email)) {
			return false;
		}
		// id 검증
		if(!userService.checkLoginId(register.getLoginId())) {
			return false;
		}
		// 이메일 검증
		if(!userService.checkLoginEmail(register.getEmail())) {
			return false;
		}
		return true;
	}
	
	// 정규 표현식
	public boolean regEx(RegisterRequestDTO register) {
		// String matches("^[a-zA-Z0-9]{8,20}")
		// 아이디 정규식 확인 : 영어 및 숫자 사용 가능, 최소 8글자 최대 20글자
		if(!register.getLoginId().matches("^[a-zA-Z0-9]{8,20}")) {
			return false;
		}
		// 비밀번호 정규식 확인
		// - (?=.[A-Za-z]) : 영문 1개 이상
		// - (?=.*\\d) : 숫자 1개 이상
		// - (?=.*[^A-Za-z0-9]) : 영문,숫자가 아닌 문자 (특수문자)
		// - [!~~]{8,64} : 키보드 영문 자판 문자 8~64자
		if(!register.getPassword().matches("^(?=.*[A-Za-z])(?=.*\\d)(?=.*[^A-Za-z0-9])[!-~]{8,64}$")) {
			return false;
		}
		// 이메일 정규식 패턴 확인
		if(!register.getEmail().matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
			return false;
		}
		return true;
	}
	
	// 비어있는 값 검증
	private boolean isEmpty(String value) {
		return value == null || value.isBlank();
	}
	
	
}
