package board.service;

import java.util.List;

import board.dto.BoardDetailResponseDTO;
import board.dto.BoardEditRequestDTO;
import board.dto.BoardRequestDTO;
import board.dto.BoardResponseDTO;
import board.dto.BoardSearchDTO;
import board.dto.CommentResponseDTO;
import board.dto.LoginResponseDTO;

public interface BoardService {
	
	// 게시판 전체 조회
	public List<BoardResponseDTO> getList(BoardSearchDTO search);
	// 게시판 수정 조회
	public BoardDetailResponseDTO getEdit(Long boardId, LoginResponseDTO loginUser);
	// 게시판 상세 조회
	public BoardDetailResponseDTO getDetail(Long boardId); 
	
	// 게시판 생성
	public boolean createBoard(BoardRequestDTO board); 
	// 게시판 수정
	public int updateBoard(BoardEditRequestDTO board, LoginResponseDTO loginUser);
	// 게시판 삭제
	public int deleteBoard(Long boardId, LoginResponseDTO loginUser);
	
	// 댓글 조회
	public List<CommentResponseDTO> getComment(Long boardId);
	
	// 전체 페이지 조회
	public int getTotalPage(BoardSearchDTO search);
	
	
}
