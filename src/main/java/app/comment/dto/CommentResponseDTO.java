package app.comment.dto;

import java.time.LocalDateTime;

import app.utils.DateFormat;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class CommentResponseDTO {
	
	private Long commentId;
	private Long boardId;
	private Long userId;
	private String writer;
	private String content;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
	private LocalDateTime deletedAt;
	
	// 화면 표시용 날짜 (yyyy-MM-dd)
    public String getCreatedAtText() {
        return DateFormat.toDateTime(createdAt);
    }
    // 화면 표시용 날짜 (yyyy-MM-dd)
    public String getUpdateAtText() {
        return DateFormat.toDateTime(updatedAt);
    }
    // 화면 표시용 날짜 (yyyy-MM-dd)
    public String getdeletedText() {
        return DateFormat.toDateTime(deletedAt);
    }
	
}
