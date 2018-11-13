package tirc.ma.dexipher2;


public class ErrorDef{
	public enum ErrorType {
		Unknown,
		Operation,
		Hardware
	}
	
	private String name="";
	private int code=0;
	private String message="";
	private String localizedMessageKey="";
	private ErrorType type = ErrorType.Operation;
	
	public ErrorDef(String name, int code, String message, String localizedMessageKey, ErrorType type) {
		this.name = name;
		this.code = code;
		this.message = message;
		this.localizedMessageKey = localizedMessageKey;
		this.type = type;
	}

	public ErrorDef(String name, int code, String message, String localizedMessageKey) {
		this(name, code, message, localizedMessageKey, ErrorType.Operation);
	}

	
	public ErrorDef(String name0, String name1, int code, String message, String localizedMessageKey) {
		this(combineName(name0, name1), code, message, localizedMessageKey, ErrorType.Operation);
	}

	public ErrorDef(String name0, String name1, int code, String message, String localizedMessageKey, ErrorType type) {
		this(combineName(name0, name1), code, message, localizedMessageKey, type);
	}
	
	public String getName() {
		return name;
	}
	public int getCode() {
		return code;
	}
	public String getMessage() {
		return message;
	}
	public String getLocalizedMessageKey() {
		return localizedMessageKey;
	}
	
	public static String combineName(String name0, String name1) {
		return String.format("%s#%s", name0, name1);
	}

	public ErrorType getType() {
		return type;
	}
}