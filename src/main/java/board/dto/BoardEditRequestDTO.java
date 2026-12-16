package board.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
// 게시글 작성 데이터 계층
public class BoardEditRequestDTO {
	
	private Long boardId;
	private Long userId;
	private String title;
	private String content;
	
}
