package tirc.ma.service.model;

import java.time.LocalDateTime;

public class PreLicense {
	private String creator;
	private String company;
	private String uuid;
	private String swName;
	private String swVersion;
	private String type;
	private int number;
	private int index;
	private LocalDateTime date;
	
	public PreLicense() {
	}
	
	public String getCreator() {
		return creator;
	}
	public void setCreator(String creator) {
		this.creator = creator;
	}
	public String getCompany() {
		return company;
	}
	public void setCompany(String company) {
		this.company = company;
	}
	public LocalDateTime getDate() {
		return date;
	}
	public void setDate(LocalDateTime date) {
		this.date = date;
	}
	public String getUuid() {
		return uuid;
	}
	public void setUuid(String uuid) {
		this.uuid = uuid;
	}
	public String getSwVersion() {
		return swVersion;
	}
	public void setSwVersion(String version) {
		this.swVersion = version;
	}
	public int getNumber() {
		return number;
	}
	public void setNumber(int i) {
		this.number = i;
	}
	public int getIndex() {
		return index;
	}
	public void setIndex(int index) {
		this.index = index;
	}

	public void setSwName(String swName) {
		this.swName = swName;
	}
	public String getSwName() {
		return this.swName;
	}

	public void setType(String type) {
		this.type = type;
	}
	public String getType() {
		return this.type;
	}
}
