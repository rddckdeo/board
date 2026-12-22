package app.user.service.impl;

import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import app.common.exception.InvalidInputException;
import app.common.exception.NoUserException;
import app.common.exception.PasswordMismatchException;
import app.user.dao.UserDAO;
import app.user.dto.LoginRequestDTO;
import app.user.dto.LoginResponseDTO;
import app.user.dto.MyPageResponseDTO;
import app.user.dto.RegisterRequestDTO;
import app.user.dto.WithdrawRequestDTO;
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
		String password = userDao.getPasswordByLoginId(data.getLoginId());
		if(passwordEncoder.matches(data.getPassword(), password)) {
			login = userDao.login(data);
			return login;
		}
		return login;
	}
	
	// 회원가입
	public boolean registry(RegisterRequestDTO register) {
		// 입력값 검증
		if(!validation(register)) {
			throw new InvalidInputException("회원가입 중 문제가 발생하였습니다. 입력 값을 확인해주세요");
		}
		// 정규식 검사
		if(!regEx(register)) {
			throw new InvalidInputException("입력 형식이 올바르지 않습니다. 아이디, 비밀번호, 이메일 형식을 다시 확인해주세요");
		}
		
		register.setPassword(passwordEncoder.encode(register.getPassword()));
		int result = userDao.register(register);
		if(result > 0) {
			return true;
		}
		return false;
	}
	// 회원탈퇴
	public boolean deletionUser(WithdrawRequestDTO dto) {
		// 회원이 존재하는지 확인하기
		if(!checkUser(dto.getUserId())) {
			throw new NoUserException("존재하지 않는 회원입니다.");
		}
		// 값이 존재하는지
		if(isEmpty(dto.getPassword()) || isEmpty(dto.getPasswordConfirm())) {
			throw new InvalidInputException("값이 비어있습니다. 다시 입력해주세요");
		}
		// 비밀번호가 서로 동일한지
		if(!Objects.equals(dto.getPassword(), dto.getPasswordConfirm())) {
			throw new PasswordMismatchException("비밀번호가 동일하지 않습니다.");
		}
		// 비밀번호 재확인 (Bycrypt matches) 및 탈퇴 여부 확인
		if(!passwordEncoder.matches(dto.getPassword(),userDao.getPasswordByUserId(dto.getUserId()))) {
			throw new PasswordMismatchException("비밀번호가 틀렸습니다. 다시 시도해주시길 바랍니다.");
		}
		
		int result = userDao.deleteUser(dto);
		if(result > 0) {
			return true;
		}
		return false;   
	}
	
	public MyPageResponseDTO getMypage(Long userId) {
		// 회원이 존재하는지 확인하기
		if(!checkUser(userId)) {
			throw new NoUserException("존재하지 않는 회원입니다.");
		}
		MyPageResponseDTO list = userDao.getUserInfo(userId);
		return list;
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
	
	// 입력값 검증
	public boolean validation(RegisterRequestDTO register) {
		// 아이디, 비밀번호, 이름, 생일, 주소, 이메일
		String loginId = register.getLoginId();
		String password = register.getPassword();
		String name = register.getName();
		String birth = register.getBirth();
		String address = register.getAddress(); 
		String email = register.getEmail();
		
		// 필수 값 확인
		if(isEmpty(loginId)
				|| isEmpty(password) 
				|| isEmpty(name)
				|| isEmpty(birth)
				|| isEmpty(address)
				|| isEmpty(email)) {
			return false;
		}
		// id 검증
		if(!checkLoginId(register.getLoginId())) {
			return false;
		}
		// 이메일 검증
		if(!checkLoginEmail(register.getEmail())) {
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
