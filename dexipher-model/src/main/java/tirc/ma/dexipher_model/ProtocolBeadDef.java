package tirc.ma.dexipher_model;

import java.util.Arrays;

import tirc.tool.rdbasst.ValueObject;

public class ProtocolBeadDef extends ValueObject {
	private String id ;
	private String protocolId ;
	private String maskId ;
	private EBeadType beadType ;
	private String beadDesc ;
	private String standardUnit ;
	private String controlUnit ;
	private float[] standardConcentration ;
	private float[] controlConcentration ;
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getProtocolId() {
		return protocolId;
	}
	public void setProtocolId(String protocolId) {
		this.protocolId = protocolId;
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
	public String getStandardUnit() {
		return standardUnit;
	}
	public void setStandardUnit(String standardUnit) {
		this.standardUnit = standardUnit;
	}
	public String getControlUnit() {
		return controlUnit;
	}
	public void setControlUnit(String controlUnit) {
		this.controlUnit = controlUnit;
	}
	public float[] getStandardConcentration() {
		return standardConcentration;
	}
	public void setStandardConcentration(float[] standardConcentration) {
		this.standardConcentration = standardConcentration;
	}
	public float[] getControlConcentration() {
		return controlConcentration;
	}
	public void setControlConcentration(float[] controlConcentration) {
		this.controlConcentration = controlConcentration;
	}
	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("=========================\n");
		sb.append(" ProtocolBeadDef("+maskId+")\n");
		sb.append("=========================\n");
		sb.append("id:"+id+"\n");
		sb.append("protocolId:"+protocolId+"\n");
		sb.append("beadCode:"+maskId+"\n");
		sb.append("beadType:"+beadType.name()+"\n");
		sb.append("beadDesc:"+beadDesc+"\n");
		sb.append("standardUnit:"+standardUnit+"\n");
		sb.append("controlUnit:"+controlUnit+"\n");
		sb.append("standardConcentration:"+Arrays.toString(standardConcentration)+"\n");
		sb.append("controlConcentration:"+Arrays.toString(controlConcentration)+"\n");		
		return sb.toString();
	}

}
