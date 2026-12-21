package app.board.dto;

import java.time.LocalDateTime;

import app.utils.DateFormat;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BoardResponseDTO {
	
	private Long boardId;
	private Long userId;
	private String writer;
	private String title;
	private int view;
	private LocalDateTime createdAt;
	
    // 화면 표시용 날짜 (yyyy-MM-dd)
    public String getCreatedAtText() {
        return DateFormat.toDate(createdAt);
    }
    
}
