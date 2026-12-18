package board.dao;

import java.util.List;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import board.dto.BoardDetailResponseDTO;
import board.dto.BoardEditRequestDTO;
import board.dto.BoardRequestDTO;
import board.dto.BoardResponseDTO;
import board.dto.BoardSearchDTO;
import board.dto.LoginResponseDTO;
import board.dto.LoginResponseDTO;

@Repository
public class BoardDAO {
	// 의존성
	@Autowired
	private SqlSessionTemplate sqlSession;
	// 게시판 전체 조회
	public List<BoardResponseDTO> selectList(BoardSearchDTO search){
		return sqlSession.selectList("boardDAO.getList", search);
	}
	// 게시판 전체 개수 조회
	public int selectCountTotalPage(BoardSearchDTO search) {
		return sqlSession.selectOne("boardDAO.countTotalPage", search);
	}
	// 게시판 상세 조회
	public BoardDetailResponseDTO selectDetail(Long boardId) {
		return sqlSession.selectOne("boardDAO.getDetail", boardId);
	}
	// 게시판 생성
	public int insertBoard(BoardRequestDTO board) {
		return sqlSession.insert("boardDAO.insertBoard", board);
	}
	// 게시판 수정
	public int updateBoard(BoardEditRequestDTO board) {
		return sqlSession.update("boardDAO.updateBoard", board);
	}
	// 게시판 삭제 [소프트 삭제]
	public int deleteBoard(Long boardId) {
		return sqlSession.update("boardDAO.deleteBoard", boardId);
	}
	
	// 게시글 검사
	public boolean selectBoard(Long boardId) {
		return sqlSession.selectOne("boardDAO.selectBoard", boardId);
	}
	
	// 조회수 증가
	public int updateView(Long boardId) {
		return sqlSession.update("boardDAO.updateView", boardId);
	}
	
	// 게시판 권한 검사
	public boolean existsBoardOwner(BoardEditRequestDTO board) {
		return sqlSession.selectOne("boardDAO.existsBoardOwner", board);
	}
	
	
}
