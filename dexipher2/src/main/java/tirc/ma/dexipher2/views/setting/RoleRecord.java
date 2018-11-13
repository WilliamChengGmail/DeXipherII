package tirc.ma.dexipher2.views.setting;

import java.time.LocalDateTime;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class RoleRecord {

	private BooleanProperty Selected;
	private StringProperty RoleName;
	private StringProperty Description;
	private StringProperty CreateTime;
	private String ID;
	
	public RoleRecord() {
		Selected = new SimpleBooleanProperty(false);
		RoleName = new SimpleStringProperty("");
		Description = new SimpleStringProperty("");
		CreateTime = new SimpleStringProperty("");
		
		ID = new String();
	}
	
	//
	public Boolean getSelected() {
		return Selected.get();
	}
	public void setSelected(Boolean flag) {
		Selected.set(flag);
	}
	public BooleanProperty SelectedProperty() {
		return Selected;
	}
	
	// Role Name
	public String getRoleName() {
		return RoleName.get();
	}
	public void setRoleName(String name) {
		RoleName.set(name);
	}
	public StringProperty RoleNameProperty() {
		return RoleName;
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
	
	// CreateTime
	public String getCreateTime() {
		return CreateTime.get();
	}
	public void setCreateTime(String localDateTime) {
		CreateTime.set(localDateTime);
	}
	public StringProperty CreateTimeProperty() {
		return CreateTime;
	}
	
	// 
	public String getID() {
		return ID;
	}
	public void setID(String id) {
		ID = id;
	}
	
	//
	public RoleRecord copy() {
		RoleRecord new_record = new RoleRecord();
		
		new_record.setRoleName(getRoleName());
		new_record.setDescription(getDescription());
		
		return new_record;
	}
}
