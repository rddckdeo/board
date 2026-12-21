package app.board.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class BoardEditRequestDTO {
	
	private Long boardId;
	private Long userId;
	private String title;
	private String content;
	
}
