package tirc.ma.dexipher_model;

import java.time.LocalDateTime;
import java.util.List;

import tirc.tool.rdbasst.ValueObject;

public class Assay extends ValueObject {
	private String id ;
	private String rawAssayId ;
	private int sn ;
	private EAnalyzerType analyzerType ;
	private String analyzerID ;
	private String creatorID ;
	private String creatorName ;
	private String createdTS;
	private List<AssaySample> assaySamples;
	private RawAssay rawAssay ;
	private EAssayStatus status ;

	public RawAssay getRawAssay() {
		return rawAssay;
	}
	public void setRawAssay(RawAssay rawAssay) {
		this.rawAssay = rawAssay;
	}
	public String getRawAssayId() {
		return rawAssayId;
	}
	public void setRawAssayId(String rawAssayId) {
		this.rawAssayId = rawAssayId;
	}
	public EAssayStatus getStatus() {
		return status;
	}
	public void setStatus(EAssayStatus status) {
		this.status = status;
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
	public int getSn() {
		return sn;
	}
	public void setSn(int sn) {
		this.sn = sn;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public EAnalyzerType getAnalyzerType() {
		return analyzerType;
	}
	public void setAnalyzerType(EAnalyzerType analyzerType) {
		this.analyzerType = analyzerType;
	}
	public String getAnalyzerID() {
		return analyzerID;
	}
	public void setAnalyzerID(String analyzerID) {
		this.analyzerID = analyzerID;
	}
	public List<AssaySample> getAssaySamples() {
		return assaySamples;
	}
	public void setAssaySamples(List<AssaySample> assaySamples) {
		this.assaySamples = assaySamples;
	}


}
