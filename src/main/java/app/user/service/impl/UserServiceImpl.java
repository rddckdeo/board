package app.user.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import app.user.dao.UserDAO;
import app.user.dto.LoginRequestDTO;
import app.user.dto.LoginResponseDTO;
import app.user.dto.RegisterRequestDTO;
import app.user.service.UserService;

@Service
public class UserServiceImpl implements UserService{
	
	@Autowired
	UserDAO userDao;
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	// 로그인
	public LoginResponseDTO login(LoginRequestDTO data) {
		LoginResponseDTO login = null;
		String password = userDao.getPassword(data.getLoginId());
		if(passwordEncoder.matches(data.getPassword(), password)) {
			login = userDao.login(data);
			return login;
		}
		return login;
	}
	
	// 회원가입
	public boolean registry(RegisterRequestDTO register) {
		register.setPassword(passwordEncoder.encode(register.getPassword()));
		int result = userDao.register(register);
		if(result > 0) {
			return true;
		}
		return false;
	}
	
	/* ============
	 * 유효성 검사 메서드
	============ */
	// 중복 아이디 검사
	public boolean checkLoginId(String loginId) {
		int result = userDao.checkLoginId(loginId);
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
