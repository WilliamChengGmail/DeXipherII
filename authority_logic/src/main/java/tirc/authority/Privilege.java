package tirc.authority;

import tirc.tool.linker.LinkerObjectImpl;
import tirc.tool.linker.Node;
import tirc.tool.rdbasst.Unique;

public class Privilege extends Node {

	private static final long serialVersionUID = 1L;
	public Privilege() {}

	public Privilege( String name ) {
		this.setName( name );
	}

}
