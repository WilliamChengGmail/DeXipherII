package tirc.tool.linker;

import java.util.HashSet;
import java.util.Set;

import tirc.tool.rdbasst.Unique;
import tirc.tool.rdbasst.ValueObject;

public class User extends Node implements LinkerObject {
	private String account ;
	private String empCode ;
	private String userName ;
	private String encryption ;
	private Set<String> grantedDataRoles = new HashSet<String>();

	public User() {

	}

	public User( String ID ) {
		setID( ID ) ;
	}

	@Unique(key="key1")
	public String getAccount() {
		return account;
	}
	public void setAccount(String account) {
		this.account = account;
	}
	@Unique(key="key2")
	public String getEmpCode() {
		return empCode;
	}
	public void setEmpCode(String empCode) {
		this.empCode = empCode;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public Set<String> getGrantedDataRoles() {
		return grantedDataRoles;
	}

	public void setGrantedDataRoles(Set<String> grantedDataRoles) {
		this.grantedDataRoles = grantedDataRoles;
	}

}
