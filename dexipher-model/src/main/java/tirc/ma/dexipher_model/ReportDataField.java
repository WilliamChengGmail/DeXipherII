package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.ValueObject;

public class ReportDataField extends ValueObject {
	private Boolean wellType = true ;
	private Boolean piCodeNo = true ;
	private Boolean well = true ;
	private Boolean sampleDesc = true ;  //patient id
	private Boolean microDiscCount = true ;
	private Boolean mfi = true ;
	
	//#492 - [CR20190417-2.10.15]	修改 Raw Data Field Enable 預設值 皆為False
	private Boolean microDiscType = false ; //#382: [CR20190104-7#4]UserTab中raw data field enable中MicroDisc Type參數，預設值設為不顯示
	private Boolean microDiscDesc = false ;
	private Boolean mfi_sd = false ;
	private Boolean mfi_cv = false ;
	private Boolean frameID = false;
	private Boolean frameSeq = false ;
	private Boolean specimenID = false ;
	private Boolean cancerType = false ;
	private Boolean patientName = false ;
	private Boolean patientDOB = false ;
	private Boolean dilution = false;
	private Boolean scanType = false; //#382: [CR20190104-7#4]UserTab中raw data field enable中Scan Type參數，預設值設為不顯示
	//#492 - [CR20190417-2.10.15]	修改 Raw Data Field Enable 預設值 皆為False

	public Boolean getWellType() {
		return wellType;
	}
	public void setWellType(Boolean wellType) {
		this.wellType = wellType;
	}
	public Boolean getPiCodeNo() {
		return piCodeNo;
	}
	public void setPiCodeNo(Boolean piCodeNo) {
		this.piCodeNo = piCodeNo;
	}
	public Boolean getWell() {
		return well;
	}
	public void setWell(Boolean well) {
		this.well = well;
	}
	public Boolean getSampleDesc() {
		return sampleDesc;
	}
	public void setSampleDesc(Boolean sampleDesc) {
		this.sampleDesc = sampleDesc;
	}
	public Boolean getMicroDiscCount() {
		return microDiscCount;
	}
	public void setMicroDiscCount(Boolean microDiscCount) {
		this.microDiscCount = microDiscCount;
	}
	public Boolean getMfi() {
		return mfi;
	}
	public void setMfi(Boolean mfi) {
		this.mfi = mfi;
	}
	public Boolean getMfi_sd() {
		return mfi_sd;
	}
	public void setMfi_sd(Boolean mfi_sd) {
		this.mfi_sd = mfi_sd;
	}
	public Boolean getMfi_cv() {
		return mfi_cv;
	}
	public void setMfi_cv(Boolean mfi_cv) {
		this.mfi_cv = mfi_cv;
	}
	public Boolean getMicroDiscType() {
		return microDiscType;
	}
	public void setMicroDiscType(Boolean microDiscType) {
		this.microDiscType = microDiscType;
	}
	public Boolean getMicroDiscDesc() {
		return microDiscDesc;
	}
	public void setMicroDiscDesc(Boolean microDiscDesc) {
		this.microDiscDesc = microDiscDesc;
	}
	public Boolean getFrameID() {
		return frameID;
	}
	public void setFrameID(Boolean frameID) {
		this.frameID = frameID;
	}
	public Boolean getFrameSeq() {
		return frameSeq;
	}
	public void setFrameSeq(Boolean frameSeq) {
		this.frameSeq = frameSeq;
	}
	public Boolean getSpecimenID() {
		return specimenID;
	}
	public void setSpecimenID(Boolean specimenID) {
		this.specimenID = specimenID;
	}
	public Boolean getCancerType() {
		return cancerType;
	}
	public void setCancerType(Boolean cancerType) {
		this.cancerType = cancerType;
	}
	public Boolean getPatientName() {
		return patientName;
	}
	public void setPatientName(Boolean patientName) {
		this.patientName = patientName;
	}
	public Boolean getPatientDOB() {
		return patientDOB;
	}
	public void setPatientDOB(Boolean patientDOB) {
		this.patientDOB = patientDOB;
	}
	public Boolean getDilution() {
		return dilution;
	}
	public void setDilution(Boolean dilution) {
		this.dilution = dilution;
	}
	public Boolean getScanType() {
		return scanType;
	}
	public void setScanType(Boolean scanType) {
		this.scanType = scanType;
	}
	
}
