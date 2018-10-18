package tirc.tool.linker;

import java.util.UUID;

import tirc.tool.rdbasst.Unique;
import tirc.tool.rdbasst.ValueObject;

public class Application extends Node implements LinkerObject {

	private static final long serialVersionUID = 1L;

	public Application() {
	}

	public Application( String ID ) {
		setID( ID ) ;
	}



}
