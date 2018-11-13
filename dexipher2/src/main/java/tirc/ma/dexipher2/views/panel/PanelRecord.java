package tirc.ma.dexipher2.views.panel;

import java.util.ArrayList;
import java.util.List;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import tirc.ma.dexipher_model.EPanelStatus;

public class PanelRecord {

	private BooleanProperty Selected;
	private StringProperty 	Name;
	private StringProperty  CreateTime;
	private StringProperty  Description;
	private StringProperty  Status_info;
	
	private List<PanelInfo> piCode_Info;
	private String ID;
	private EPanelStatus status;
	
	public PanelRecord() {
		Selected = new SimpleBooleanProperty(false);
		
		Name = new SimpleStringProperty("");
		CreateTime = new SimpleStringProperty("");
		Description = new SimpleStringProperty("");
		Status_info = new SimpleStringProperty("");
		
		status = EPanelStatus.UPDATE_ABLE;
		piCode_Info = new ArrayList<PanelInfo>();
		ID = new String();
	}
	
	// Select
	public Boolean getSelected() {
		return Selected.get();
	}
	public void setSelected(Boolean value) {
		Selected.set(value);
	}
	public BooleanProperty SelectedProperty() {
		return Selected;
	}
	
	// Name
	public String getName() {
		return Name.get();
	}
	public void setName(String name) {
		Name.set(name);
	}
	public StringProperty NameProperty() {
		return Name;
	}
	
	public String getCreateTime() {
		return CreateTime.get();
	}
	public void setCreateTime(String localDateTime) {
		CreateTime.set(localDateTime);
	}
	public StringProperty CreateTimeProperty() {
		return CreateTime;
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
	
	public String getStatusInfo() {
		return Status_info.get();
	}
	public void setStatusInfo(String state) {
		Status_info.set(state);
	}
	public StringProperty StatusInfoProperty() {
		return Status_info;
	}
	
	public void insertInfo(PanelInfo item) {
		piCode_Info.add(item);
	}
	public List<PanelInfo> getInfoList() {
		return piCode_Info;
	}
	
	public void setID(String id) {
		ID = id;
	}
	public String getID() {
		return ID;
	}
	
	public void setStatus(EPanelStatus state) {
		status = state;
	}
	public EPanelStatus getStatus() {
		return status;
	}
}
