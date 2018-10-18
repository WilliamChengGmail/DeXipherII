package tirc.ma.dexipher_model;

public class AssayAbstract  {
	private String rawAssayID ;
	private String assayName ;
	private String createdTS ;
	private String assayID ;
	private int assaySN ;
	private EAnalyzerType analyzerType ;
	private String protocolID ;
	private EProtocolType protocolType ;
	private String protocolName ;
	private String kitID ;
	private String kitName ;
	private String owner ;
	private String dataGroup ;
	private EAssayStatus status;
	private boolean writable;
	private int sampleNumber;
	
	public EAssayStatus getStatus() {
		return status;
	}
	public void setStatus(EAssayStatus status) {
		this.status = status;
	}
	public String toString() {
		return "rawAssayID=" + rawAssayID
				+", assayName=" + assayName
				+", createdTS=" + createdTS
				+", assayID=" + assayID
				+", assaySN=" + assaySN
				+", analyzerType=" + analyzerType
				+", protocolID=" + protocolID
				+", protocolType=" + protocolType
				+", protocolName=" + protocolName
				+", kitID=" + kitID
				+", kitName=" + kitName
				+", owner=" + owner
				+", dataGroup" + dataGroup
				+", writable" + writable
				;
	}
	public String getRawAssayID() {
		return rawAssayID;
	}
	public void setRawAssayID(String rawAssayID) {
		this.rawAssayID = rawAssayID;
	}
	public String getAssayName() {
		return assayName;
	}
	public void setAssayName(String assayName) {
		this.assayName = assayName;
	}
	public String getCreatedTS() {
		return createdTS;
	}
	public void setCreatedTS(String createdTS) {
		this.createdTS = createdTS;
	}
	public String getAssayID() {
		return assayID;
	}
	public void setAssayID(String assayID) {
		this.assayID = assayID;
	}
	public int getAssaySN() {
		return assaySN;
	}
	public void setAssaySN(int assaySN) {
		this.assaySN = assaySN;
	}
	public EAnalyzerType getAnalyzerType() {
		return analyzerType;
	}
	public void setAnalyzerType(EAnalyzerType analyzerType) {
		this.analyzerType = analyzerType;
	}
	public String getProtocolID() {
		return protocolID;
	}
	public void setProtocolID(String protocolID) {
		this.protocolID = protocolID;
	}
	public EProtocolType getProtocolType() {
		return protocolType;
	}
	public void setProtocolType(EProtocolType protocolType) {
		this.protocolType = protocolType;
	}
	public String getProtocolName() {
		return protocolName;
	}
	public void setProtocolName(String protocolName) {
		this.protocolName = protocolName;
	}
	public String getKitID() {
		return kitID;
	}
	public void setKitID(String kitID) {
		this.kitID = kitID;
	}
	public String getKitName() {
		return kitName;
	}
	public void setKitName(String kitName) {
		this.kitName = kitName;
	}
	public String getOwner() {
		return owner;
	}
	public void setOwner(String owner) {
		this.owner = owner;
	}
	public String getDataGroup() {
		return dataGroup;
	}
	public void setDataGroup(String dataGroup) {
		this.dataGroup = dataGroup;
	}
	public boolean isWritable() {
		return writable;
	}
	public void setWritable(boolean writable) {
		this.writable = writable;
	}
	public int getSampleNumber() {
		return sampleNumber;
	}
	public void setSampleNumber(int sampleNumber) {
		this.sampleNumber = sampleNumber;
	}

}
