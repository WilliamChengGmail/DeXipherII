package tirc.tool.linker;

import java.util.UUID;

import tirc.tool.rdbasst.Unique;
import tirc.tool.rdbasst.ValueObject;

public class Program  extends Node implements LinkerObject {
	public Program() {

	}

	public Program( String ID ) {
		setID( ID ) ;
	}

}
