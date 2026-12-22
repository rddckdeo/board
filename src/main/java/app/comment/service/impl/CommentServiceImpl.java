package app.comment.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import app.board.service.BoardService;
import app.comment.dao.CommentDAO;
import app.comment.dto.CommentEditRequestDTO;
import app.comment.dto.CommentRequestDTO;
import app.comment.dto.CommentResponseDTO;
import app.comment.service.CommentService;
import app.common.exception.BoardNotFoundException;
import app.common.exception.CommentNotFoundException;
import app.common.exception.InvalidInputException;
import app.common.exception.NoPermissionException;
import app.common.exception.NoUserException;
import app.user.service.UserService;

@Service
public class CommentServiceImpl implements CommentService{
	
	@Autowired
	CommentDAO commentDao;
	@Autowired
	UserService userService;
	@Autowired
	BoardService boardService;
	
	// 댓글 조회
	public List<CommentResponseDTO> getCommentList(Long boardId) {
		if(!boardService.checkBoard(boardId)) {
			throw new BoardNotFoundException("게시글이 없거나 삭제된 게시글입니다.");
		}
		return commentDao.selectCommentList(boardId);
	}
	
	// 댓글 생성
	public boolean postComment(CommentRequestDTO dto) {
		if(!userService.checkUser(dto.getUserId())) {
			throw new NoUserException("존재하지 않는 사용자입니다.");
		}
		if(isEmpty(dto.getContent())) {
			throw new InvalidInputException("내용을 작성해주세요");
		}
		if(!boardService.checkBoard(dto.getBoardId())) {
			throw new BoardNotFoundException("게시글이 없거나 삭제된 게시글입니다.");
		}
		int result = commentDao.insertComment(dto);
		if(result > 0) {
			return true;
		}
		return false;
	}
	
	// 댓글 수정
	public boolean editComment(CommentEditRequestDTO dto) {
		if(!userService.checkUser(dto.getUserId())) {
			throw new NoUserException("존재하지 않는 사용자입니다.");
		}
		if(isEmpty(dto.getContent())) {
			throw new InvalidInputException("내용을 작성해주세요");
		}
		if(!boardService.checkBoard(dto.getBoardId())) {
			throw new BoardNotFoundException("게시글이 없거나 삭제된 게시글입니다.");
		}
		if(!checkComment(dto.getCommentId())) {
			throw new CommentNotFoundException("존재하지 않는 댓글입니다.");
		}
		if(!isCommentOwner(dto)) {
			throw new NoPermissionException("사용자 권한이 없습니다.");
		}
		int result = commentDao.updateComment(dto);
		if(result <= 0) {
			return false;
		}
		return true;
	}
	
	// 댓글 삭제
	public boolean deleteComment(CommentEditRequestDTO dto) {
		if(!userService.checkUser(dto.getUserId())) {
			throw new NoUserException("존재하지 않는 사용자입니다.");
		}
		if(!boardService.checkBoard(dto.getBoardId())) {
			throw new BoardNotFoundException("게시글이 없거나 삭제된 게시글입니다.");
		}
		if(!checkComment(dto.getCommentId())) {
			throw new CommentNotFoundException("존재하지 않는 댓글입니다.");
		}
		if(!isCommentOwner(dto)) {
			throw new NoPermissionException("사용자 권한이 없습니다.");
		}
		int result = commentDao.deleteComment(dto);
		if(result <= 0) {
			return false;
		}
		return true;
	}
	
	/* ============
	 * 유효성 검사 메서드
	============ */
	
	// 댓글 검사
	public boolean checkComment(Long commentId) {
		boolean result = commentDao.selectComment(commentId);
		if(result) {
			return true;
		}
		return false;
	}
	
	// 필수값 검증
	private boolean isEmpty(String value) {
		return value == null || value.isBlank();
	}
	
	// 댓글 권한 검사
	public boolean isCommentOwner(CommentEditRequestDTO dto) {
		return commentDao.existsCommentOwner(dto);
	}
	
}
