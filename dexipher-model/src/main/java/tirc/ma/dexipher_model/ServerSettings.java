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
}
