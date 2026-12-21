package app.board.controller;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
		List<BoardResponseDTO> list = boardService.getList(search);
		model.addAttribute("boardList", list);
		model.addAttribute("totalPage", boardService.getTotalPage(search));
		model.addAttribute("totalBoard", boardService.getTotalBoard(search));
		return "board/list";
	}
	
	@GetMapping("/edit")
	public String getEdit(@RequestParam("boardId") Long boardId, Model model, HttpSession session, RedirectAttributes redirect) {
		LoginResponseDTO loginUser = (LoginResponseDTO)session.getAttribute("loginUser");
		try{
			BoardDetailResponseDTO data = boardService.getEdit(boardId, loginUser);
			model.addAttribute("board", data);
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
	public String getDetail(@RequestParam("boardId") Long boardId, Model model, RedirectAttributes redirect, HttpSession session) {
		Set<Long> viewedBoards = (Set<Long>) session.getAttribute("viewedBoards");
		if (viewedBoards == null) {
		    viewedBoards = new HashSet<>();
		    session.setAttribute("viewedBoards", viewedBoards);
		}
		LoginResponseDTO loginUser = (LoginResponseDTO) session.getAttribute("loginUser");
		try {
			BoardDetailResponseDTO data = boardService.getDetail(boardId, loginUser, viewedBoards);
			model.addAttribute("board", data);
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
	@PostMapping("/write")
	public String createBoard(BoardRequestDTO board, HttpSession session) {
		LoginResponseDTO loginUser = (LoginResponseDTO)session.getAttribute("loginUser");
		board.setUserId(loginUser.getUserId());
		board.setWriter(loginUser.getName());
		try {
			if(boardService.createBoard(board)) {
				return "redirect:/board/list";
			}
		}catch(NoUserException e) {
			return "/board/write";
		}catch(InvalidInputException e) {
			return "/board/write";
		}catch(Exception e) {
			e.printStackTrace();
		}
		return "/board/write";
	}
	
	@PostMapping("/edit")
	public String updateBoard(BoardEditRequestDTO board, HttpSession session, RedirectAttributes redirect) {
		LoginResponseDTO loginUser = (LoginResponseDTO)session.getAttribute("loginUser");
		board.setUserId(loginUser.getUserId());
		try {
			boolean result = boardService.updateBoard(board);
			if(result) {
				return "redirect:/board/list";
			}
		}catch(NoUserException e) {
			redirect.addFlashAttribute("errorMsg","작성자 정보가 일치하지 않습니다.");
			return "redirect:/board/detail?boardId=" + board.getBoardId();
		}catch(BoardNotFoundException e) {
			redirect.addFlashAttribute("errorMsg","게시글이 존재하지 않습니다.");
			return "redirect:/board/list";
		}catch(NoPermissionException e) {
			redirect.addFlashAttribute("errorMsg", e.getMessage());
			return "redirect:/board/detail?boardId=" + board.getBoardId();
		}catch(InvalidInputException e) {
			redirect.addFlashAttribute("errorMsg", e.getMessage());
			return "redirect:/board/detail?boardId=" + board.getBoardId();
		}catch(Exception e) {
			e.printStackTrace();
		}
		redirect.addFlashAttribute("errorMsg","게시글 수정에 실패하였습니다.");
		return "redirect:/board/detail?boardId=" + board.getBoardId();
	}
	
	@PostMapping("/delete")
	public String deleteBoard(@RequestParam("boardId") Long boardId, HttpSession session, RedirectAttributes redirect) {
		LoginResponseDTO loginUser = (LoginResponseDTO)session.getAttribute("loginUser");
		try {
			boolean result = boardService.deleteBoard(boardId, loginUser.getUserId());
			if(result) {
				return "redirect:/board/list";
			}
		}catch(NoUserException e) {
			redirect.addFlashAttribute("errorMsg", e.getMessage());
			return "redirect:/board/detail?boardId=" + boardId;
		}catch(BoardNotFoundException e) {
			redirect.addFlashAttribute("errorMsg", e.getMessage());
			return "redirect:/board/list";
		}catch(NoPermissionException e) {
			redirect.addFlashAttribute("errorMsg", e.getMessage());
			return "redirect:/board/detail?boardId=" + boardId;
		}catch(Exception e) {
			e.printStackTrace();
		}
		redirect.addFlashAttribute("errorMsg","게시글 삭제에 실패하였습니다.");
		return "redirect:/board/detail?boardId=" + boardId;
	}
	
	
	
	
	
}
