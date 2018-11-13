package tirc.ma.dexipher2.views.setting;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class KitEncInfo {

	private StringProperty 	ImportTime;
	private StringProperty 	ExpirationDate;
	private StringProperty 	KitName;
	private StringProperty 	LotNo;
	private StringProperty  version;  //#365 - support v7 kitEnc
	
	public KitEncInfo() {
		
		ImportTime = new SimpleStringProperty("");
		ExpirationDate = new SimpleStringProperty();
		KitName = new SimpleStringProperty("");
		LotNo = new SimpleStringProperty("");
		version = new SimpleStringProperty(""); //#365 - support v7 kitEnc
		
	}
	
	public String getImportTime() {
		return ImportTime.get();
	}
	public void setImportTime(String time) {
		ImportTime.set(time);
	}
	public StringProperty ImportTimeProperty() {
		return ImportTime;
	}
	
	public String getExpirationDate() {
		return ExpirationDate.get();
	}
	public void setExpirationDate(String date) {
		ExpirationDate.set(date);
	}
	public StringProperty ExpirationDateProperty() {
		return ExpirationDate;
	}
	
	public String getKitName() {
		return KitName.get();
	}
	public void setKitName(String name) {
		KitName.set(name);
	}
	public StringProperty KitNameProperty() {
		return KitName;
	}
	
	public String getLotNo() {
		return LotNo.get();
	}
	public void setLotNo(String lot) {
		LotNo.set(lot);
	}
	public StringProperty LotNoProperty() {
		return LotNo;
	}
	 //#365 - support v7 kitEnc
	public StringProperty versionProperty() {
		return this.version;
	}
}
