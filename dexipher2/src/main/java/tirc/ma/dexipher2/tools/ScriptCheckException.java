package tirc.ma.dexipher2.tools;

@SuppressWarnings("serial")
public class ScriptCheckException extends RuntimeException {

	private Reason reason;
	private int col = -1;
	private String varName;

		
	public ScriptCheckException(String message) {
		super(message);
	}
	
	public Reason getReason() {
		return reason;
	}

	public void setReason(Reason reason) {
		this.reason = reason;
	}

	
	public String getVarName() {
		return varName;
	}

	public void setVarName(String varName) {
		this.varName = varName;
	}


	public int getCol() {
		return col;
	}

	public void setCol(int col) {
		this.col = col;
	}

	public enum Reason {
		VAR_NOT_DEFINED,
		SYNTAX_ERROR,
		UNKNOWN
	}


}
