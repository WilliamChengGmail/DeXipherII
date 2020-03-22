package tirc.ma.dexipher2.views.info;

import java.time.LocalDateTime;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class LogInfo {

	private ObjectProperty<LocalDateTime> time;
	private StringProperty 	ID;
	private StringProperty 	ReaderSN;
	private StringProperty 	SoftwareSN;
	private StringProperty 	Type;
	private StringProperty 	UserName;
	private StringProperty 	Source;
	private StringProperty 	SourceID;
	private StringProperty 	Action;
	private StringProperty 	Detail;

	public LogInfo() {
		
		time = new SimpleObjectProperty<>();
		ID = new SimpleStringProperty();
		ReaderSN = new SimpleStringProperty("");
		SoftwareSN = new SimpleStringProperty("");
		Type = new SimpleStringProperty("");
		UserName = new SimpleStringProperty("");
		Source = new SimpleStringProperty("");
		SourceID = new SimpleStringProperty("");
		Action = new SimpleStringProperty("");
		Detail = new SimpleStringProperty("");

	}
	
	public ObjectProperty<LocalDateTime> timeProperty() {
		return time;
	}
	
	public String getID() {
		return ID.get();
	}
	public void setID(String id) {
		ID.set(id);
	}
	public StringProperty IDProperty() {
		return ID;
	}
	
	public String getReaderSN() {
		return ReaderSN.get();
	}
	public void setReaderSN(String sn) {
		ReaderSN.set(sn);
	}
	public StringProperty ReaderSNProperty() {
		return ReaderSN;
	}
	
	public String getSoftwareSN() {
		return SoftwareSN.get();
	}
	public void setSoftwareSN(String sn) {
		SoftwareSN.set(sn);
	}
	public StringProperty SoftwareSNProperty() {
		return SoftwareSN;
	}
	
	public String getType() {
		return Type.get();
	}
	//#602 - 視窗多國語系修改
	public void setType(StringProperty type) {
		this.Type = type;
	}
	public StringProperty TypeProperty() {
		return Type;
	}
	
	public String getUserName() {
		return UserName.get();
	}
	public void setUserName(String name) {
		UserName.set(name);
	}
	public StringProperty UserNameProperty() {
		return UserName;
	}
	
	public String getSource() {
		return Source.get();
	}
	//#602 - 視窗多國語系修改
	public void setSource(StringProperty source) {
		this.Source = source;
	}
	public StringProperty SourceProperty() {
		return Source;
	}
	
	public String getSourceID() {
		return SourceID.get();
	}
	public void setSourceID(String id) {
		SourceID.set(id);
	}
	public StringProperty SourceIDProperty() {
		return SourceID;
	}
	
	public String getAction() {
		return Action.get();
	}
	//#602 - 視窗多國語系修改
	public void setAction(StringProperty action) {
		this.Action = action;
	}
	public StringProperty ActionProperty() {
		return Action;
	}
	
	public String getDetail() {
		return Detail.get();
	}
	public void setDetail(StringProperty detail) {
		this.Detail = detail;
	}
	public StringProperty DetailProperty() {
		return Detail;
	}
	
}
