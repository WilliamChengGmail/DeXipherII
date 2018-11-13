package tirc.ma.dexipher2.views.calib;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.FloatProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleFloatProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class CalibrationHistory {

	private BooleanProperty Selected;
	private StringProperty  Time;
	private StringProperty 	KitName;
	private StringProperty 	LotNumber;
	private FloatProperty 	Factor;
	private IntegerProperty 	Blank;
	
	public CalibrationHistory() {
		Selected = new SimpleBooleanProperty(false);
		Time = new SimpleStringProperty("");
		KitName = new SimpleStringProperty("");
		LotNumber = new SimpleStringProperty("");
		Factor = new SimpleFloatProperty();
		Blank = new SimpleIntegerProperty();
	}
	
	public CalibrationHistory(String calibraTime, String Kit_Name, String LotNo, float CalibraFactor, int CalibraBlank) {
		Selected = new SimpleBooleanProperty(false);
		Time = new SimpleStringProperty(calibraTime);
		KitName = new SimpleStringProperty(Kit_Name);
		LotNumber = new SimpleStringProperty(LotNo);
		Factor = new SimpleFloatProperty(CalibraFactor);
		Blank = new SimpleIntegerProperty(CalibraBlank);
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
	
	public String getTime() {
		return Time.get();
	}
	public void setTime(String localDateTime) {
		Time.set(localDateTime);
	}
	public StringProperty TimeProperty() {
		return Time;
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
	
	public float getFactor() {
		return Factor.get();
	}
	public void setFactor(float factor) {
		Factor.set(factor);
	}
	public FloatProperty FactorProperty() {
		return Factor;
	}
	
	public int getBlank() {
		return Blank.get();
	}
	public void setBlank(int blank) {
		Blank.set(blank);
	}
	public IntegerProperty BlankProperty() {
		return Blank;
	}
}
