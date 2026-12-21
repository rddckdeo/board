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
		LoginResponseDTO loginUser = (LoginResponseDTO)session.getAttribute("loginUser");
		dto.setUserId(loginUser.getUserId());
		dto.setWriter(loginUser.getName());
		try {
			boolean result = commentService.postComment(dto);
			if(result) {
				return new ApiResponse<>("SUCCESS","게시글 작성이 완료되었습니다.", null);
			}
		}catch(NoUserException e) {
			return new ApiResponse<>("FALSE", e.getMessage(), null);
		}catch(InvalidInputException e) {
			return new ApiResponse<>("FALSE", e.getMessage(), null);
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
			boolean result = commentService.editComment(dto);
			if(result) {
				return new ApiResponse<>("SUCCESS", "댓글 수정이 완료되었습니다.", null);
			}
		}catch(NoUserException e) {
			return new ApiResponse<>("FAILSE", e.getMessage(), null);
		}catch(BoardNotFoundException e) {
			return new ApiResponse<>("FAILSE", e.getMessage(), null);
		}catch(CommentNotFoundException e) {
			return new ApiResponse<>("FAILSE", e.getMessage(), null);
		}catch(NoPermissionException e) {
			return new ApiResponse<>("FAILSE", e.getMessage(), null);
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
			boolean result = commentService.deleteComment(dto);
			if(result) {
				return new ApiResponse<>("SUCCESS", "댓글 삭제가 완료되었습니다.", null);
			}
		}catch(NoUserException e) {
			return new ApiResponse<>("FAILSE", e.getMessage(), null);
		}catch(BoardNotFoundException e) {
			return new ApiResponse<>("FAILSE", e.getMessage(), null);
		}catch(CommentNotFoundException e) {
			return new ApiResponse<>("FAILSE", e.getMessage(), null);
		}catch(NoPermissionException e) {
			return new ApiResponse<>("FAILSE", e.getMessage(), null);
		}catch(Exception e) {
			e.printStackTrace();
		}
		return new ApiResponse<>("FAILSE", "서버에 오류가 발생하였습니다.", null);
	}
}