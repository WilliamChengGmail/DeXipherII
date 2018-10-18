package tirc.ma.dexipher_model;

import java.util.List;
import java.util.Map;
import java.util.Set;

import tirc.tool.rdbasst.ValueObject;

public class KitEncCandidate extends ValueObject{
	String id;
	String assayId;
	private EAssayWellType wellType ;
	private int wellSN ;
	private ERecognitionVersion version;
	
	Set<String> kitEncIdSet;
	Set<Integer> sampleIdxSet;
	Set<String> comparisonSet;
	Set<Integer> wellIdxSet;
	List<KitEnc> kitEncList;
	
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
	public Set<String> getKitEncIdSet() {
		return kitEncIdSet;
	}
	public void setKitEncIdSet(Set<String> kitEncIdSet) {
		this.kitEncIdSet = kitEncIdSet;
	}
	public Set<Integer> getSampleIdxSet() {
		return sampleIdxSet;
	}
	public void setSampleIdxSet(Set<Integer> sampleIdxSet) {
		this.sampleIdxSet = sampleIdxSet;
	}
	public Set<String> getComparisonSet() {
		return comparisonSet;
	}
	public void setComparisonSet(Set<String> comparisonSet) {
		this.comparisonSet = comparisonSet;
	}
	public Set<Integer> getWellIdxSet() {
		return wellIdxSet;
	}
	public void setWellIdxSet(Set<Integer> wellIdxSet) {
		this.wellIdxSet = wellIdxSet;
	}
	public List<KitEnc> getKitEncList() {
		return kitEncList;
	}
	public void setKitEncList(List<KitEnc> kitEncList) {
		this.kitEncList = kitEncList;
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
	public ERecognitionVersion getVersion() {
		return version;
	}
	public void setVersion(ERecognitionVersion version) {
		this.version = version;
	}
}
