package app.user.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
// 로그인 유저 세션
public class LoginUserDTO {
	private Long userId;
	private Long loginId;
	private String name;
}
