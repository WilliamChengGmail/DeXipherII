package tirc.ma.dexipher2.tools;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.TimeZone;

public class DateUtil {
	/*
    private static final String DATE_PATTERN = "dd.MM.yyyy H.m.s";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(DATE_PATTERN);
            

    public static String format(LocalDateTime date) {
        if (date == null) {
            return null;
        }
        return DATE_FORMATTER.format(date);
    }

    public static LocalDate parse(String dateString) {
        try {
            return DATE_FORMATTER.parse(dateString, LocalDate::from);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static boolean validDate(String dateString) {
        // Try to parse the String.
        return DateUtil.parse(dateString) != null;
    }
    
    public static LocalDateTime getLocalTime() {
    	return LocalDateTime.now();
    }
    */
    
	
	

	public static String Date2String(String format, long time) {
		String szTime = new SimpleDateFormat(format).format(new Date(time));
		return szTime;
	}

	public static String Date2String(long time) {
		String szTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(time));
		return szTime;
	}
	
	public static long StringDate2Long(String szDate) {
		long milliseconds = 0;
		SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		try {
		    Date d = f.parse(szDate);
		    milliseconds = d.getTime();
		} catch (ParseException e) {
		    e.printStackTrace();
		}
		return milliseconds;
	}

	public static LocalDateTime long2LocalDateTime(long ms) {
		return  LocalDateTime.ofInstant(Instant.ofEpochMilli(ms), TimeZone.getDefault().toZoneId()); 
	}
		
	
	
    public static String format(LocalDateTime szdate, DateTimeFormatter fmt) {
        if (szdate == null) {
            return null;
        }
        return fmt.format(szdate);
    }
    
    public static String format(LocalDate szdate, DateTimeFormatter fmt) {
        if (szdate == null) {
            return null;
        }
        return fmt.format(szdate);
    }

    public static <T> T parse(String szdate, DateTimeFormatter fmt, Class<T> type) {
        try {
        	if (type.isAssignableFrom(LocalDateTime.class)){
        		return (T)fmt.parse(szdate, LocalDateTime::from);	
        	}

        	if (type.isAssignableFrom(LocalDate.class)){
        		return (T)fmt.parse(szdate, LocalDate::from);	
        	}
        	        	    
        } catch (DateTimeParseException e) {
        }

        return null;
    }
	
    
	public static<T> String format(String srcTime, DateTimeFormatter srcFmt, DateTimeFormatter destFmt, Class<T> type) {
		if (type.isAssignableFrom(LocalDateTime.class)) {
			LocalDateTime dateTime = parse(srcTime, srcFmt, LocalDateTime.class);
			if (null==dateTime) return "";
			return format(dateTime, destFmt);			
		} 
		
		if (type.isAssignableFrom(LocalDate.class)) {
			LocalDate dateTime = parse(srcTime, srcFmt, LocalDate.class);
			if (null==dateTime) return "";
			return format(dateTime, destFmt);			
		} 
		
		return "";
		
	}
	

	
	
	
}
