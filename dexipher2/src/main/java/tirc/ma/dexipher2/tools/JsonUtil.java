package tirc.ma.dexipher2.tools;

import com.google.gson.Gson;

public class JsonUtil {
	
	private static Gson json = new Gson();
	
	public static String toJsonString(Object obj) {		
		return json.toJson(obj);
	}
	
	public static <T> T fromJsonString(String s, Class<T> type) {
		try {
			return (T)json.fromJson(s,type);
		} catch (Exception ex) {
			return null;
		}		
	}	
}
