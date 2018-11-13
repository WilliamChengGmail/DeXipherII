package tirc.ma.dexipher2.views.panel;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import tirc.ma.dexipher_model.EBeadType;

public class PanelInfo {

	private StringProperty Code;
	private StringProperty Type;
	private StringProperty Description;
	private EBeadType TypeCode;
	
	public PanelInfo() {
		Code = new SimpleStringProperty("");
		Type = new SimpleStringProperty("");
		Description = new SimpleStringProperty("");
	}
	
	public String getCode() {
		return Code.get();
	}
	public void setCode(String code) {
		Code.set(code);
	}
	public StringProperty CodeProperty() {
		return Code;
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
	
	public String getDescription() {
		return Description.get();
	}
	public void setDescription(String desc) {
		Description.set(desc);
	}
	public StringProperty DescriptionProperty() {
		return Description;
	}
	
	public void setTypeCode(EBeadType type) {
		TypeCode = type;
	}
	public EBeadType getTypeCode() {
		return TypeCode;
	}
}
