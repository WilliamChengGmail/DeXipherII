package tirc.tool.rdbasst;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.google.gson.Gson;

public class ObjectConverter {
	private static final String DATE_TIME_MS = "yyyy-MM-dd HH:mm:ss.SSS";
	private static final String DATE_TIME = "yyyy-MM-dd HH:mm:ss";
	private static final String DATE = "yyyy-MM-dd";
	private static final String TIME = "HH:mm:ss";
	private static DateTimeFormatter dateTimeMSFormatter = DateTimeFormatter.ofPattern( DATE_TIME_MS );
	private static DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern( DATE_TIME );
	private static DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern( DATE );
	private static DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern( TIME );

	private static final String DATE_TIME_MS_1 = "yyyy-MM-dd HH:mm:ss.S";
	private static final String DATE_TIME_MS_2 = "yyyy-MM-dd HH:mm:ss.SS";
	private static DateTimeFormatter dateTimeMSFormatter_1 = DateTimeFormatter.ofPattern( DATE_TIME_MS_1 );
	private static DateTimeFormatter dateTimeMSFormatter_2 = DateTimeFormatter.ofPattern( DATE_TIME_MS_2 );

	
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public static <T> T convert( Object obj, java.lang.Class<T> requiredType ) {
		if ( obj == null )
			return null;
		if ( obj.getClass() == requiredType )
			return (T) obj ;
		if( requiredType == Object.class ) {
			return (T) obj ;
		} else if ( requiredType == String.class ) {
			if ( obj instanceof String ) {
				return (T) ((String) obj) ;
			} else if ( obj instanceof Integer ) {
				return (T) (""+((Integer) obj));
			} else if ( obj instanceof Long ) {
				return (T) (""+((Long) obj));
			} else if ( obj instanceof Float ) {
				return (T) (""+(Float) obj);
			} else if ( obj instanceof Double ) {
				return (T) (""+(Double) obj) ;
			} else if ( obj instanceof java.math.BigDecimal ) {
				return (T) (""+(java.math.BigDecimal) obj) ;
			} else if ( obj instanceof java.sql.Timestamp ) {
				return (T) String.format("%1$tY-%1$tm-%1$td %1$tH:%1$tM:%1$tS",obj) ;
			} else if ( obj instanceof java.time.LocalDate ) {
				return (T) String.format("%1$tY-%1$tm-%1$td",obj) ;
			} else if ( obj instanceof java.time.LocalTime ) {
				return (T) String.format("%1$tH:%1$tM:%1$tS",obj) ;
			} else if ( obj instanceof java.time.LocalDateTime ) {
				return (T) String.format("%1$tY-%1$tm-%1$td %1$tH:%1$tM:%1$tS",obj) ;
			} else if ( obj instanceof java.sql.Date ) {
				return (T) String.format("%1$tY-%1$tm-%1$td %1$tH:%1$tM:%1$tS",obj) ;
			} else if ( obj instanceof java.util.Calendar ) {
				return (T) String.format("%1$tY-%1$tm-%1$td %1$tH:%1$tM:%1$tS",obj) ;
			} else if ( obj instanceof java.util.GregorianCalendar ) {
				return (T) String.format("%1$tY-%1$tm-%1$td %1$tH:%1$tM:%1$tS",obj);
			} else if ( obj instanceof Enum ) {
				return (T) ((Enum<?>)obj).toString() ;
			} else {
				if ( obj instanceof java.lang.Class ) {
					return (T) ((Class)obj).getName() ;
				}
				Gson gson = new Gson();
				String json = gson.toJson(obj) ;
				return (T) json;
			}

		} else if ( requiredType == java.sql.Timestamp.class ) {
			if ( obj instanceof java.util.Calendar ) {
				return (T) new java.sql.Timestamp( ((java.util.Calendar)obj).getTimeInMillis() ) ;
			} else if ( obj instanceof java.util.GregorianCalendar ) {
				return (T) new java.sql.Timestamp( ((java.util.GregorianCalendar)obj).getTimeInMillis() ) ;
			} else if ( obj instanceof java.time.LocalDateTime ) {
				return (T) java.sql.Timestamp.valueOf( (java.time.LocalDateTime) obj);
			} else if ( obj instanceof java.sql.Date ) {
				return (T) java.sql.Timestamp.valueOf(((java.sql.Date)obj).toLocalDate().atStartOfDay());
			} else if ( obj instanceof java.time.LocalDate ) {
				return (T) java.sql.Timestamp.valueOf(( (java.time.LocalDate)obj).atStartOfDay());
			} else if ( obj instanceof java.sql.Timestamp ) {
				return (T) obj ;
			} else if ( obj instanceof String ) {
				String s = (String) obj ;
				if ( s.length() == DATE_TIME_MS.length() ) {
					return (T) java.sql.Timestamp.valueOf( LocalDateTime.parse(s, dateTimeMSFormatter) );
				} else if( s.length() == DATE_TIME.length() ) {
					return (T) java.sql.Timestamp.valueOf( LocalDateTime.parse(s, dateTimeFormatter) );
				} else if( s.length() == DATE.length() ) {
					return (T) java.sql.Timestamp.valueOf( LocalDateTime.parse(s+" 00:00:00", dateTimeFormatter) );
				}
			}
		} else if ( requiredType == java.sql.Time.class ) {
			if ( obj instanceof java.time.LocalTime ) {
				return (T) java.sql.Time.valueOf(((java.time.LocalTime)obj)) ;
			} else if ( obj instanceof String ) {
				return (T) java.sql.Time.valueOf((java.time.LocalTime.parse((String)obj) )) ;
			}
		} else if ( requiredType == java.sql.Date.class ) {
			if ( obj instanceof java.util.Calendar ) {
				return (T) new java.sql.Date( ((java.util.Calendar)obj).getTimeInMillis() ) ;
			} else if ( obj instanceof java.util.GregorianCalendar ) {
				return (T) new java.sql.Date( ((java.util.GregorianCalendar)obj).getTimeInMillis() ) ;
			} else if ( obj instanceof java.time.LocalDateTime ) {
				return (T) java.sql.Date.valueOf( ((java.time.LocalDateTime) obj).toLocalDate() );
			} else if ( obj instanceof java.sql.Date ) {
				return (T) obj ;
			} else if ( obj instanceof java.time.LocalDate ) {
				return (T) java.sql.Date.valueOf( ((java.time.LocalDate)obj ) ) ;
			} else if ( obj instanceof java.sql.Timestamp ) {
				return (T) new java.sql.Date(((java.sql.Timestamp)obj).getTime());
			} else if ( obj instanceof String ) {
				String s = (String) obj ;
				if ( s.length() == DATE_TIME_MS.length() ) {
					return (T) new java.sql.Date(LocalDateTime.parse(s, dateTimeMSFormatter).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
				} else if ( s.length() == DATE_TIME.length() ) {
					return (T) new java.sql.Date(LocalDateTime.parse(s, dateTimeFormatter).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
				} else if ( s.length() == DATE.length() ) {
					return (T) java.sql.Date.valueOf( LocalDate.parse(s, dateFormatter) ) ;
				}
			}
		} else if ( requiredType == java.time.LocalDateTime.class ) {
			if ( obj instanceof java.util.Calendar ) {
				return (T) LocalDateTime.ofInstant(((java.util.Calendar)obj).toInstant(), ZoneId.systemDefault());
			} else if ( obj instanceof java.time.LocalDateTime ) {
				return (T) obj;
			} else if ( obj instanceof java.sql.Date ) {
				return (T)  LocalDateTime.ofInstant(((java.sql.Date)obj).toInstant(), ZoneId.systemDefault());
			} else if ( obj instanceof java.sql.Timestamp ) {
				return (T) ((java.sql.Timestamp) obj).toLocalDateTime();
			} else if ( obj instanceof String ) {
				String s = (String) obj ;
				if ( s.length() == DATE_TIME_MS.length() ) {
					return (T) LocalDateTime.parse(((String)obj), dateTimeMSFormatter);
				} else if( s.length() == DATE_TIME.length() ) {
					return (T) LocalDateTime.parse(((String)obj), dateTimeFormatter);
				} else if( s.length() == DATE.length() ) {
					return (T) LocalDateTime.parse(((String)obj), dateFormatter);
				} else if ( s.length() == DATE_TIME_MS_1.length() ) {
					return (T) LocalDateTime.parse(((String)obj), dateTimeMSFormatter_1);					
				} else if ( s.length() == DATE_TIME_MS_2.length() ) {
					return (T) LocalDateTime.parse(((String)obj), dateTimeMSFormatter_2);
				}
			}
		} else if ( requiredType == java.time.LocalDate.class ) {
			if ( obj instanceof java.util.Calendar ) {
				return (T) LocalDateTime.ofInstant(((java.util.Calendar)obj).toInstant(), ZoneId.systemDefault()).toLocalDate() ;
			} else if ( obj instanceof java.time.LocalDateTime ) {
				return (T) ((LocalDateTime)obj).toLocalDate();
			} else if ( obj instanceof java.sql.Date ) {
				return (T)  LocalDateTime.ofInstant(((java.sql.Date)obj).toInstant(), ZoneId.systemDefault()).toLocalDate();
			} else if ( obj instanceof java.sql.Timestamp ) {
				return (T) ((java.sql.Timestamp) obj).toLocalDateTime().toLocalDate();
			} else if ( obj instanceof String ) {
				return (T) LocalDate.parse(((String)obj), dateFormatter);
			}
		} else if ( requiredType == java.time.LocalTime.class ) {
			if ( obj instanceof java.util.Calendar ) {
				return (T) LocalDateTime.ofInstant(((java.util.Calendar)obj).toInstant(), ZoneId.systemDefault()).toLocalTime() ;
			} else if ( obj instanceof java.time.LocalDateTime ) {
				return (T) ((LocalDateTime)obj).toLocalTime();
			} else if ( obj instanceof java.sql.Date ) {
				return (T)  LocalDateTime.ofInstant(((java.sql.Date)obj).toInstant(), ZoneId.systemDefault()).toLocalTime() ;
			} else if ( obj instanceof java.sql.Timestamp ) {
				return (T) ((java.sql.Timestamp) obj).toLocalDateTime().toLocalTime();
			} else if ( obj instanceof String ) {
				return (T) LocalDateTime.parse(((String)obj), timeFormatter);
			}
		} else if ( requiredType == Double.class || requiredType == double.class ) {
			if ( obj instanceof java.lang.String ) {
				return (T) new Double( (String) obj ) ;
			} else if ( obj instanceof Double ){
				return (T) obj ;
			} else if ( obj instanceof Long ){
				return (T) new Double( (Long) obj ) ;
			} else if ( obj instanceof Integer ){
				return (T) new Double( (Integer) obj ) ;
			} else if ( obj instanceof Float ) {
				return (T) obj ;
			} else if ( obj instanceof BigDecimal ) {
				return (T) new Double(((BigDecimal)obj).doubleValue() ) ;
			}
		} else if ( requiredType == Float.class || requiredType == float.class ) {
			if ( obj instanceof java.lang.String ) {
				return (T) new Float( (String) obj ) ;
			} else if ( obj instanceof Double ){
				return (T) new Float( (Double)obj) ;
			} else if ( obj instanceof Float ){
				return (T) obj ;
			} else if ( obj instanceof Long ){
				return (T) new Float( (Long) obj ) ;
			} else if ( obj instanceof Integer ){
				return (T) new Float( (Integer) obj ) ;
			} else if ( obj instanceof BigDecimal ) {
				return (T) new Float(((BigDecimal)obj).floatValue()) ;
			}
		} else if ( requiredType == Integer.class || requiredType == int.class ) {
			if ( obj instanceof java.lang.String ) {
				return (T) new Integer( (String) obj ) ;
			} else if ( obj instanceof Long ){
				return (T) ((Long) obj) ;
			} else if ( obj instanceof Integer ){
				return (T) obj ;
			} else if ( obj instanceof Short ){
				return (T) Integer.valueOf((Short) obj) ;
			} else if ( obj instanceof Boolean ) {
				if ( (Boolean) obj)
					return (T) (Integer) 1 ;
				else
					return (T) (Integer) 0 ;
			} else if ( obj instanceof Enum ) {
				if ( obj instanceof EnumCode ) {
					return (T) (Integer) ((EnumCode)obj).getSN() ;
				} else {
					return (T) (Integer) ((Enum)obj).ordinal() ;
				}
			}
		} else if ( requiredType == Long.class || requiredType == long.class ) {
			if ( obj instanceof java.lang.String ) {
				return (T) new Long( (String) obj ) ;
			} else if ( obj instanceof Long ){
				return (T) (Long) obj ;
			} else if ( obj instanceof Boolean ) {
				if ( (Boolean) obj)
					return (T) (Integer) 1 ;
				else
					return (T) (Integer) 0 ;
			} else if ( obj instanceof Integer ){
				return (T) obj ;
			} else if ( obj instanceof Short ){
				return (T) Integer.valueOf((Short) obj);
			}
		} else if ( requiredType == Short.class || requiredType == short.class ) {
			if ( obj instanceof Long ){
				return (T) (Long) obj ;
			} else if ( obj instanceof Integer ){
				return (T) obj ;
			} else if ( obj instanceof Boolean ) {
				if ( (Boolean) obj)
					return (T) (Integer) 1 ;
				else
					return (T) (Integer) 0 ;
			} else if ( obj instanceof Short ) {
				return (T) obj ;
			} else if ( obj instanceof Enum ) {
				if ( obj instanceof EnumCode ) {
					return (T) (Integer) ((EnumCode)obj).getSN() ;
				} else {
					return (T) (Integer) ((Enum)obj).ordinal() ;
				}
			}
		} else if ( requiredType.isEnum() ) {
			if ( obj instanceof String ) {
				return (T) Enum.valueOf((Class<Enum>) requiredType, (String) obj ) ;
			} else if ( obj instanceof Integer  ) {
				T[] ts = requiredType.getEnumConstants() ;
				for( T t : ts ) {
					if ( t instanceof EnumCode ) {
						if ( ((EnumCode)t).getSN() == (Integer)obj )
							return t ;
					} else {
						if ( ((Enum)t).ordinal() == (Integer)obj)
							return t;
					}
				}
			} else if ( obj instanceof Short  ) {
				T[] ts = requiredType.getEnumConstants() ;
				for( T t : ts ) {
					if ( t instanceof EnumCode ) {
						if ( ((EnumCode)t).getSN() == (Short)obj )
							return t ;
					} else {
						if ( ((Enum)t).ordinal() == (Short)obj)
							return t;
					}
				}
			}
		} else if ( requiredType == Boolean.class || requiredType == boolean.class ) {
			if ( obj instanceof Integer ) {
				return (T) (Boolean) ((((Integer)obj)!=0)?true:false) ;
			} else if ( obj instanceof Short ) {
					return (T) (Boolean) ((((Short)obj)!=0)?true:false) ;
			} else if ( obj instanceof Byte ) {
				return (T) (Boolean) ((((Byte)obj)!=0)?true:false) ;
			} else if ( obj instanceof Boolean ) {
				return (T) obj ;
			}
		} else if ( requiredType == Byte.class || requiredType == byte.class ) {
			if ( obj instanceof Boolean ) {
				if ( (Boolean) obj )
					return (T) (Integer) 1 ;
				else
					return (T) (Integer) 0 ;
			}
			else if ( obj instanceof Enum ) {
				if ( obj instanceof EnumCode ) {
					return (T) (Integer) ((EnumCode)obj).getSN() ;
				} else {
					return (T) (Integer) ((Enum)obj).ordinal() ;
				}
			}
		} else {
			if ( obj instanceof String ) {
				Gson gson = new Gson() ;
				return gson.fromJson((String)obj, requiredType ) ;
			}
		}
		throw new RuntimeException("convert " + obj.getClass().getName() + "(" + obj + ") to " + requiredType.getName() + " not support : ");
	}
}
