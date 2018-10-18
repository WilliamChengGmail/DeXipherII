package tirc.authority;

import java.util.HashSet;
import java.util.Set;

import tirc.tool.linker.LinkerObjectImpl;
import tirc.tool.linker.Node;
import tirc.tool.rdbasst.Unique;

public class User extends Node {
	private static final byte[] key = { (byte) 0xf2, (byte) 0x12, (byte) 0xc3, (byte) 0x66, (byte) 0xd2, (byte) 0x7f, (byte) 0x9c, (byte) 0x14
            ,(byte) 0x72, (byte) 0x64, (byte) 0xee, (byte) 0x1f, (byte) 0xda, (byte) 0xa3, (byte) 0xfa, (byte) 0x8d } ;

	private static final long serialVersionUID = 1L;
	private boolean enabled = true;
	private String account ;
	private String email ;
	private String userName ;
	private String encryption ;
	private String defaultDataRole ;
	private Set<String> grantedDataRoles = new HashSet<String>() ;

	public User() {
	}
	
	public User( String ID ) {
		this.setID(ID);
	}

	protected byte[] AESKey() {
		return key ;
	}

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	@Unique(key = "key1")
	public String getAccount() {
		return account;
	}

	public void setAccount(String account) {
		this.account = account;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getEncryption() {
		return encryption;
	}

	public void setEncryption(String encryption) {
		this.encryption = encryption ;
	}

	public void setPassword(String password) {
		if ( password != null )
			setEncryption( EncrypAES.AESBase64Encrytor( password, AESKey() ) );
	}

	public boolean isCorrectPassword( String password ) {
		if ( this.encryption != null ) {
			String orgPassword = EncrypAES.AESBase64Decryptor( encryption, AESKey() ) ;
			if ( orgPassword.equals(password) ) {
				return true ;
			}
		} else if ( password == null ) {
			return true ;
		}
		return false ;
	}

	public String getDefaultDataRole() {
		return defaultDataRole;
	}

	public void setDefaultDataRole(String defaultDataRole) {
		this.defaultDataRole = defaultDataRole;
	}

	public Set<String> getGrantedDataRoles() {
		grantedDataRoles.add(defaultDataRole) ;
		grantedDataRoles.remove(null) ;
		return grantedDataRoles;
	}

	public void setGrantedDataRoles(Set<String> grantedDataRoles) {
		this.grantedDataRoles = grantedDataRoles;
	}


}
