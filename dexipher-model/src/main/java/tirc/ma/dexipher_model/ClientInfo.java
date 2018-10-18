package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.ValueObject;

public class ClientInfo extends ValueObject{
	
	public static int CLIENT_UPDATE_TIMEOUT = 30; //30sec
	
	public enum RunningStatus {
		Running,
		Stop,
		Completed,
	}
	
	private String clientId;
	private String clientName;
	private String instrumentSN;
	private String user;
	private String message;
	
	private String rawAssayId;
	private String rawAssayName;
	
	private long timestamp;	
	private RunningStatus runningStatus;
	
	public String getClientId() {
		return clientId;
	}
	public void setClientId(String clientId) {
		this.clientId = clientId;
	}
	public String getClientName() {
		return clientName;
	}
	public void setClientName(String clientName) {
		this.clientName = clientName;
	}
	public String getInstrumentSN() {
		return instrumentSN;
	}
	public void setInstrumentSN(String instrumentSN) {
		this.instrumentSN = instrumentSN;
	}
	public String getUser() {
		return user;
	}
	public void setUser(String user) {
		this.user = user;
	}
	public String getMessage() {
		return message;
	}
	public void setMessage(String message) {
		this.message = message;
	}
	public String getRawAssayId() {
		return rawAssayId;
	}
	public void setRawAssayId(String rawAssayId) {
		this.rawAssayId = rawAssayId;
	}
	public String getRawAssayName() {
		return rawAssayName;
	}
	public void setRawAssayName(String rawAssayName) {
		this.rawAssayName = rawAssayName;
	}
	public long getTimestamp() {
		return timestamp;
	}
	public void setTimestamp(long timestamp) {
		this.timestamp = timestamp;
	}
	public RunningStatus getRunningStatus() {
		return runningStatus;
	}
	public void setRunningStatus(RunningStatus runningStatus) {
		this.runningStatus = runningStatus;
	}

}
