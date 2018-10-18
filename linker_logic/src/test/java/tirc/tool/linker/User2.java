package tirc.tool.linker;

import java.util.HashSet;
import java.util.Set;

import tirc.tool.rdbasst.Unique;

public class User2 extends User {

	public User2() {
		super() ;
	}
	public User2( String ID ) {
		setID( ID ) ;
	}
	private String email ;
	@Unique(key="key3")
	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public void setPassword( String password ) {

	}
	

}
