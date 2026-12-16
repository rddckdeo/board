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
import board.dto.CommentResponseDTO;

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
	public int selectCountTotalPage() {
		return sqlSession.selectOne("boardDAO.countTotalPage");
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
	
	// 댓글 조회
	public List<CommentResponseDTO> selectComment(Long boardId) {
		return sqlSession.selectList("boardDAO.getComment", boardId);
	}
	
	
	
	
	
	
	
}
