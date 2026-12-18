package board.controller;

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
		model.addAttribute("totalBoard", boardService.getTotalBoard(search));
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
	public String getDetail(@RequestParam("boardId") Long boardId, Model model, RedirectAttributes redirect, HttpSession session) {
		// 세션에서 "이미 본 게시글 번호 목록"을 꺼낸다.
		Set<Long> viewedBoards = (Set<Long>) session.getAttribute("viewedBoards");
		// 처음 상세 페이지를 열어서 목록이 없다면 빈목록을 새로 만든다.
		if (viewedBoards == null) {
		    viewedBoards = new HashSet<>();
		    // session에 조회수 목록 세션 저장
		    session.setAttribute("viewedBoards", viewedBoards);
		}
		// 로그인한 사용자 정보를 꺼낸다 (비로그인이면 null → 작성자 확인 전에 null 체크 필요)
		LoginResponseDTO loginUser = (LoginResponseDTO) session.getAttribute("loginUser");
		try {
			// 상세 게시글 조회 요청
			BoardDetailResponseDTO data = boardService.getDetail(boardId, loginUser, viewedBoards);
			// 데이터 jsp 전달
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
	// 게시판 생성 메서드
	@PostMapping("/write")
	public String createBoard(BoardRequestDTO board, HttpSession session) {
		// 세션 정보 추출
		LoginResponseDTO loginUser = (LoginResponseDTO)session.getAttribute("loginUser");
		board.setUserId(loginUser.getUserId());
		board.setWriter(loginUser.getName());
		try {
			// 성공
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
		// 실패
		return "/board/write";
	}
	
	// 게시판 수정 메서드
	@PostMapping("/edit")
	public String updateBoard(BoardEditRequestDTO board, HttpSession session, RedirectAttributes redirect) {
		// 세션 정보 추출
		LoginResponseDTO loginUser = (LoginResponseDTO)session.getAttribute("loginUser");
		board.setUserId(loginUser.getUserId());
		try {
			// 게시글 작성 성공
			boolean result = boardService.updateBoard(board);
			if(result) {
				return "redirect:/board/list";
			}
		}catch(NoUserException e) {
			// 사용자가 일치하지 않을 경우
			redirect.addFlashAttribute("errorMsg","작성자 정보가 일치하지 않습니다.");
			return "redirect:/board/detail?boardId=" + board.getBoardId();
		}catch(BoardNotFoundException e) {
			// 게시글이 존재하지 않을 경우
			redirect.addFlashAttribute("errorMsg","게시글이 존재하지 않습니다.");
			return "redirect:/board/list";
		}catch(NoPermissionException e) {
			redirect.addFlashAttribute("errorMsg", e.getMessage());
			return "redirect:/board/detail?boardId=" + board.getBoardId();
		}catch(InvalidInputException e) {
			redirect.addFlashAttribute("errorMsg", e.getMessage());
			return "redirect:/board/detail?boardId=" + board.getBoardId();
		}catch(Exception e) {
			// 이외 예외 처리
			e.printStackTrace();
		}
		// 게시글 수정 실패
		redirect.addFlashAttribute("errorMsg","게시글 수정에 실패하였습니다.");
		return "redirect:/board/detail?boardId=" + board.getBoardId();
	}
	
	// 게시판 삭제 메서드
	@PostMapping("/delete")
	public String deleteBoard(@RequestParam("boardId") Long boardId, HttpSession session, RedirectAttributes redirect) {
		// 세션 정보 추출
		LoginResponseDTO loginUser = (LoginResponseDTO)session.getAttribute("loginUser");
		try {
			// 게시판 삭제 요청
			boolean result = boardService.deleteBoard(boardId, loginUser.getUserId());
			if(result) {
				return "redirect:/board/list";
			}
		}catch(NoUserException e) {
			// 사용자가 존재하지 않을 경우
			redirect.addFlashAttribute("errorMsg", e.getMessage());
			return "redirect:/board/detail?boardId=" + boardId;
		}catch(BoardNotFoundException e) {
			// 게시글이 존재하지 않을 경우
			redirect.addFlashAttribute("errorMsg", e.getMessage());
			return "redirect:/board/list";
		}catch(NoPermissionException e) {
			// 사용자 권한이 없을 경우
			redirect.addFlashAttribute("errorMsg", e.getMessage());
			return "redirect:/board/detail?boardId=" + boardId;
		}catch(Exception e) {
			// 이외 예외 처리
			e.printStackTrace();
		}
		// 게시글 삭제 실패
		redirect.addFlashAttribute("errorMsg","게시글 삭제에 실패하였습니다.");
		return "redirect:/board/detail?boardId=" + boardId;
	}
	
	
	
	
	
}
