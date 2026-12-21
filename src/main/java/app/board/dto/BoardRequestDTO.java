package app.board.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class BoardRequestDTO {
	
	private Long userId;
	private String writer;
	private String title;
	private String content;
	
}
