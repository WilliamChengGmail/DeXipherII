package tirc.authority;

import java.util.UUID;

import tirc.tool.linker.LinkerObjectImpl;
import tirc.tool.linker.Node;
import tirc.tool.rdbasst.Unique;


public class Application extends Node {

	private static final long serialVersionUID = 1L;

	public Application() {
		super() ;
	}

	public Application( String name ) {
		setName( name ) ;
	}

}
