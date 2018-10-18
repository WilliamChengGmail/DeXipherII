package tirc.tool.linker;

import java.util.UUID;

import tirc.tool.rdbasst.ValueObject;

public class AuthorityLink extends Link implements LinkerObject {
	private String name ;

	public AuthorityLink() {
		setID( UUID.randomUUID().toString() ) ;
	}

	public AuthorityLink( String ID ) {
		setID( ID ) ;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

}
