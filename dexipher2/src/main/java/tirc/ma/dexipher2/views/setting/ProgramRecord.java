package tirc.ma.dexipher2.views.setting;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class ProgramRecord {

	private StringProperty ProgramName;
	private StringProperty FunctionName;
	private StringProperty Description;
	private BooleanProperty Value;
	
	public ProgramRecord() {
		ProgramName = new SimpleStringProperty("");
		FunctionName = new SimpleStringProperty("");
		Description = new SimpleStringProperty("");
		Value = new SimpleBooleanProperty(false);
	}
	
	// Program Name
	public String getProgramName() {
		return ProgramName.get();
	}
	public void setProgramName(String name) {
		ProgramName.set(name);
	}
	public StringProperty ProgramNameProperty() {
		return ProgramName;
	}
	
	// Function Name
	public String getFunctionName() {
		return FunctionName.get();
	}
	public void setFunctionName(String name) {
		FunctionName.set(name);
	}
	public StringProperty FunctionNameProperty() {
		return FunctionName;
	}
	
	// Description
	public String getDescription() {
		return Description.get();
	}
	public void setDescription(String desc) {
		Description.set(desc);
	}
	public StringProperty DescriptionProperty() {
		return Description;
	}

	// Value
	public Boolean getValue() {
		return Value.get();
	}
	public void setValue(Boolean flag) {
		Value.set(flag);
	}
	public BooleanProperty ValueProperty() {
		return Value;
	}
}
