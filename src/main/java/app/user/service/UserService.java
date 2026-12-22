package app.user.service;

import app.user.dto.LoginRequestDTO;
import app.user.dto.LoginResponseDTO;
import app.user.dto.RegisterRequestDTO;
import app.user.dto.WithdrawRequestDTO;

public interface UserService {
	
	// 로그인 메서드
	public LoginResponseDTO login(LoginRequestDTO data);
	// 회원가입 메서드
	public boolean registry(RegisterRequestDTO register);
	// 회원탈퇴 메서드
	public boolean deletionUser(WithdrawRequestDTO loginUser);
	
	// 중복 회원 확인
	public boolean checkLoginId(String loginId);
	// 중복 이메일 확인
	public boolean checkLoginEmail(String email);
	
	// 사용자 검사
	public boolean checkUser(Long userId);
	
}
