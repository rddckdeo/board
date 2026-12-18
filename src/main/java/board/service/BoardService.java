package board.service;

import java.util.List;
import java.util.Set;

import board.dto.BoardDetailResponseDTO;
import board.dto.BoardEditRequestDTO;
import board.dto.BoardRequestDTO;
import board.dto.BoardResponseDTO;
import board.dto.BoardSearchDTO;
import board.dto.LoginResponseDTO;

public interface BoardService {
	
	// 게시판 전체 조회
	public List<BoardResponseDTO> getList(BoardSearchDTO search);
	// 게시판 수정 조회
	public BoardDetailResponseDTO getEdit(Long boardId, LoginResponseDTO loginUser);
	// 게시판 상세 조회
	public BoardDetailResponseDTO getDetail(Long boardId, LoginResponseDTO loginUser, Set<Long> viewedBoards); 
	
	// 게시판 생성
	public boolean createBoard(BoardRequestDTO board); 
	// 게시판 수정
	public boolean updateBoard(BoardEditRequestDTO board);
	// 게시판 삭제
	public boolean deleteBoard(Long boardId, Long userId);
	
	// 전체 페이지 조회
	public int getTotalPage(BoardSearchDTO search);
	// 전체 게시글 조회
	public int getTotalBoard(BoardSearchDTO search);
	
	// 게시판 검사
	public boolean checkBoard(Long boardId);
	// 게시판 권한 검사
	public boolean isBoardOwner(BoardEditRequestDTO board);
	
	
}
