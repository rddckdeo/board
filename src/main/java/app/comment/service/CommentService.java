package app.comment.service;

import java.util.List;

import app.comment.dto.CommentEditRequestDTO;
import app.comment.dto.CommentRequestDTO;
import app.comment.dto.CommentResponseDTO;

public interface CommentService {
	
	// 댓글 조회
	public List<CommentResponseDTO> getCommentList(Long boardId);
	// 댓글 생성
	public boolean postComment(CommentRequestDTO dto);
	// 댓글 수정
	public boolean editComment(CommentEditRequestDTO dto);
	// 댓글 삭제
	public boolean deleteComment(CommentEditRequestDTO dto);
	// 댓글 검사
	public boolean checkComment(Long commentId);
	// 댓글 권한 검사
	public boolean isCommentOwner(CommentEditRequestDTO dto);

}
