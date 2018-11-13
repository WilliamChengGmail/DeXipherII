package tirc.ma.dexipher2;

public class ErrorMessage {
	
	private String defaultMessage;
	private String localizedMessage;
	
	private ErrorDef def;
	
	public ErrorMessage() {		
	}
	
	public ErrorMessage(ErrorDef def) {
		this.def = def;
	}
	
	public String getDefaultMessage() {
		return defaultMessage;
	}
	public void setDefaultMessage(String defaultMessage) {
		this.defaultMessage = defaultMessage;
	}
	public String getLocalizedMessage() {
		return localizedMessage;
	}
	public void setLocalizedMessage(String localizedMessage) {
		this.localizedMessage = localizedMessage;
	}	
	public ErrorDef getDef() {
		return def;
	}
	public void setDef(ErrorDef def) {
		this.def = def;
	}

}
