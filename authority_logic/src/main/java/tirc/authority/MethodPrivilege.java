package tirc.authority;

import tirc.tool.linker.LinkerObjectImpl;
import tirc.tool.linker.Node;
import tirc.tool.linker.NodeHold;
import tirc.tool.rdbasst.Unique;

public class MethodPrivilege extends Node {

	private static final long serialVersionUID = 1L;

	public MethodPrivilege() {}
	public MethodPrivilege( String name ) {
		setName( name ) ;
	}

}
