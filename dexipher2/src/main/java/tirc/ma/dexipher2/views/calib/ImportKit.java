package tirc.ma.dexipher2.views.calib;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class ImportKit {

	private String ID;
	private BooleanProperty Selected;
	private StringProperty  ImportTime;
	private StringProperty  ExpirationDate;
	private StringProperty 	KitName;
	private StringProperty 	LotNumber;
	
	public ImportKit() {
		ID = new String();
		Selected = new SimpleBooleanProperty(false);
		ImportTime = new SimpleStringProperty("");
		ExpirationDate = new SimpleStringProperty("");
		KitName = new SimpleStringProperty("");
		LotNumber = new SimpleStringProperty("");
	}
	
	public String getID() {
		return ID;
	}
	public void setID(String id) {
		ID = id;
	}
	
	public Boolean getSelected() {
		return Selected.get();
	}
	public void setSelected(Boolean value) {
		Selected.set(value);
	}
	public BooleanProperty SelectedProperty() {
		return Selected;
	}
	
	public String getImportTime() {
		return ImportTime.get();
	}
	public void setImportTime(String localDateTime) {
		ImportTime.set(localDateTime);
	}
	public StringProperty ImportTimeProperty() {
		return ImportTime;
	}
	
	public String getExpirationDate() {
		return ExpirationDate.get();
	}
	public void setExpirationDate(String localDateTime) {
		ExpirationDate.set(localDateTime);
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
	
	public String getLotNumber() {
		return LotNumber.get();
	}
	public void setLotNumber(String number) {
		LotNumber.set(number);
	}
	public StringProperty LotNumberProperty() {
		return LotNumber;
	}
}
