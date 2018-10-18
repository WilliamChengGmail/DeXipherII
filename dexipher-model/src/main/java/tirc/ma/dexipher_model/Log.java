package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.ValueObject;

public class Log extends ValueObject{
	private String id;
	private String instrumentSn;
	private String dexipherSn;
	private String nickname;
	private ELogType logType;
	private String packageName;
	private String sourceType;
	private String sourceId;
	private EAction action;
	private String detail;
	private String account;
	private String createdTs ;
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getInstrumentSn() {
		return instrumentSn;
	}
	public void setInstrumentSn(String instrumentSn) {
		this.instrumentSn = instrumentSn;
	}
	public String getDexipherSn() {
		return dexipherSn;
	}
	public void setDexipherSn(String dexipherSn) {
		this.dexipherSn = dexipherSn;
	}
	public String getNickname() {
		return nickname;
	}
	public void setNickname(String nickname) {
		this.nickname = nickname;
	}
	public ELogType getLogType() {
		return logType;
	}
	public void setLogType(ELogType logType) {
		this.logType = logType;
	}
	public String getPackageName() {
		return packageName;
	}
	public void setPackageName(String packageName) {
		this.packageName = packageName;
	}
	public String getSourceType() {
		return sourceType;
	}
	public void setSourceType(String sourceType) {
		this.sourceType = sourceType;
	}
	public String getSourceId() {
		return sourceId;
	}
	public void setSourceId(String sourceId) {
		this.sourceId = sourceId;
	}
	public EAction getAction() {
		return action;
	}
	public void setAction(EAction action) {
		this.action = action;
	}
	public String getDetail() {
		return detail;
	}
	public void setDetail(String detail) {
		this.detail = detail;
	}
	public String getAccount() {
		return account;
	}
	public void setAccount(String account) {
		this.account = account;
	}
	public String getCreatedTs() {
		return createdTs;
	}
	public void setCreatedTs(String createdTs) {
		this.createdTs = createdTs;
	}
	
}
