package board.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import board.dao.BoardDAO;
import board.dto.BoardDetailResponseDTO;
import board.dto.BoardEditRequestDTO;
import board.dto.BoardRequestDTO;
import board.dto.BoardResponseDTO;
import board.dto.BoardSearchDTO;
import board.dto.CommentResponseDTO;
import board.dto.LoginResponseDTO;
import board.exception.BoardNotFoundException;
import board.exception.NoPermissionException;
import board.service.BoardService;

@Service
public class BoardServiceImpl implements BoardService{
	
	@Autowired
	BoardDAO boardDao;
	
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
	public BoardDetailResponseDTO getDetail(Long boardId){
		BoardDetailResponseDTO data = boardDao.selectDetail(boardId);
		// 없는 게시글 조회		
		if(data == null) {
			throw new BoardNotFoundException("존재하지 않는 게시글입니다.");
		}
		return data;
	}
	// 게시판 댓글 조회
	public List<CommentResponseDTO> getComment(Long boardId) {
		return boardDao.selectComment(boardId);
	}
	
	// 게시판 생성
	public boolean createBoard(BoardRequestDTO board) {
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
	public int updateBoard(BoardEditRequestDTO board, LoginResponseDTO loginUser) {
		BoardDetailResponseDTO data = getDetail(board.getBoardId());
		
		// 게시글 조회 여부
		if(data == null) {
			return 2;
		}
		// 작성자 일치 확인 : Session 작성자와 DB 작성자의 일치 여부 확인
		if(!loginUser.getUserId().equals(data.getUserId())) {
			return 3;
		}
		// 게시글 수정 요청
		int result = boardDao.updateBoard(board);
		if(result <= 0) {
			return 4;
		}
		// 게시글 수정 완료
		return 1;
	}
	
	// 게시판 삭제
	public int deleteBoard(Long boardId, LoginResponseDTO loginUser) {
		// 사용자 정보 확인
		BoardDetailResponseDTO data = getDetail(boardId);

		// 게시글이 존재하지 않을 경우
		if(data == null) {
			return 2;
		}
		// 작성자 정보가 일치하지 않을 경우
		if(!loginUser.getUserId().equals(data.getUserId())) {
			return 3;
		}
		// 삭제 요청
		int result = boardDao.deleteBoard(boardId);
		// 삭제 요청에 실패했을 경우
		if(result <= 0) {
			return 4;
		}
		// 삭제 성공
		return 1;
	}
	
	// 전체 페이지 계산
	public int getTotalPage(BoardSearchDTO search) {
		// 전체 페이지 수
		int totalCount = boardDao.selectCountTotalPage();
		// (전체 페이지 수 + 사이즈(10) - 1) / 사이즈(10)
		int totalPage = (totalCount + search.getSize() - 1) / search.getSize();
		// 두 값중 더 큰값을 반환 [최소 1페이지]
		return Math.max(totalPage, 1);
	}
	
	
	
	
}
