package tirc.tool.linker;

import java.util.UUID;

import tirc.tool.rdbasst.Unique;
import tirc.tool.rdbasst.ValueObject;

public class ProgramGroup  extends Node implements LinkerObject {

	public ProgramGroup() {

	}

	public ProgramGroup( String ID  ) {
		setID( ID ) ;
	}

}
