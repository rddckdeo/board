package app.user.dto;

import java.time.LocalDateTime;

import app.utils.DateFormat;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class MyPageResponseDTO {
	
	private String loginId;
	private String email;
	private String name;
	private String birth;
	private String address;
	private LocalDateTime createdAt;
	
	// 화면 표시용 날짜 (yyyy-MM-dd)
    public String getCreatedAtText() {
        return DateFormat.toDateTime(createdAt);
    }
	
}
