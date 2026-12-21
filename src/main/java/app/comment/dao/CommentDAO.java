package app.comment.dao;

import java.util.List;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import app.comment.dto.CommentEditRequestDTO;
import app.comment.dto.CommentRequestDTO;
import app.comment.dto.CommentResponseDTO;

@Repository
public class CommentDAO {
	
	@Autowired
	SqlSessionTemplate sqlSession;
	
	// 댓글 조회
	public List<CommentResponseDTO> selectCommentList(Long boardId) {
		return sqlSession.selectList("commentDAO.selectCommentList", boardId); 
	}
	// 댓글 추가
	public int insertComment(CommentRequestDTO dto) {
		return sqlSession.insert("commentDAO.insertComment", dto);
	}
	// 댓글 수정
	public int updateComment(CommentEditRequestDTO dto) {
		return sqlSession.update("commentDAO.updateComment", dto); 
	}
	// 댓글 삭제
	public int deleteComment(CommentEditRequestDTO dto) {
		return sqlSession.update("commentDAO.deleteComment", dto);
	}
	// 댓글 검사
	public boolean selectComment(Long commentId) {
		return sqlSession.selectOne("commentDAO.selectComment", commentId);
	}
	// 댓글 권한 검사
	public boolean existsCommentOwner(CommentEditRequestDTO dto) {
		return sqlSession.selectOne("commentDAO.existsCommentOwner", dto);
	}
}
