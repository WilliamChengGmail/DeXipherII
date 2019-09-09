package tirc.ma.dexipher2.views.calib;

import java.time.LocalDate;
import java.time.LocalDateTime;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class ImportKit {

	private String ID;
	private BooleanProperty Selected;
	private ObjectProperty<LocalDateTime>  importedTime;
	private ObjectProperty<LocalDate>  expirationDate;
	private StringProperty 	KitName;
	private StringProperty 	LotNumber;
	
	public ImportKit() {
		ID = new String();
		Selected = new SimpleBooleanProperty(false);
		importedTime = new SimpleObjectProperty<>();
		expirationDate = new SimpleObjectProperty<>();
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
	
	public LocalDateTime getImportedTime() {
		return importedTime.get();
	}
	public void setImportedTime(LocalDateTime localDateTime) {
		importedTime.set(localDateTime);
	}
	public ObjectProperty<LocalDateTime> importedTimeProperty() {
		return importedTime;
	}
	
	public LocalDate getExpirationDate() {
		return expirationDate.get();
	}
	public void setExpirationDate(LocalDate localDateTime) {
		expirationDate.set(localDateTime);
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
