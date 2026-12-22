package app.user.dao;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import app.user.dto.LoginRequestDTO;
import app.user.dto.LoginResponseDTO;
import app.user.dto.MyPageResponseDTO;
import app.user.dto.RegisterRequestDTO;
import app.user.dto.WithdrawRequestDTO;

@Repository
public class UserDAO {
	
	@Autowired
	private SqlSessionTemplate sqlSession;
	
	// 비밀번호 요청
	public String getPasswordByLoginId(String loginId) {
		return sqlSession.selectOne("userDAO.getPasswordByLoginId", loginId);
	}
	// 비밀번호 요청
	public String getPasswordByUserId(Long userId) {
		return sqlSession.selectOne("userDAO.getPasswordByUserId", userId);
	}
	
	// 로그인
	public LoginResponseDTO login(LoginRequestDTO login) {
		return sqlSession.selectOne("userDAO.login", login);
	}
	
	// 회원가입
	public int register(RegisterRequestDTO register) {
		return sqlSession.insert("userDAO.register", register);
	}
	
	// 회원탈퇴
	public int deleteUser(WithdrawRequestDTO dto) {
		return sqlSession.update("userDAO.deleteUser", dto);
	}
	
	// 회원 정보 조회 [마이페이지]
	public MyPageResponseDTO getUserInfo(Long userId) {
		return sqlSession.selectOne("userDAO.getUserInfo", userId);
	}
	
	// 아이디 중복 확인
	public int checkLoginId(String loginId) {
		return sqlSession.selectOne("userDAO.checkLoginId", loginId);
	}
	// 이메일 중복 확인
	public int checkLoginEmail(String email) {
		return sqlSession.selectOne("userDAO.checkLoginEmail", email);
	}
	// 사용자 검사
	public boolean selectUser(Long userId) {
		return sqlSession.selectOne("userDAO.selectUser", userId);
	}
	
}
