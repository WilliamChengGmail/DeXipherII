package tirc.lib.err.ui;

import tirc.lib.err.BaseErr;

public class ParseFailedError extends BaseErr{
	
	String exceptionReason;
	
	public ParseFailedError() {
		this("Parse exception: %s");
	}
	
	public ParseFailedError(String errmsg) {
		super(errmsg);
	}
	
	public void setExceptionReason(String reason) {
		exceptionReason = reason;
	}
	
	public Object[] getParams() {
		return new Object[] {exceptionReason};
	}

}
