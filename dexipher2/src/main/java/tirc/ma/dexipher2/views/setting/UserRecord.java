package tirc.ma.dexipher2.views.setting;

import java.time.LocalDateTime;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class UserRecord {

	private StringProperty Account;
	private StringProperty UserName;
	private StringProperty DefaultGroup;
	private StringProperty Role;
	private StringProperty Language;
	private StringProperty DataPermission;
	private StringProperty Status;
	private StringProperty CreateTime;
	
	private String ID;
	
	public UserRecord() {
		
		Account = new SimpleStringProperty("");
		UserName = new SimpleStringProperty("");
		DefaultGroup = new SimpleStringProperty("");
		Role = new SimpleStringProperty("");
		Language = new SimpleStringProperty("");
		DataPermission = new SimpleStringProperty("");
		Status = new SimpleStringProperty("");
		CreateTime = new SimpleStringProperty("");
		
		ID = new String("");
	}
	
	// Account
	public String getAccount() {
		return Account.get();
	}
	public void setAccount(String account) {
		Account.set(account);
	}
	public StringProperty AccountProperty() {
		return Account;
	}
	
	// UserName
	public String getUserName() {
		return UserName.get();
	}
	public void setUserName(String username) {
		UserName.set(username);
	}
	public StringProperty UserNameProperty() {
		return UserName;
	}

	// DefaultGroup
	public String getDefaultGroup() {
		return DefaultGroup.get();
	}
	public void setDefaultGroup(String group) {
		DefaultGroup.set(group);
	}
	public StringProperty DefaultGroupProperty() {
		return DefaultGroup;
	}
		
	// Role
	public String getRole() {
		return Role.get();
	}
	public void setRole(String role) {
		Role.set(role);
	}
	public StringProperty RoleProperty() {
		return Role;
	}
	
	// Language
	public String getLanguage() {
		return Language.get();
	}
	public void setLanguage(String lang) {
		Language.set(lang);
	}
	public StringProperty LanguageProperty() {
		return Language;
	}
		
	// DataPermission
	public String getDataPermission() {
		return DataPermission.get();
	}
	public void setDataPermission(String permission) {
		DataPermission.set(permission);
	}
	public StringProperty DataPermissionProperty() {
		return DataPermission;
	}
		
	// Status
	public String getStatus() {
		return Status.get();
	}
	public void setStatus(String status) {
		Status.set(status);
	}
	public StringProperty StatusProperty() {
		return Status;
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
	
	// ID
	public String getID() {
		return ID;
	}
	public void setID(String id) {
		ID = id;
	}
	
	//
	public UserRecord copy() {
		UserRecord new_record = new UserRecord();
		
		new_record.setAccount(getAccount());
		new_record.setUserName(getUserName());
		new_record.setDefaultGroup(getDefaultGroup());
		new_record.setRole(getRole());
		new_record.setDataPermission(getDataPermission());
		new_record.setStatus(getStatus());
		new_record.setCreateTime(getCreateTime());
		
		return new_record;
	}
}
