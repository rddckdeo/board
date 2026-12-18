package board.service.impl;

import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import board.dao.BoardDAO;
import board.dto.BoardDetailResponseDTO;
import board.dto.BoardEditRequestDTO;
import board.dto.BoardRequestDTO;
import board.dto.BoardResponseDTO;
import board.dto.BoardSearchDTO;
import board.dto.LoginResponseDTO;
import board.exception.BoardNotFoundException;
import board.exception.InvalidInputException;
import board.exception.NoPermissionException;
import board.exception.NoUserException;
import board.service.BoardService;
import board.service.UserService;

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
	// 게시판 수정 조회
	public BoardDetailResponseDTO getEdit(Long boardId, LoginResponseDTO loginUser){
		// 상세 게시글 조회 요청 
		BoardDetailResponseDTO data = boardDao.selectDetail(boardId);
		// 없는 게시글
		if(data == null) {
			throw new BoardNotFoundException("존재하지 않는 게시글입니다.");
		}
		// 사용자 정보 비일치
		if(!loginUser.getUserId().equals(data.getUserId())) {
			throw new NoPermissionException("본인이 작성한 글만 수정할 수 있습니다.");
		}
		return data;
	}
	// 게시판 상세 조회
	public BoardDetailResponseDTO getDetail(Long boardId, LoginResponseDTO loginUser, Set<Long> viewedBoards){
		// 게시글 조회
		BoardDetailResponseDTO data = boardDao.selectDetail(boardId);
		// 없는 게시글 조회
		if(data == null) {
			throw new BoardNotFoundException("존재하지 않는 게시글입니다.");
		}
		// 작성자 본인인지 확인 (비로그인이면 false)
	    boolean isAuthor = loginUser != null
	                    && loginUser.getUserId().equals(data.getUserId());

	    // 이 세션에서 처음 보는 글이고, 작성자가 아니면 조회수 증가
	    if (!viewedBoards.contains(boardId) && !isAuthor) {
	        boardDao.updateView(boardId);          // DB 조회수 +1
	        viewedBoards.add(boardId);             // 본 글로 기록 (세션의 Set이 바로 바뀜)
	        data.setView(data.getView() + 1);      // 화면 표시용 숫자도 +1
	    }

		return data;
	}
	// 게시판 생성
	public boolean createBoard(BoardRequestDTO board) {
		// 게시글 필수값 확인
		if(isEmpty(board.getTitle()) || isEmpty(board.getContent())) {
			throw new InvalidInputException("제목 및 내용을 기입해주세요");
		}
		// 사용자 확인
		if(!userService.checkUser(board.getUserId())) {
			throw new NoUserException("존재하지 않는 사용자입니다.");
		}
		// 게시글 생성 요청
		int result = boardDao.insertBoard(board);
		// 게시글 생성 성공
		if(result > 0) {
			return true;
		}
		// 게시글 생성 실패
		return false;
	}
	
	// 게시판 수정
	public boolean updateBoard(BoardEditRequestDTO board) {
		// 게시글 필수값 확인
		if(isEmpty(board.getTitle()) || isEmpty(board.getContent())) {
			throw new InvalidInputException("제목 및 내용을 기입해주세요");
		}
		// 사용자 존재 여부 확인
		if(!userService.checkUser(board.getUserId())) {
			throw new NoUserException("존재하지 않는 사용자입니다.");
		}
		// 사용자 권한 확인
		if(!isBoardOwner(board)) {
			throw new NoPermissionException("권한이 없는 사용자입니다.");
		}
		// 게시글 일치 여부 확인
		if(!checkBoard(board.getBoardId())) {
			throw new BoardNotFoundException("존재하지 않는 게시글입니다.");
		}
		// 게시글 수정 요청
		int result = boardDao.updateBoard(board);
		if(result <= 0 ) {
			return false;
		}
		// 게시글 수정 완료
		return true;
	}
	
	// 게시판 삭제
	public boolean deleteBoard(Long boardId, Long userId) {
		System.out.println(userId);
		// 사용자 일치 여부 확인
		if(!userService.checkUser(userId)) {
			throw new NoUserException("존재하지 않는 사용자입니다.");
		}
		// 게시글 일치 여부 확인
		if(!checkBoard(boardId)) {
			throw new BoardNotFoundException("존재하지 않는 게시글입니다.");
		}
		// 사용자 권한 확인
		BoardEditRequestDTO board = new BoardEditRequestDTO();
		board.setBoardId(boardId);
		board.setUserId(userId);
		if(!isBoardOwner(board)) {
			throw new NoPermissionException("권한이 없는 사용자입니다.");
		}
		// 게시글 수정 요청
		int result = boardDao.deleteBoard(boardId);
		if(result <= 0 ) {
			return false;
		}
		// 게시글 수정 완료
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
		// 전체 페이지 수
		return boardDao.selectCountTotalPage(search);
	}
	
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
