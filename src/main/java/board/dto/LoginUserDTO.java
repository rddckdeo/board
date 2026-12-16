package board.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginUserDTO {
	// 로그인 유저 세션
	private Long userId;
	private Long loginId;
	private String name;
}
