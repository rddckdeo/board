package board.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DateFormat {
	// Format
	private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
	private static final DateTimeFormatter DATETIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
	
	// 날짜
	public static String toDate(LocalDateTime dateTime) {
		return dateTime == null ? "" : dateTime.format(DATE);
	}
	// 날짜 시간
	public static String toDateTime(LocalDateTime dateTime) {
		return dateTime == null ? "" : dateTime.format(DATETIME);
	}
	
}
