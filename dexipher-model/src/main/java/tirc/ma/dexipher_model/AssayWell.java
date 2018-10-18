package tirc.ma.dexipher_model;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

import tirc.tool.rdbasst.ValueObject;

public class AssayWell extends ValueObject {
	private String id ;
	private String assayId ;
	private String assaySampleId ;
	private int wellIdx ;
	private EAssayWellStatus status ;
	private String description;
	private Map<String, List<Bead>> beads ;
	private ERecognitionVersion version;

	public Map<String, List<Bead>> getBeads() {
		return beads;
	}
	public void setBeads(Map<String, List<Bead>> beads) {
		this.beads = beads;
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
	public String getAssaySampleId() {
		return assaySampleId;
	}
	public void setAssaySampleId(String assaySampleId) {
		this.assaySampleId = assaySampleId;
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
