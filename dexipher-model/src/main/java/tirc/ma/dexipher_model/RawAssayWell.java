package tirc.ma.dexipher_model;

import java.util.List;
import java.util.Map;

import tirc.tool.rdbasst.ValueObject;

public class RawAssayWell extends ValueObject {
	private String id ;
	private String rawAssayId ;
	private int wellIdx ;
	private EAssayWellStatus status = EAssayWellStatus.PREPARE;
	private String updatedTS;
	private String description;
	private Map<String, Bead> beads ;
	private ERecognitionVersion version = ERecognitionVersion.NONE;
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getRawAssayId() {
		return rawAssayId;
	}
	public void setRawAssayId(String rawAssayId) {
		this.rawAssayId = rawAssayId;
	}
	public int getWellIdx() {
		return wellIdx;
	}
	public void setWellIdx(int wellIdx) {
		this.wellIdx = wellIdx;
	}
	public EAssayWellStatus getStatus() {
		return status;
	}
	public void setStatus(EAssayWellStatus status) {
		this.status = status;
	}
	public Map<String, Bead> getBeads() {
		return beads;
	}
	public void setBeads(Map<String, Bead> beads) {
		this.beads = beads;
	}
	public String getUpdatedTS() {
		return updatedTS;
	}
	public void setUpdatedTS(String updatedTS) {
		this.updatedTS = updatedTS;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}
	public ERecognitionVersion getVersion() {
		return version;
	}
	public void setVersion(ERecognitionVersion version) {
		this.version = version;
	}
}
