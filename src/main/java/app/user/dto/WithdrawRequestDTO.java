package app.user.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
public class WithdrawRequestDTO {
	private Long userId; 
	private String password;
	private String passwordConfirm;
}
