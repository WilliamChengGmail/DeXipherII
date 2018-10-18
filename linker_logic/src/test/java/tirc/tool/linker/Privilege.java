package tirc.tool.linker;

import tirc.tool.rdbasst.Unique;
import tirc.tool.rdbasst.ValueObject;

public class Privilege  extends Node implements LinkerObject {
	public Privilege() {

	}
	public Privilege( String ID ) {
		setID( ID ) ;
	}
}
