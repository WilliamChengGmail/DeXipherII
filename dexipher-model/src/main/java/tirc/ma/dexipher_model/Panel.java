package tirc.ma.dexipher_model;

import java.util.ArrayList;
import java.util.List;

import tirc.tool.rdbasst.Identifier;
import tirc.tool.rdbasst.ValueObject;

public class Panel extends ValueObject {
	private String id ;
	private String panelName ;
	private String panelDesc;
	private String createdTS ;
	private EPanelStatus status ;
	public EPanelStatus getStatus() {
		return status;
	}
	public void setStatus(EPanelStatus status) {
		this.status = status;
	}
	private List<PanelBead> panelBeads = new ArrayList<PanelBead>();
	public String getPanelName() {
		return panelName;
	}
	public void setPanelName(String panelName) {
		this.panelName = panelName;
	}
	public String getCreatedTS() {
		return createdTS;
	}
	public void setCreatedTS(String createdTS) {
		this.createdTS = createdTS;
	}
	public List<PanelBead> getPanelBeads() {
		return panelBeads;
	}
	public void setPanelBeads(List<PanelBead> panelBeads) {
		this.panelBeads = panelBeads;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getPanelDesc() {
		return panelDesc;
	}
	public void setPanelDesc(String panelDesc) {
		this.panelDesc = panelDesc;
	}


}
