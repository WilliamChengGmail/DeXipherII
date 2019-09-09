package tirc.ma.dexipher2.views.setting;

import java.time.LocalDate;
import java.time.LocalDateTime;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class KitEncInfo {

	private ObjectProperty<LocalDateTime> importedTime;
	private ObjectProperty<LocalDate> expirationDate;
	private StringProperty 	KitName;
	private StringProperty 	LotNo;
	private StringProperty  version;  //#365 - support v7 kitEnc
	
	public KitEncInfo() {
		
		importedTime = new SimpleObjectProperty<>();
		expirationDate = new SimpleObjectProperty<>();
		KitName = new SimpleStringProperty("");
		LotNo = new SimpleStringProperty("");
		version = new SimpleStringProperty(""); //#365 - support v7 kitEnc
		
	}
	
	public LocalDateTime getImportedTime() {
		return importedTime.get();
	}
	public void setImportedTime(LocalDateTime time) {
		importedTime.set(time);
	}
	public ObjectProperty<LocalDateTime> importedTimeProperty() {
		return importedTime;
	}
	
	public LocalDate getExpirationDate() {
		return expirationDate.get();
	}
	public void setExpirationDate(LocalDate date) {
		expirationDate.set(date);
	}
	public ObjectProperty<LocalDate> expirationDateProperty() {
		return expirationDate;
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
