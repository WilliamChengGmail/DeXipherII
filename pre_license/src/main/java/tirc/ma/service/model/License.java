package tirc.ma.service.model;

import java.time.LocalDateTime;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class License {

	public static String[] LICENSE_TYPES = { 
			"MD",
			"RUO"
			};
	public static String[] SOFTWARE_NAMES = {
 			"DeXipherII"
	};
	
	private StringProperty swName;
	private StringProperty swVersion;

	private StringProperty type;
	private ObjectProperty<LocalDateTime> date;
	
	private StringProperty creator;
	private StringProperty company;
	private IntegerProperty number;
	
	public License(String creator,String company) {
		this.creator  = new SimpleStringProperty(creator);
		this.company = new SimpleStringProperty(company);
		
		this.swName = new SimpleStringProperty(SOFTWARE_NAMES[0]);
		this.type = new SimpleStringProperty(LICENSE_TYPES[0]);

		this.swVersion = new SimpleStringProperty("1.*.*.*");
		this.date = new SimpleObjectProperty<LocalDateTime>(LocalDateTime.now());
		
		this.number = new SimpleIntegerProperty(1);
	}
	
	public String getSwName() {
		return swName.get();
	}
	public void setSwName(String name) {
		swName.set(name);
	}
	public StringProperty swNameProperty() {
		return swName;
	}
	
	public String getSwVersion() {
		return swVersion.get();
	}
	public void setSwVersion(String ver) {
		swVersion.set(ver);
	}
	public StringProperty swVersionProperty() {
		return swVersion;
	}
	
	public int getNumber() {
		return number.get();
	}
	public void setNumber(int num) {
		this.number.set(num);
	}
	public IntegerProperty numberProperty() {
		return this.number;
	}
	
	public String getType() {
		return type.get();
	}
	public void setType(String type) {
		this.type.set(type);
	}
	public StringProperty typeProperty() {
		return type;
	}
	
	public LocalDateTime getDate() {
		return date.get();
	}
	public void setDate(LocalDateTime localDateTime) {
		date.set(localDateTime);
	}
	public ObjectProperty<LocalDateTime> dateProperty() {
		return date;
	}
	
	public String getCreator() {
		return creator.get();
	}
	public void setCreator(String creator) {
		this.creator.set(creator);
	}
	public StringProperty creatorProperty() {
		return this.creator;
	}

	public String getCompany() {
		return company.get();
	}
	public void setCompany(String company) {
		this.company.set(company);
	}
	public StringProperty companyProperty() {
		return this.company;
	}
	
	
	
 }
