package tirc.tool.linker;

import java.util.UUID;

public class DataAuthorityLink extends Link implements LinkerObject {
	private String name ;

	public DataAuthorityLink() {
		setID( UUID.randomUUID().toString() ) ;
	}

	public DataAuthorityLink( String ID ) {
		setID( ID ) ;
	}

	public String getName() {
		return name;
	}

	public DataAuthorityLink setName(String name) {
		this.name = name;
		return this ;
	}

}
