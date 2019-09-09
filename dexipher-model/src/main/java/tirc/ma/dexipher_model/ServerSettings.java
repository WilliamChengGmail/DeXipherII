package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.ValueObject;

public class ServerSettings extends ValueObject{
	
	private int storageWarningSize;
	private String frameLocation;
	private int calibrationExpirationDays;
	private int reminderStartDays;
	private boolean allowMDSuspend;
	private int mdExpiredHours;
	private boolean allowRUOSuspend;
	private int ruoExpiredHours;
	private boolean allowMixedScan;
	//#507 - [CR20190417-2.10.29] 新增 Bead Combination Similarity Rate 欄位，可設定Kit Enc比對Bead 組合之相似度，若大於此相似度，則判定此well與此Kit Enc 是匹配成功。
	private int kitEncMatchRate = 2;
	//#504 - [CR20190417-2.10.26] 新增 View 欄位，此值設定Quick Read ，定性，定量對well 範圍之設定
	private int genericRadius = 3200;
	private int quantitativeRadius = 2400;
	//#505 - [CR20190417-2.10.27] 新增 Well Position Calibration Criterion欄位，此值設定做Well Position校正 時，判斷成功或失敗的標準
	private int a1CalibOffsetX = 2400;
	private int a1CalibOffsetY = 2400;
	//#506 - [CR20190417-2.10.28] 新增 Server Image File Location 欄位，可設定Server 放置實驗產生照片之檔案路徑
	private String dataLocation;
	//#524 - [CR20190417] 新的 Kit Enc Parser  包含多組target 及 bead 組成欄位
	private int lowBeadCount = 5;

	private int version;
	
	private String tempLocation;
	
	public int getStorageWarningSize() {
		return storageWarningSize;
	}
	public void setStorageWarningSize(int storageWarningSize) {
		this.storageWarningSize = storageWarningSize;
	}
	public String getFrameLocation() {
		return frameLocation;
	}
	public void setFrameLocation(String frameLocation) {
		this.frameLocation = frameLocation;
	}
	public int getCalibrationExpirationDays() {
		return calibrationExpirationDays;
	}
	public void setCalibrationExpirationDays(int calibrationExpirationDays) {
		this.calibrationExpirationDays = calibrationExpirationDays;
	}
	public int getReminderStartDays() {
		return reminderStartDays;
	}
	public void setReminderStartDays(int reminderStartDays) {
		this.reminderStartDays = reminderStartDays;
	}
	public int getMdExpiredHours() {
		return mdExpiredHours;
	}
	public void setMdExpiredHours(int mdExpiredHours) {
		this.mdExpiredHours = mdExpiredHours;
	}
	public int getRuoExpiredHours() {
		return ruoExpiredHours;
	}
	public void setRuoExpiredHours(int ruoExpiredHours) {
		this.ruoExpiredHours = ruoExpiredHours;
	}
	public boolean isAllowMDSuspend() {
		return allowMDSuspend;
	}
	public void setAllowMDSuspend(boolean allowMDSuspend) {
		this.allowMDSuspend = allowMDSuspend;
	}
	public boolean isAllowRUOSuspend() {
		return allowRUOSuspend;
	}
	public void setAllowRUOSuspend(boolean allowRUOSuspend) {
		this.allowRUOSuspend = allowRUOSuspend;
	}
	public boolean isAllowMixedScan() {
		return allowMixedScan;
	}
	public void setAllowMixedScan(boolean allowMixedScan) {
		this.allowMixedScan = allowMixedScan;
	}
	public int getVersion() {
		return version;
	}
	public void setVersion(int version) {		
		this.version = version;
	}
	//#504 - [CR20190417-2.10.26] 新增 View 欄位，此值設定Quick Read ，定性，定量對well 範圍之設定
	public int getGenericRadius() {
		return genericRadius;
	}
	public void setGenericRadius(int genericRadius) {
		this.genericRadius = genericRadius;
	}
	public int getQuantitativeRadius() {
		return quantitativeRadius;
	}
	public void setQuantitativeRadius(int quantitativeRadius) {
		this.quantitativeRadius = quantitativeRadius;
	}
	//#505 - [CR20190417-2.10.27] 新增 Well Position Calibration Criterion欄位，此值設定做Well Position校正 時，判斷成功或失敗的標準
	public int getA1CalibOffsetX() {
		return a1CalibOffsetX;
	}
	public void setA1CalibOffsetX(int a1CalibOffsetX) {
		this.a1CalibOffsetX = a1CalibOffsetX;
	}
	public int getA1CalibOffsetY() {
		return a1CalibOffsetY;
	}
	public void setA1CalibOffsetY(int a1CalibOffsetY) {
		this.a1CalibOffsetY = a1CalibOffsetY;
	}
	//#507 - [CR20190417-2.10.29]新增 Bead Combination Similarity Rate 欄位，可設定Kit Enc比對Bead 組合之相似度，若大於此相似度，則判定此well與此Kit Enc 是匹配成功。
	public int getKitEncMatchRate() {
		return kitEncMatchRate;
	}
	public void setKitEncMatchRate(int kitEncMatchRate) {
		this.kitEncMatchRate = kitEncMatchRate;
	}
	//#506 - [CR20190417-2.10.28] 新增 Server Image File Location 欄位，可設定Server 放置實驗產生照片之檔案路徑
	public String getDataLocation() {
		return this.dataLocation;
	}
	public void setDataLocation(String dataLocation) {
		this.dataLocation = dataLocation;
	}
	//#524 - [CR20190417] 新的 Kit Enc Parser  包含多組target 及 bead 組成欄位
	public int getLowBeadCount() {
		return lowBeadCount;
	}
	public void setLowBeadCount(int lowBeadCount) {
		this.lowBeadCount = lowBeadCount;
	}
	public String getTempLocation() {
		return tempLocation;
	}
	public void setTempLocation(String tempLocation) {
		this.tempLocation = tempLocation;
	}
	

}
