package tirc.ma.dexipher_model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import tirc.tool.rdbasst.ValueObject;



public class RawAssay extends ValueObject {
	private String id ;
	private String assayName ;
	private String category ;
	private String plateID ;

	private String creatorID ;
	private String creatorName ;
	private String createdTS ;
	private String assayTS;
	
	private double calibrationFactor ;
	private int calibrationBlank ;
	private String calibrationTS ;

	private String instrumentSN ;
	private String instrumentModel ;


	private String softwareVersion ;
	private String imageLibVersion ;
	private String firmwareVersion ;
	
	private Map<Integer, RawAssayWell> wells ;

	private int pauseCount = 0;
	private String framePattern;
	private EExpiredFlag expiredFlag = EExpiredFlag.NO_EXPIRED;
	private EViewType viewType = EViewType.TWENTY_ONE_FRAME;
	private int radius = 0;
	private ECreateType createType = ECreateType.QUICK_READ;
	private int expiredDay;
	
	public String getInstrumentModel() {
		return instrumentModel;
	}

	public void setInstrumentModel(String instrumentModel) {
		this.instrumentModel = instrumentModel;
	}
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getAssayName() {
		return assayName;
	}

	public void setAssayName(String assayName) {
		this.assayName = assayName;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public String getPlateID() {
		return plateID;
	}

	public void setPlateID(String plateID) {
		this.plateID = plateID;
	}

	public String getCreatorID() {
		return creatorID;
	}

	public void setCreatorID(String creatorID) {
		this.creatorID = creatorID;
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

	public double getCalibrationFactor() {
		return calibrationFactor;
	}

	public void setCalibrationFactor(double calibrationFactor) {
		this.calibrationFactor = calibrationFactor;
	}

	public int getCalibrationBlank() {
		return calibrationBlank;
	}

	public void setCalibrationBlank(int calibrationBlank) {
		this.calibrationBlank = calibrationBlank;
	}

	public String getCalibrationTS() {
		return calibrationTS;
	}

	public void setCalibrationTS(String calibrationTS) {
		this.calibrationTS = calibrationTS;
	}

	public String getInstrumentSN() {
		return instrumentSN;
	}

	public void setInstrumentSN(String instrumentSN) {
		this.instrumentSN = instrumentSN;
	}

	public String getSoftwareVersion() {
		return softwareVersion;
	}

	public void setSoftwareVersion(String softwareVersion) {
		this.softwareVersion = softwareVersion;
	}

	public String getImageLibVersion() {
		return imageLibVersion;
	}

	public void setImageLibVersion(String imageLibVersion) {
		this.imageLibVersion = imageLibVersion;
	}

	public String getFirmwareVersion() {
		return firmwareVersion;
	}

	public void setFirmwareVersion(String firmwareVersion) {
		this.firmwareVersion = firmwareVersion;
	}

	public int getPauseCount() {
		return pauseCount;
	}

	public void setPauseCount(int pauseCount) {
		this.pauseCount = pauseCount;
	}

	public String getFramePattern() {
		return framePattern;
	}

	public void setFramePattern(String framePattern) {
		this.framePattern = framePattern;
	}

	public EExpiredFlag getExpiredFlag() {
		return expiredFlag;
	}

	public void setExpiredFlag(EExpiredFlag expiredFlag) {
		this.expiredFlag = expiredFlag;
	}

	public EViewType getViewType() {
		return viewType;
	}

	public void setViewType(EViewType viewType) {
		this.viewType = viewType;
	}

	public int getRadius() {
		return radius;
	}

	public void setRadius(int radius) {
		this.radius = radius;
	}

	public Map<Integer, RawAssayWell> getWells() {
		return wells;
	}

	public void setWells(Map<Integer, RawAssayWell> wells) {
		this.wells = wells;
	}

	public ECreateType getCreateType() {
		return createType;
	}

	public void setCreateType(ECreateType createType) {
		this.createType = createType;
	}

	public String getAssayTS() {
		return assayTS;
	}

	public void setAssayTS(String assayTS) {
		this.assayTS = assayTS;
	}

	public int getExpiredDay() {
		return expiredDay;
	}

	public void setExpiredDay(int expiredDay) {
		this.expiredDay = expiredDay;
	}
}
