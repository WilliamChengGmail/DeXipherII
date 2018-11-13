package tirc.ma.dexipher_server.service;

import java.util.HashMap;

public class JSONResult {
	public String getErrorCode() {
		return errorCode;
	}
	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}
	public String getErrorMsg() {
		return errorMsg;
	}
	public void setErrorMsg(String errorMsg) {
		this.errorMsg = errorMsg;
	}
	public Object getResult() {
		return result;
	}
	public void setResult(Object result) {
		this.result = result;
	}
	@SuppressWarnings("unchecked")
	public void addResult( String key, Object value ) {
		if ( result == null )
			result = new HashMap<String, Object>() ;
		((HashMap<String,Object>)result).put( key, value ); 
	}
	public String getReason() {
		return reason;
	}
	public void setReason(String reason) {
		this.reason = reason;
	}
	public String getParams() {
		return params;
	}
	public void setParams(String params) {
		this.params = params;
	}
	private String errorCode ;
	private String errorMsg ;
	private Object result ;
	private String reason;
	private String params;
}
