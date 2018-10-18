package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.ValueObject;

public class PiMask extends ValueObject {
	private String id ;
	private String beadCode ;
	private String maskGroup ;
	public String getMaskGroup() {
		return maskGroup;
	}
	public void setMaskGroup(String maskGroup) {
		this.maskGroup = maskGroup;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getBeadCode() {
		return beadCode;
	}
	public void setBeadCode(String beadCode) {
		this.beadCode = beadCode;
	}

}
