package board.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import board.dao.UserDAO;
import board.dto.LoginRequestDTO;
import board.dto.LoginResponseDTO;
import board.dto.RegisterRequestDTO;
import board.service.UserService;

@Service
public class UserServiceImpl implements UserService{
	
	@Autowired
	UserDAO userDao;
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	// 로그인
	public LoginResponseDTO login(LoginRequestDTO data) {
		// 1. 로그인 정보 조회
		// - ID를 기반으로 Password 하나만 가져오기
		// - NULL일 경우
		LoginResponseDTO login = null;
		String password = userDao.getPassword(data.getLoginId());
		// 2. DB의 비밀번호와 대조
		if(passwordEncoder.matches(data.getPassword(), password)) {
			// 비밀번호 일치 시 회원 전체 데이터(비밀번호 제외) 요청 및 반환
			login = userDao.login(data);
			return login;
		}
		return login;
	}
	
	// 회원가입
	public boolean registry(RegisterRequestDTO register) {
		// 비밀번호 해시 함수 암호화
		register.setPassword(passwordEncoder.encode(register.getPassword()));
		int result = userDao.register(register);
		// 회원가입 성공
		if(result > 0) {
			return true;
		}
		return false;
		
	}
	
	// 중복 아이디 검사
	public boolean checkLoginId(String loginId) {
		int result = userDao.checkLoginId(loginId);
		// 중복되는 아이디가 있을 경우 : 결과가 1개 이상 존재 할 경우
		if(result > 0) {
			return false;
		}
		return true;
	}
	// 중복 이메일 검사
	public boolean checkLoginEmail(String email) {
		int result = userDao.checkLoginEmail(email);
		if(result > 0) {
			return false;
		}
		return true;
	}
	
	// 사용자 검사
	public boolean checkUser(Long userId) {
		boolean result = userDao.selectUser(userId);
		if(result == true) {
			return true;
		}
		return false;
	}
	
}
