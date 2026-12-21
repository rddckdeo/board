package app.comment.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class CommentRequestDTO {
	
	private Long boardId;
	private Long userId;
	private String writer;
	private String content;
}
