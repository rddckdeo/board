package board.controller;

import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import board.dto.ApiResponse;
import board.dto.CommentEditRequestDTO;
import board.dto.CommentRequestDTO;
import board.dto.CommentResponseDTO;
import board.dto.LoginResponseDTO;
import board.exception.BoardNotFoundException;
import board.exception.CommentNotFoundException;
import board.exception.InvalidInputException;
import board.exception.NoPermissionException;
import board.exception.NoUserException;
import board.service.CommentService;

@Controller
@RequestMapping("/comment")
public class CommentController {
	
	@Autowired
	CommentService commentService;
	
	// 댓글 조회
	@GetMapping("/list")
	@ResponseBody
	public ApiResponse<List<CommentResponseDTO>> getCommentList(@RequestParam("boardId") Long boardId){
		List<CommentResponseDTO> list = commentService.getCommentList(boardId);
		return new ApiResponse<>("SUCCESS", "ok", list);
	}
	
	@PostMapping("/write")
	@ResponseBody
	public ApiResponse<Void> postComment(@RequestBody CommentRequestDTO dto , HttpSession session){
		// 세션 정보 불러오기
		LoginResponseDTO loginUser = (LoginResponseDTO)session.getAttribute("loginUser");
		dto.setUserId(loginUser.getUserId());
		dto.setWriter(loginUser.getName());
		try {
			boolean result = commentService.postComment(dto);
			if(result) {
				return new ApiResponse<>("SUCCESS","게시글 작성이 완료되었습니다.", null);
			}
		// 사용자 존재 확인
		}catch(NoUserException e) {
			return new ApiResponse<>("FALSE", e.getMessage(), null);
		// 필수값 기제 확인
		}catch(InvalidInputException e) {
			return new ApiResponse<>("FALSE", e.getMessage(), null);
		// 게시글 존재 여부 확인
		}catch(BoardNotFoundException e) {	
			return new ApiResponse<>("FALSE", e.getMessage(), null);
		}catch(Exception e) {
			e.printStackTrace();
		}
		return new ApiResponse<>("FALSE","서버에 오류가 발생하였습니다.", null);
	}
	
	@PostMapping("/edit")
	@ResponseBody
	public ApiResponse<Void> editComment(@RequestBody CommentEditRequestDTO dto, HttpSession session){
		LoginResponseDTO loginUser = (LoginResponseDTO)session.getAttribute("loginUser");
		dto.setUserId(loginUser.getUserId());
		try {
			// 댓글 수정 요청
			boolean result = commentService.editComment(dto);
			if(result) {
				return new ApiResponse<>("SUCCESS", "댓글 수정이 완료되었습니다.", null);
			}
		// 사용자 존재 여부 확인
		}catch(NoUserException e) {
			return new ApiResponse<>("FAILSE", e.getMessage(), null);
		// 게시글 존재 여부 확인
		}catch(BoardNotFoundException e) {
			return new ApiResponse<>("FAILSE", e.getMessage(), null);
		// 댓글 존재 여부 확인
		}catch(CommentNotFoundException e) {
			return new ApiResponse<>("FAILSE", e.getMessage(), null);
		// 사용자 댓글 권한 확인
		}catch(NoPermissionException e) {
			return new ApiResponse<>("FAILSE", e.getMessage(), null);
		// 필수값 기제 확인
		}catch(InvalidInputException e) {
			return new ApiResponse<>("FALSE", e.getMessage(), null);
		}catch(Exception e) {
			e.printStackTrace();
		}
		return new ApiResponse<>("FAILSE", "서버에 오류가 발생하였습니다.", null);
		
	}
	
	@PostMapping("/delete")
	@ResponseBody
	public ApiResponse<Void> deleteComment(@RequestBody CommentEditRequestDTO dto, HttpSession session){
		LoginResponseDTO loginUser = (LoginResponseDTO)session.getAttribute("loginUser");
		dto.setUserId(loginUser.getUserId());
		try {
			// 댓글 삭제 요청
			boolean result = commentService.deleteComment(dto);
			if(result) {
				return new ApiResponse<>("SUCCESS", "댓글 삭제가 완료되었습니다.", null);
			}
		// 사용자 존재 여부 확인
		}catch(NoUserException e) {
			return new ApiResponse<>("FAILSE", e.getMessage(), null);
		// 게시글 존재 여부 확인
		}catch(BoardNotFoundException e) {
			return new ApiResponse<>("FAILSE", e.getMessage(), null);
		// 댓글 존재 여부 확인
		}catch(CommentNotFoundException e) {
			return new ApiResponse<>("FAILSE", e.getMessage(), null);
		// 사용자 댓글 권한 확인
		}catch(NoPermissionException e) {
			return new ApiResponse<>("FAILSE", e.getMessage(), null);
		}catch(Exception e) {
			e.printStackTrace();
		}
		return new ApiResponse<>("FAILSE", "서버에 오류가 발생하였습니다.", null);
	}
}