package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.ValueObject;

public class PanelBead extends ValueObject {
	private String id ;
	private String panelId ;
	private String maskId ;
	private EBeadType beadType ;
	private String beadDesc ;
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getPanelId() {
		return panelId;
	}
	public void setPanelId(String panelId) {
		this.panelId = panelId;
	}
	public String getMaskId() {
		return maskId;
	}
	public void setMaskId(String maskId) {
		this.maskId = maskId;
	}
	public EBeadType getBeadType() {
		return beadType;
	}
	public void setBeadType(EBeadType beadType) {
		this.beadType = beadType;
	}
	public String getBeadDesc() {
		return beadDesc;
	}
	public void setBeadDesc(String beadDesc) {
		this.beadDesc = beadDesc;
	}

}
