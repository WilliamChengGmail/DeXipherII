package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.ValueObject;

public class Nickname extends ValueObject{
	private String id;
	private String value;
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getValue() {
		return value;
	}
	public void setValue(String value) {
		this.value = value;
	}
	
}
