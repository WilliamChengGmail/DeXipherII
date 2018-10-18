package tirc.authority;

import java.time.LocalDateTime;
import java.util.Set;

import tirc.tool.rdbasst.ObjectConverter;

public class Session {
	protected Session() {}
	private String id ;
	private String account ;
	private String password ;
	private String license ;
	private String defaultDataRole ;
	private boolean checked = false ;
	private Set<String> grantedDataRoles ;
	private String sn;
	
	public String getSn() {
		return sn;
	}
	public void setSn(String version) {
		this.sn = version;
	}
	
	public boolean isChecked() {
		return checked;
	}
	public void setChecked(boolean checked) {
		this.checked = checked;
	}
	
	public Set<String> getGrantedDataRoles() {
		return grantedDataRoles;
	}
	public void setGrantedDataRoles(Set<String> grantedDataRoles) {
		this.grantedDataRoles = grantedDataRoles;
	}
	public String getDefaultDataRole() {
		return defaultDataRole;
	}
	public void setDefaultDataRole(String defaultDataRole) {
		this.defaultDataRole = defaultDataRole;
	}
	public String getLicense() {
		return license;
	}
	public void setLicense(String license) {
		this.license = license;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	private String userName ;
	private String desc ;
	public String getDesc() {
		return desc;
	}
	public void setDesc(String desc) {
		this.desc = desc;
	}
	private String createdTS ;
	private String updatedTS ;
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getAccount() {
		return account;
	}
	public void setAccount(String account) {
		this.account = account;
	}
	public String getUserName() {
		return userName;
	}
	public void setUserName(String userName) {
		this.userName = userName;
	}
	public String getCreatedTS() {
		return createdTS;
	}
	public void setCreatedTS(String createdTS) {
		this.createdTS = createdTS;
	}
	public String getUpdatedTS() {
		return updatedTS;
	}
	public void setUpdatedTS(String updatedTS) {
		this.updatedTS = updatedTS;
	}


}
