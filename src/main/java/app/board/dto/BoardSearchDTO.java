package app.board.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class BoardSearchDTO {
	private String searchType;		//title : 제목, content : 내용, writer : 작성자 
	private String keyword;
	private String sort = "latest";	// latest : 최신순, oldest : 오래된 순, view : 조회순
	private int page = 1;			// 기본값 : 1
	private int size = 10;			// 기본값 : 10
	
	// 건너뛸 개수
	// 1 page : (1-1) * 10 = 0
	// 2 page : (2-1) * 10 = 10
	// 3 page : (3-1) * 10 = 20
	public int getOffset() {
		return (page - 1) * size;
	}
	
	// 1미만의 페이지수를 방지한 setter
	public void setPage(int value) {
		if(value < 1) {
			this.page = 1;
			return;
		}
		this.page = value;
	}
	
}
