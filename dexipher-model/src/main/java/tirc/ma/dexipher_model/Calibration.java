package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.ValueObject;

public class Calibration extends ValueObject {
	private String id ;
	private String kitId ;
	private String instrumentModel ;
	private String instrumentSN  ;
	private float calibrationFactor ;
	private int calibrationBlank;
	private String creatorId ;
	private String creatorName ;
	private String createdTS ;
	private String lotId;
	private String detail; 
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getKitId() {
		return kitId;
	}
	public void setKitId(String kitId) {
		this.kitId = kitId;
	}
	public String getInstrumentModel() {
		return instrumentModel;
	}
	public void setInstrumentModel(String instrumentModel) {
		this.instrumentModel = instrumentModel;
	}
	public String getInstrumentSN() {
		return instrumentSN;
	}
	public void setInstrumentSN(String instrumentSN) {
		this.instrumentSN = instrumentSN;
	}
	public float getCalibrationFactor() {
		return calibrationFactor;
	}
	public void setCalibrationFactor(float calibrationFactor) {
		this.calibrationFactor = calibrationFactor;
	}
	public int getCalibrationBlank() {
		return calibrationBlank;
	}
	public void setCalibrationBlank(int calibrationBlank) {
		this.calibrationBlank = calibrationBlank;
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
	public String getLotId() {
		return lotId;
	}
	public void setLotId(String lotId) {
		this.lotId = lotId;
	}
	public String getDetail() {
		return detail;
	}
	public void setDetail(String detail) {
		this.detail = detail;
	}
}
