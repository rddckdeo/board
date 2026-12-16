package board.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DateFormat {
	
	private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
	private static final DateTimeFormatter DATETIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
	
	public static String toDate(LocalDateTime dateTime) {
		return dateTime == null ? "" : dateTime.format(DATE);
	}
	
	public static String toDateTime(LocalDateTime dateTime) {
		return dateTime == null ? "" : dateTime.format(DATETIME);
	}
	
	
}
