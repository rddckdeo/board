package app.board.dto;

import java.time.LocalDateTime;

import app.utils.DateFormat;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BoardDetailResponseDTO {
	
	private Long boardId;
	private Long userId;
	private String writer;
	private String title;
	private String content;
	private int view;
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
	
	@Override
	public String toString() {
		return "BoardDetailResponseDTO [boardId=" + boardId + ", userId=" + userId + ", writer=" + writer + ", title="
				+ title + ", content=" + content + ", view=" + view + ", createdAt=" + createdAt + ", updatedAt="
				+ updatedAt + ", deletedAt=" + deletedAt + "]";
	}
	
	
}
