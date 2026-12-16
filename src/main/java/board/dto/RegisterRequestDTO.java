package board.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class RegisterRequestDTO {
	
	private String loginId;
	private String password;
	private String name;
	private String email;
	private String birth;
	private String address;
	
	@Override
	public String toString() {
		return "RegisterRequestDTO [loginId=" + loginId + ", password=" + password + ", name=" + name + ", email="
				+ email + ", birth=" + birth + ", address=" + address + "]";
	}
	
	
	
}
