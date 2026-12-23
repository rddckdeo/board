package app.user.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@ToString
public class RegisterRequestDTO {
	
	private String loginId;
	private String password;
	private String name;
	private String email;
	private String birth;
	private String address;
	
}
