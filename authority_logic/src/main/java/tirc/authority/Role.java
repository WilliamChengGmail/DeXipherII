package tirc.authority;

import tirc.tool.linker.LinkerObjectImpl;
import tirc.tool.linker.Node;
import tirc.tool.rdbasst.Unique;

public class Role extends Node {
	private static final long serialVersionUID = 1L;

	public Role() {

	}

	public Role( String name ) {
		setName(name) ;
	}

}
