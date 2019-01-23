package tirc.ma.dexipher2.views.setting;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class PiCodeInfo {

	private StringProperty 	ID;
	private StringProperty 	MaskId;
	private StringProperty 	MaskGroup;
	
	public PiCodeInfo() {
		ID = new SimpleStringProperty("");
		MaskId = new SimpleStringProperty("");
		MaskGroup = new SimpleStringProperty("");
	}
	
	public String getBeadCode() {
		return ID.get();
	}
	public void setID(String id) {
		ID.set(id);
	}
	public StringProperty IDProperty() {
		return ID;
	}
	
	public String getMaskId() {
		return MaskId.get();
	}
	public void setMaskId(String id) {
		MaskId.set(id);
	}
	public StringProperty MaskIdProperty() {
		return MaskId;
	}
	
	public String getMaskGroup() {
		return MaskGroup.get();
	}
	public void setMaskGroup(String group) {
		MaskGroup.set(group);
	}
	public StringProperty MaskGroupProperty() {
		return MaskGroup;
	}
}
