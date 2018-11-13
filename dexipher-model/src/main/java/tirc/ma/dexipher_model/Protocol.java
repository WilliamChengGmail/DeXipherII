package tirc.ma.dexipher_model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import tirc.tool.rdbasst.Identifier;
import tirc.tool.rdbasst.ValueObject;

public class Protocol extends ValueObject {
	private String id ;
	private String protocolName ;
	private EProtocolType protocolType ;
	private String panelId ;
	private String[] conditions ;
	private String protocolDesc ;
	private EProtocolStatus status ;
	private String creatorId ;
	private String creatorName ;
	private String createdTS ;
	private List<ProtocolBeadDef>beadDefs ;
	private ECurveFitting curveFitting;
	private EWeight weight;
	private EWellScope wellScope;
	private int radius = 0;
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getProtocolName() {
		return protocolName;
	}
	public void setProtocolName(String protocolName) {
		this.protocolName = protocolName;
	}
	public EProtocolType getProtocolType() {
		return protocolType;
	}
	public void setProtocolType(EProtocolType protocolType) {
		this.protocolType = protocolType;
	}
	public String getPanelId() {
		return panelId;
	}
	public void setPanelId(String panelId) {
		this.panelId = panelId;
	}
	public String[] getConditions() {
		return conditions;
	}
	public void setConditions(String[] conditions) {
		this.conditions = conditions;
	}
	public String getProtocolDesc() {
		return protocolDesc;
	}
	public void setProtocolDesc(String protocolDesc) {
		this.protocolDesc = protocolDesc;
	}
	public EProtocolStatus getStatus() {
		return status;
	}
	public void setStatus(EProtocolStatus status) {
		this.status = status;
	}
	public String getCreatorId() {
		return creatorId;
	}
	public void setCreatorId(String creatorId) {
		this.creatorId = creatorId;
	}
	public String getCreatorName() {
		return creatorName;
	}
	public void setCreatorName(String creatorName) {
		this.creatorName = creatorName;
	}
	public String getCreatedTS() {
		return createdTS;
	}
	public void setCreatedTS(String createdTS) {
		this.createdTS = createdTS;
	}
	public List<ProtocolBeadDef> getBeadDefs() {
		return beadDefs;
	}
	public void setBeadDefs(List<ProtocolBeadDef> beadDefs) {
		this.beadDefs = beadDefs;
	}
	public ECurveFitting getCurveFitting() {
		return curveFitting;
	}
	public void setCurveFitting(ECurveFitting curveFitting) {
		this.curveFitting = curveFitting;
	}
	public EWeight getWeight() {
		return weight;
	}
	public void setWeight(EWeight weight) {
		this.weight = weight;
	}
	public EWellScope getWellScope() {
		return wellScope;
	}
	public void setWellScope(EWellScope wellScope) {
		this.wellScope = wellScope;
	}
	public int getRadius() {
		return radius;
	}
	public void setRadius(int radius) {
		this.radius = radius;
	}
}
