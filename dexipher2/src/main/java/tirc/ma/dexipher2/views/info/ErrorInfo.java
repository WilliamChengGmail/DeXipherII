package tirc.ma.dexipher2.views.info;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class ErrorInfo {

	private StringProperty 	ErrorCode;
	private StringProperty 	ErrorName;
	private StringProperty 	Resolution;
	
	public ErrorInfo() {
		ErrorCode = new SimpleStringProperty("");
		ErrorName = new SimpleStringProperty("");
		Resolution = new SimpleStringProperty("");
	}
	
	public String getErrorCode() {
		return ErrorCode.get();
	}
	public void setErrorCode(String code) {
		ErrorCode.set(code);
	}
	public StringProperty ErrorCodeProperty() {
		return ErrorCode;
	}
	
	public String getErrorName() {
		return ErrorName.get();
	}
	public void setErrorName(String name) {
		ErrorName.set(name);
	}
	public StringProperty ErrorNameProperty() {
		return ErrorName;
	}
	
	public String getResolution() {
		return Resolution.get();
	}
	public void setResolution(String desc) {
		Resolution.set(desc);
	}
	public StringProperty ResolutionProperty() {
		return Resolution;
	}
}
