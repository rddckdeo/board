package board.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import board.dao.CommentDAO;
import board.dto.CommentEditRequestDTO;
import board.dto.CommentRequestDTO;
import board.dto.CommentResponseDTO;
import board.exception.BoardNotFoundException;
import board.exception.CommentNotFoundException;
import board.exception.InvalidInputException;
import board.exception.NoPermissionException;
import board.exception.NoUserException;
import board.service.BoardService;
import board.service.CommentService;
import board.service.UserService;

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
		return commentDao.selectCommentList(boardId);
	}
	// 댓글 생성
	public boolean postComment(CommentRequestDTO dto) {
		// 사용자 확인
		if(!userService.checkUser(dto.getUserId())) {
			throw new NoUserException("존재하지 않는 사용자입니다.");
		}
		// 필수값 확인
		if(isEmpty(dto.getContent())) {
			throw new InvalidInputException("내용을 작성해주세요");
		}
		// 게시글 존재 여부 확인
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
		// 사용자 존재 확인
		if(!userService.checkUser(dto.getUserId())) {
			throw new NoUserException("존재하지 않는 사용자입니다.");
		}
		// 필수값 확인
		if(isEmpty(dto.getContent())) {
			throw new InvalidInputException("내용을 작성해주세요");
		}
		// 게시글 존재 여부 확인
		if(!boardService.checkBoard(dto.getBoardId())) {
			throw new BoardNotFoundException("존재하지 않는 게시글입니다.");
		}
		// 댓글 존재 여부 검사
		if(!checkComment(dto.getCommentId())) {
			throw new CommentNotFoundException("존재하지 않는 댓글입니다.");
		}
		// 사용자 권한 확인
		if(!isCommentOwner(dto)) {
			throw new NoPermissionException("사용자 권한이 없습니다.");
		}
		// 게시글 수정 요청
		int result = commentDao.updateComment(dto);
		if(result <= 0) {
			return false;
		}
		return true;
	}
	// 댓글 삭제
	public boolean deleteComment(CommentEditRequestDTO dto) {
		// 사용자 일치 여부 확인
		if(!userService.checkUser(dto.getUserId())) {
			throw new NoUserException("존재하지 않는 사용자입니다.");
		}
		// 게시글 존재 여부 확인
		if(!boardService.checkBoard(dto.getBoardId())) {
			throw new BoardNotFoundException("존재하지 않는 게시글입니다.");
		}
		// 댓글 존재 여부 확인
		if(!checkComment(dto.getCommentId())) {
			throw new CommentNotFoundException("존재하지 않는 댓글입니다.");
		}
		// 사용자 권한 확인
		if(!isCommentOwner(dto)) {
			throw new NoPermissionException("사용자 권한이 없습니다.");
		}
		// 게시글 수정 요청
		int result = commentDao.deleteComment(dto);
		if(result <= 0) {
			return false;
		}
		return true;
	}
	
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
