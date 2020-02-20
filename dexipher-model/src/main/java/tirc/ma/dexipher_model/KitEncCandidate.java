package tirc.ma.dexipher_model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import tirc.tool.rdbasst.ValueObject;

public class KitEncCandidate extends ValueObject{
	private String id;
	private EAssayWellType wellType ;
	private int wellSN ;
	private ERecognitionVersion version;
	private Set<String> kitEncIdSet = new HashSet<String>();
	private Set<Integer> sampleIdxSet = new HashSet<Integer>();
	private Set<Integer> wellIdxSet = new HashSet<Integer>();
	private List<KitEnc> kitEncList = new ArrayList<KitEnc>();
	private Map<String, Integer> scoreMap = new HashMap<String, Integer>();
	private String specimenId;
	private String mappingKitEncId;
	
	public Map<String, Integer> getScoreMap() {
		return scoreMap;
	}
	public void setScoreMap(Map<String, Integer> scoreMap) {
		this.scoreMap = scoreMap;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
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
	public String getSpecimenId() {
		return specimenId;
	}
	public void setSpecimenId(String specimenId) {
		this.specimenId = specimenId;
	}
	public String getMappingKitEncId() {
		return mappingKitEncId;
	}
	public void setMappingKitEncId(String mappingKitEncId) {
		this.mappingKitEncId = mappingKitEncId;
	}
}
