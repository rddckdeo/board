package app.board.service.impl;

import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import app.board.dao.BoardDAO;
import app.board.dto.BoardDetailResponseDTO;
import app.board.dto.BoardEditRequestDTO;
import app.board.dto.BoardRequestDTO;
import app.board.dto.BoardResponseDTO;
import app.board.dto.BoardSearchDTO;
import app.board.service.BoardService;
import app.common.exception.BoardNotFoundException;
import app.common.exception.InvalidInputException;
import app.common.exception.NoPermissionException;
import app.common.exception.NoUserException;
import app.user.dto.LoginResponseDTO;
import app.user.service.UserService;

@Service
public class BoardServiceImpl implements BoardService{
	
	@Autowired
	BoardDAO boardDao;
	@Autowired
	UserService userService;
	
	// 게시판 전체 조회
	public List<BoardResponseDTO> getList(BoardSearchDTO search){
		return boardDao.selectList(search);
	}
	public BoardDetailResponseDTO getEdit(Long boardId, LoginResponseDTO loginUser){
		BoardDetailResponseDTO data = boardDao.selectDetail(boardId);
		if(data == null) {
			throw new BoardNotFoundException("존재하지 않는 게시글입니다.");
		}
		if(!loginUser.getUserId().equals(data.getUserId())) {
			throw new NoPermissionException("본인이 작성한 글만 수정할 수 있습니다.");
		}
		return data;
	}
	
	// 게시판 상세 조회
	public BoardDetailResponseDTO getDetail(Long boardId, LoginResponseDTO loginUser, Set<Long> viewedBoards){
		BoardDetailResponseDTO data = boardDao.selectDetail(boardId);
		if(data == null) {
			throw new BoardNotFoundException("존재하지 않는 게시글입니다.");
		}
	    boolean isAuthor = loginUser != null
	                    && loginUser.getUserId().equals(data.getUserId());
	    // 조회수 로직
	    if (!viewedBoards.contains(boardId) && !isAuthor) {
	        boardDao.updateView(boardId);          
	        viewedBoards.add(boardId);             
	        data.setView(data.getView() + 1);
	    }
		return data;
	}
	
	// 게시판 생성
	public boolean createBoard(BoardRequestDTO board) {
		if(isEmpty(board.getTitle()) || isEmpty(board.getContent())) {
			throw new InvalidInputException("제목 및 내용을 기입해주세요");
		}
		if(!userService.checkUser(board.getUserId())) {
			throw new NoUserException("존재하지 않는 사용자입니다.");
		}
		int result = boardDao.insertBoard(board);
		if(result > 0) {
			return true;
		}
		return false;
	}
	
	// 게시판 수정
	public boolean updateBoard(BoardEditRequestDTO board) {
		if(isEmpty(board.getTitle()) || isEmpty(board.getContent())) {
			throw new InvalidInputException("제목 및 내용을 기입해주세요");
		}
		if(!userService.checkUser(board.getUserId())) {
			throw new NoUserException("존재하지 않는 사용자입니다.");
		}
		if(!isBoardOwner(board)) {
			throw new NoPermissionException("권한이 없는 사용자입니다.");
		}
		if(!checkBoard(board.getBoardId())) {
			throw new BoardNotFoundException("존재하지 않는 게시글입니다.");
		}
		int result = boardDao.updateBoard(board);
		if(result <= 0 ) {
			return false;
		}
		return true;
	}
	
	// 게시판 삭제
	public boolean deleteBoard(Long boardId, Long userId) {
		if(!userService.checkUser(userId)) {
			throw new NoUserException("존재하지 않는 사용자입니다.");
		}
		if(!checkBoard(boardId)) {
			throw new BoardNotFoundException("존재하지 않는 게시글입니다.");
		}
		BoardEditRequestDTO board = new BoardEditRequestDTO();
		board.setBoardId(boardId);
		board.setUserId(userId);
		if(!isBoardOwner(board)) {
			throw new NoPermissionException("권한이 없는 사용자입니다.");
		}
		int result = boardDao.deleteBoard(boardId);
		if(result <= 0 ) {
			return false;
		}
		return true;
	}
	
	// 전체 페이지 계산
	public int getTotalPage(BoardSearchDTO search) {
		// 전체 페이지 수
		int totalCount = getTotalBoard(search);
		// (전체 페이지 수 + 사이즈(10) - 1) / 사이즈(10)
		int totalPage = (totalCount + search.getSize() - 1) / search.getSize();
		// 두 값중 더 큰값을 반환 [최소 1페이지]
		return Math.max(totalPage, 1);
	}
	
	// 전체 글 개수 조회
	public int getTotalBoard(BoardSearchDTO search) {
		return boardDao.selectCountTotalPage(search);
	}
	
	/* ============
	 * 유효성 검사 메서드
	============ */
	
	// 게시판 검사
	public boolean checkBoard(Long boardId) {
		boolean result = boardDao.selectBoard(boardId);
		if(result) {
			return true;
		}
		return false;
	}
	
	// 게시판 권한 검사
	public boolean isBoardOwner(BoardEditRequestDTO board) {
		return boardDao.existsBoardOwner(board);
	}
	
	// 비어있는 값 검증
	private boolean isEmpty(String value) {
		return value == null || value.isBlank();
	}
	
}
