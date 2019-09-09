package tirc.ma.dexipher_model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import tirc.tool.rdbasst.ValueObject;

public class AssaySample extends ValueObject {
	private String id ;
	private String assayId ;
	private EAssayWellType wellType ;
	private int wellSN ;
	private String sampleDesc ;
    private String patientName;
    private String patientDOB;
    private String cancerType;
    private String specimenId;
    private double dilution = 1; 
	private List<AssayWell> assayWells = new ArrayList<AssayWell>();

	public void addAssayWells( int... wellIdxs ) {
		for( int idx : wellIdxs ) {
			AssayWell assayWell = new AssayWell() ;
			assayWell.setWellIdx( idx );
			assayWells.add( assayWell ) ;
		}
	}

	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getAssayId() {
		return assayId;
	}
	public void setAssayId(String assayId) {
		this.assayId = assayId;
	}
	public EAssayWellType getWellType() {
		return wellType;
	}
	public void setWellType(EAssayWellType wellType) {
		this.wellType = wellType;
	}
	public int getWellSN() {
		return wellSN;
	}
	public void setWellSN(int wellSN) {
		this.wellSN = wellSN;
	}
	public String getSampleDesc() {
		return sampleDesc;
	}
	public void setSampleDesc(String sampleDesc) {
		this.sampleDesc = sampleDesc;
	}
	public List<AssayWell> getAssayWells() {
		return assayWells;
	}
	public void setAssayWells(List<AssayWell> assayWells) {
		this.assayWells = assayWells;
	}
	public String getPatientName() {
		return patientName;
	}
	public void setPatientName(String patientName) {
		this.patientName = patientName;
	}
	public String getPatientDOB() {
		if (null!=patientDOB) {
			int pos = patientDOB.indexOf(" ");
			if (pos>0) patientDOB = patientDOB.substring(0, pos);
		}
		return patientDOB;
	}
	public void setPatientDOB(String patientDOB) {
		this.patientDOB = patientDOB;
	}
	public String getCancerType() {
		return cancerType;
	}
	public void setCancerType(String cancerType) {
		this.cancerType = cancerType;
	}
	public String getSpecimenId() {
		return specimenId;
	}
	public void setSpecimenId(String specimenId) {
		this.specimenId = specimenId;
	}

	public double getDilution() {
		return dilution;
	}

	public void setDilution(double dilution) {
		this.dilution = dilution;
	}
}
