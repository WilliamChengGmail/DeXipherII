package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.ValueObject;

public class CalibrationEnc extends ValueObject {
	private String id ;
	private String kitId ;
	private String lotNumber ;
	private String instrumentModel ;
	private int lotId1;
	private int lotId2;
	private double[] signalValue ;
	private double[] upperLimit ;
	private double[] lowerLimit ;
	private String expirationDate ;
	private String createdTs ;
	public double[] getSignalValue() {
		return signalValue;
	}
	public void setSignalValue(double[] signalValue) {
		this.signalValue = signalValue;
	}
	public double[] getUpperLimit() {
		return upperLimit;
	}
	public void setUpperLimit(double[] upperLimit) {
		this.upperLimit = upperLimit;
	}
	public double[] getLowerLimit() {
		return lowerLimit;
	}
	public void setLowerLimit(double[] lowerLimit) {
		this.lowerLimit = lowerLimit;
	}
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
	public String getLotNumber() {
		return lotNumber;
	}
	public void setLotNumber(String lotNumber) {
		this.lotNumber = lotNumber;
	}
	public String getInstrumentModel() {
		return instrumentModel;
	}
	public void setInstrumentModel(String instrumentModel) {
		this.instrumentModel = instrumentModel;
	}
	public int getLotId1() {
		return lotId1;
	}
	public void setLotId1(int lotId1) {
		this.lotId1 = lotId1;
	}
	public int getLotId2() {
		return lotId2;
	}
	public void setLotId2(int lotId2) {
		this.lotId2 = lotId2;
	}

	public String getExpirationDate() {
		return expirationDate;
	}
	public void setExpirationDate(String expirationDate) {
		this.expirationDate = expirationDate;
	}
	public String getCreatedTs() {
		return createdTs;
	}
	public void setCreatedTs(String createdTs) {
		this.createdTs = createdTs;
	}
}
