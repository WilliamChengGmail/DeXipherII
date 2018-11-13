package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.ValueObject;

public class License extends ValueObject{
	private String id;
	private String sn;
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getSn() {
		return sn;
	}
	public void setSn(String sn) {
		this.sn = sn;
	}
	
}
