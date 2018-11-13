package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.ValueObject;

public class KitEnc extends ValueObject {
	private String id ;
	private String kitId ;
	private String lotNumber ;
	private String kitName ;
	private String appName ;
	private int appMajor1 ;
	private int appMinor1 ;
	private int appMinor2 ;
	private int appBranch ;
	private int lotId1 ;
	private int lotId2 ;
	private String lotIdV2 ;
	private String expirationDate ;
	private String createdTs ;
	private ERecognitionVersion version;
	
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
	public String getKitName() {
		return kitName;
	}
	public void setKitName(String kitName) {
		this.kitName = kitName;
	}
	public String getAppName() {
		return appName;
	}
	public void setAppName(String appName) {
		this.appName = appName;
	}
	public int getAppMajor1() {
		return appMajor1;
	}
	public void setAppMajor1(int appMajor1) {
		this.appMajor1 = appMajor1;
	}
	public int getAppMinor1() {
		return appMinor1;
	}
	public void setAppMinor1(int appMinor1) {
		this.appMinor1 = appMinor1;
	}
	public int getAppMinor2() {
		return appMinor2;
	}
	public void setAppMinor2(int appMinor2) {
		this.appMinor2 = appMinor2;
	}
	public int getAppBranch() {
		return appBranch;
	}
	public void setAppBranch(int appBranch) {
		this.appBranch = appBranch;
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
	public String getLotIdV2() {
		return lotIdV2;
	}
	public void setLotIdV2(String lotIdV2) {
		this.lotIdV2 = lotIdV2;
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
	public ERecognitionVersion getVersion() {
		return version;
	}
	public void setVersion(ERecognitionVersion version) {
		this.version = version;
	}

}
