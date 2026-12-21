package app.comment.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class CommentEditRequestDTO {
	
	private Long boardId;
	private Long commentId;
	private Long userId;
	private String content;
	
}
