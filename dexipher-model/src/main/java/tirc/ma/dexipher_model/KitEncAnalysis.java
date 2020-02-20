package tirc.ma.dexipher_model;

import java.util.HashSet;
import java.util.Set;

import tirc.tool.rdbasst.ValueObject;

public class KitEncAnalysis extends ValueObject{
	private String id;
	private KitEnc kitEnc;
	private Set<Integer> wellIdxSet = new HashSet<Integer>();
	private Set<Integer> autoMappingWellIdxSet = new HashSet<Integer>();
	private int sampleCount = 0;
	private int pcCount = 0;
	private int ncCount = 0;
	private int standardCount = 0;
	private int controlCount = 0;
	private boolean complete = false;
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public Set<Integer> getWellIdxSet() {
		return wellIdxSet;
	}
	public void setWellIdxSet(Set<Integer> wellIdxSet) {
		this.wellIdxSet = wellIdxSet;
	}
	public int getSampleCount() {
		return sampleCount;
	}
	public void setSampleCount(int sampleCount) {
		this.sampleCount = sampleCount;
	}
	public int getPcCount() {
		return pcCount;
	}
	public void setPcCount(int pcCount) {
		this.pcCount = pcCount;
	}
	public int getNcCount() {
		return ncCount;
	}
	public void setNcCount(int ncCount) {
		this.ncCount = ncCount;
	}
	public int getStandardCount() {
		return standardCount;
	}
	public void setStandardCount(int standardCount) {
		this.standardCount = standardCount;
	}
	public int getControlCount() {
		return controlCount;
	}
	public void setControlCount(int controlCount) {
		this.controlCount = controlCount;
	}
	public boolean isComplete() {
		return complete;
	}
	public void setComplete(boolean complete) {
		this.complete = complete;
	}
	public Set<Integer> getAutoMappingWellIdxSet() {
		return autoMappingWellIdxSet;
	}
	public void setAutoMappingWellIdxSet(Set<Integer> autoMappingWellIdxSet) {
		this.autoMappingWellIdxSet = autoMappingWellIdxSet;
	}
	public KitEnc getKitEnc() {
		return kitEnc;
	}
	public void setKitEnc(KitEnc kitEnc) {
		this.kitEnc = kitEnc;
	}	
}
