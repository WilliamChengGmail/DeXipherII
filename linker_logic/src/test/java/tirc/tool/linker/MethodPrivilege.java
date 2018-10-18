package tirc.tool.linker;

import tirc.tool.rdbasst.Unique;
import tirc.tool.rdbasst.ValueObject;

public class MethodPrivilege  extends Node implements LinkerObject{
	public MethodPrivilege() {

	}
	public MethodPrivilege(String ID) {
		setID( ID ) ;
	}

}
