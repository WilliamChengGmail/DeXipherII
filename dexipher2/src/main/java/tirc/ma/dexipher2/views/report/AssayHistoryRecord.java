package tirc.ma.dexipher2.views.report;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.components.plate.SelectedItem;
import tirc.ma.dexipher2.tools.DateUtil;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.EAssayStatus;
import tirc.ma.dexipher_model.EProtocolType;

public class AssayHistoryRecord {

	private BooleanProperty Selected;
	private StringProperty 	AssayName;
	private IntegerProperty SerialNumber;
	private StringProperty	typeDesc;
	private StringProperty	ProtocolName;
	private StringProperty 	Owner;
	private StringProperty 	Group;
	private ObjectProperty<LocalDateTime> createdTime;
	
	private String AssayID;
	private String ProtocolID;
	private List<SelectedItem> ButtonSelected;
	private int SelectedWellNumber;
	private Boolean SelectChangeFlag;

	private EAnalyzerType analyzerType;
	private EProtocolType protocolType;
	private EAssayStatus  assayStatus;
	
	private boolean writable;
	private int sampleNumber;
	
	public AssayHistoryRecord() {
		Selected = new SimpleBooleanProperty(false);
		AssayName = new SimpleStringProperty("");
		SerialNumber = new SimpleIntegerProperty();
		typeDesc = new SimpleStringProperty("");
		ProtocolName = new SimpleStringProperty("");
		Owner = new SimpleStringProperty("");
		Group = new SimpleStringProperty("");
		createdTime = new SimpleObjectProperty<LocalDateTime>();
		
		AssayID = new String();
		ProtocolID = new String();
		
		SelectedWellNumber = 0;
		
		SelectChangeFlag = false;
		registSelectChange();
	}
	/****************************
	public AssayHistoryRecord(String assay_name, int sn, String type, String protocol,
			String owner, String group, String time,
			String rawassayid, String protocolid) 
	{
		Selected = new SimpleBooleanProperty(false);
		AssayName = new SimpleStringProperty(assay_name);
		SerialNumber = new SimpleIntegerProperty(sn);
		typeDesc = new SimpleStringProperty(type);
		ProtocolName = new SimpleStringProperty(protocol);
		Owner = new SimpleStringProperty(owner);
		Group = new SimpleStringProperty(group);
		CreateTime = new SimpleStringProperty(time);
		
		AssayID = new String(rawassayid);
		ProtocolID = new String(protocolid);
		
		SelectedWellNumber = 0;
		
		SelectChangeFlag = false;
		registSelectChange();
	}
	*********************************************/
	public Boolean getSelected() {
		return Selected.get();
	}
	public void setSelected(Boolean value) {
		Selected.set(value);
	}
	public BooleanProperty SelectedProperty() {
		return Selected;
	}
	
	public String getAssayName() {
		return AssayName.get();
	}
	public void setAssayName(String name) {
		AssayName.set(name);
	}
	public StringProperty AssayNameProperty() {
		return AssayName;
	}
	
	public int getSN() {
		return SerialNumber.get();
	}
	public void setSN(int number) {
		SerialNumber.set(number);
	}
	public IntegerProperty SNProperty() {
		return SerialNumber;
	}
	
	public String getTypeDesc() {
		return typeDesc.get();
	}
	public void setTypeDesc(String type) {
		this.typeDesc.set(type);
	}
	public StringProperty typeDescProperty() {
		return typeDesc;
	}
	
	public String getProtocolName() {
		return ProtocolName.get();
	}
	public void setProtocolName(String name) {
		ProtocolName.set(name);
	}
	public StringProperty ProtocolNameProperty() {
		return ProtocolName;
	}
	
	public String getOwner() {
		return Owner.get();
	}
	public void setOwner(String owner) {
		Owner.set(owner);
	}
	public StringProperty OwnerProperty() {
		return Owner;
	}
	
	public String getGroup() {
		return Group.get();
	}
	public void setGroup(String group) {
		Group.set(group);
	}
	public StringProperty GroupProperty() {
		return Group;
	}
	/*
	public String getCreateTime() {
		return CreateTime.get();
	}
	public void setCreateTime(String localDateTime) {
		CreateTime.set(localDateTime);
	}
	*/
	
	public ObjectProperty<LocalDateTime> createdTimeProperty() {
		return createdTime;
	}
	
	public List<SelectedItem> getButtonSelectedList() {
		return ButtonSelected;
	}
	public void setButtonSelectedList(List<SelectedItem> list) {
		ButtonSelected = list;
	}
	
	public String getAssayID() {
		return AssayID;
	}
	public void setAssayID(String id) {
		AssayID = id;
	}
	
	public String getAnalyzerID() {
		return ProtocolID;
	}
	public void setAnalyzerID(String id) {
		ProtocolID = id;
	}
	
	public Boolean getSelectChange() {
		Boolean flag = SelectChangeFlag;
		SelectChangeFlag = false;
		return flag;
	}
	public void clearSelectChange() {
		SelectChangeFlag = false;
	}
	
	public int getSelectedWellNumber() {
		return SelectedWellNumber;
	}
	public void setSelectedWellNumber(int num) {
		SelectedWellNumber = num;
	}
	
	//
	private void registSelectChange() {
		JavaFxObservable.changesOf(Selected)
		.observeOn(JavaFxScheduler.platform())
		.doOnNext(ae->{
			SelectChangeFlag = true;
		})
		.subscribe();
	}

	public EAnalyzerType getAnalyzerType() {
		return analyzerType;
	}

	public void setAnalyzerType(EAnalyzerType analyzerType) {
		this.analyzerType = analyzerType;
	}

	public EProtocolType getProtocolType() {
		return protocolType;
	}

	public void setProtocolType(EProtocolType protocolType) {
		this.protocolType = protocolType;
	}

	public EAssayStatus getAssayStatus() {
		return assayStatus;
	}

	public void setAssayStatus(EAssayStatus assayStatus) {
		this.assayStatus = assayStatus;
	}

	public void setWritable(boolean writable) {
		this.writable = writable;
		
	}
	
	public boolean isWritable() {
		return this.writable;
	}

	public int getSampleNumber() {
		return sampleNumber;
	}

	public void setSampleNumber(int sampleNumber) {
		this.sampleNumber = sampleNumber;
	}
}

