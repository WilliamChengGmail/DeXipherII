package tirc.ma.dexipher2.tools;

import java.time.LocalDateTime;

import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class LicenseInfo {

	private StringProperty LicenseName;
	private StringProperty ID;
	private StringProperty SW_name;
	private StringProperty SW_version;
	private IntegerProperty Number;
	private StringProperty Type;
	private ObjectProperty<LocalDateTime> Date;
	
	public LicenseInfo() {
		this(null, null);
	}
	
	public LicenseInfo(String L_name,String ID_tmp) {
		this.LicenseName = new SimpleStringProperty(L_name);
		this.ID = new SimpleStringProperty(ID_tmp);
		
		this.SW_name = new SimpleStringProperty("DeXipher");
		this.SW_version = new SimpleStringProperty("2.0");
		this.Type = new SimpleStringProperty("MD");
		this.Number = new SimpleIntegerProperty(1);
		this.Date = new SimpleObjectProperty<LocalDateTime>(LocalDateTime.of(2018, 1, 1, 0, 0, 0));
	}
	
	public String getLicenseName() {
		return LicenseName.get();
	}
	public void setLicenseName(String name) {
		this.LicenseName.set(name);
	}
	public StringProperty LicenseNameProperty() {
		return LicenseName;
	}
	
	public String getID() {
		return ID.get();
	}
	public void setID(String ID_tmp) {
		ID.set(ID_tmp);
	}
	public StringProperty IDProperty() {
		return ID;
	}
	
	public String getSWName() {
		return SW_name.get();
	}
	public void setSWName(String name) {
		SW_name.set(name);
	}
	public StringProperty SwNameProperty() {
		return SW_name;
	}
	
	public String getSwVersion() {
		return SW_version.get();
	}
	public void setSwVersion(String ver) {
		SW_version.set(ver);
	}
	public StringProperty SwVersionProperty() {
		return SW_version;
	}
	
	public int getNumber() {
		return Number.get();
	}
	public void setNumber(int num) {
		Number.set(num);
	}
	public IntegerProperty NumberProperty() {
		return Number;
	}
	
	public String getType() {
		return Type.get();
	}
	public void setType(String type) {
		Type.set(type);
	}
	public StringProperty TypeProperty() {
		return Type;
	}
	
	@XmlJavaTypeAdapter(LocalDateTimeAdapter.class)
	public LocalDateTime getDate() {
		return Date.get();
	}
	public void setDate(LocalDateTime localDateTime) {
		Date.set(localDateTime);
	}
	public ObjectProperty<LocalDateTime> DateProperty() {
		return Date;
	}
}
