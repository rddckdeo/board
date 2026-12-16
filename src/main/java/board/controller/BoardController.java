package board.controller;

import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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

@Controller
@RequestMapping("/board")
public class BoardController {
	
	@Autowired
	BoardService boardService;
	
	/* ===============
		화면 이동
	=============== */
	@GetMapping("/list")
	public String getList(Model model, BoardSearchDTO search) {
		// 게시글 조회 요청
		List<BoardResponseDTO> list = boardService.getList(search);
		model.addAttribute("boardList", list);
		model.addAttribute("totalPage", boardService.getTotalPage(search));
		return "board/list";
	}
	// 게시판 수정 이동
	@GetMapping("/edit")
	public String getEdit(@RequestParam("boardId") Long boardId, Model model, HttpSession session, RedirectAttributes redirect) {
		// 세션 정보 확인
		LoginResponseDTO loginUser = (LoginResponseDTO)session.getAttribute("loginUser");
		try{
			BoardDetailResponseDTO data = boardService.getEdit(boardId, loginUser);
			model.addAttribute("board", data);
			// 수정 화면 이동
			return "board/edit";
		}catch(NoPermissionException e) {
			redirect.addFlashAttribute("errorMsg", e.getMessage());
			return "redirect:/board/detail?boardId=" + boardId;
		}catch(BoardNotFoundException e) {
			redirect.addFlashAttribute("errorMsg", e.getMessage());
			return "redirect:/board/list";
		}
		catch(Exception e) {
			e.printStackTrace();
			redirect.addFlashAttribute("errorMsg", "서버에 오류가 발생하였습니다.");
			return "redirect:/board/list";
		}
	}
	
	@GetMapping("/detail")
	public String getDetail(@RequestParam("boardId") Long boardId, Model model, RedirectAttributes redirect) {
		try {
			// 상세 게시글 조회 요청
			BoardDetailResponseDTO data = boardService.getDetail(boardId);
			// 상세 게시글 댓글 조회 요청
			List<CommentResponseDTO> comment = boardService.getComment(boardId);
			// 데이터 jsp 전달
			model.addAttribute("board", data);
			model.addAttribute("commentList", comment);
			return "board/detail";
		}catch(BoardNotFoundException e) {
			redirect.addFlashAttribute("errorMsg", e.getMessage());
			return "redirect:/board/list";
		}
		catch(Exception e) {
			e.printStackTrace();
			redirect.addFlashAttribute("errorMsg", "서버에 오류가 발생하였습니다.");
			return "redirect:/board/list";
		}
	}
	
	@GetMapping("/write")
	public String getWrite() {
		return "board/write";
	}
	
	/* ================
	 * 수정 및 생성 메서드
	================ */
	// 게시판 생성 메서드
	@PostMapping("/write")
	public String createBoard(BoardRequestDTO board, HttpSession session) {
		// 세션 정보 추출
		LoginResponseDTO loginUser = (LoginResponseDTO)session.getAttribute("loginUser");
		board.setUserId(loginUser.getUserId());
		board.setWriter(loginUser.getName());
		// 성공
		if(boardService.createBoard(board)) {
			return "redirect:/board/list";
		}
		// 실패
		return "/board/write";
	}
	// 게시판 수정 메서드
	@PostMapping("/edit")
	public String updateBoard(BoardEditRequestDTO board, HttpSession session, RedirectAttributes redirect) {
		// 세션 정보 추출
		LoginResponseDTO loginUser = (LoginResponseDTO)session.getAttribute("loginUser");
		board.setUserId(loginUser.getUserId());
		// 게시글 작성 성공 여부
		int result = boardService.updateBoard(board, loginUser);
		
		switch(result) {
			case 1:		// 수정 성공
				return "redirect:/board/list";
			case 2:		// 게시글이 존재하지 않을 때
				redirect.addFlashAttribute("errorMsg","게시글이 존재하지 않습니다.");
				return "redirect:/board/list";
			case 3:		// 작성자 정보가 일치하지 않을 때
				redirect.addFlashAttribute("errorMsg","작성자 정보가 일치하지 않습니다.");
				return "redirect:/board/detail?boardId=" + board.getBoardId();
			case 4:		// 게시글 수정에 실패했을 경우
				redirect.addFlashAttribute("errorMsg","게시글 수정에 실패하였습니다.");
				return "redirect:/board/detail?boardId=" + board.getBoardId();
		}
		return "redirect:/board/detail?boardId=" + board.getBoardId();
	}
	
	// 게시판 삭제 메서드
	@PostMapping("/delete")
	public String deleteBoard(@RequestParam("boardId") Long boardId, HttpSession session, RedirectAttributes redirect) {
		// 세션 정보 추출
		LoginResponseDTO loginUser = (LoginResponseDTO)session.getAttribute("loginUser");
		
		int result = boardService.deleteBoard(boardId, loginUser);
		
		switch(result) {
			case 1:		// 수정 성공
				return "redirect:/board/list";
			case 2:		// 게시글이 존재하지 않을 때
				redirect.addFlashAttribute("errorMsg","게시글이 존재하지 않습니다.");
				return "redirect:/board/list";
			case 3:		// 작성자 정보가 일치하지 않을 때
				redirect.addFlashAttribute("errorMsg","작성자 정보가 일치하지 않습니다.");
				return "redirect:/board/detail?boardId=" + boardId;
			case 4:		// 게시글 수정에 실패했을 경우
				redirect.addFlashAttribute("errorMsg","게시글 수정에 실패하였습니다.");
				return "redirect:/board/detail?boardId=" + boardId;
		}
		return "redirect:/board/detail?boardId=" + boardId;
	}
	
	
	
	
	
}
