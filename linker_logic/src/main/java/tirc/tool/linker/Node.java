package tirc.tool.linker;

import tirc.tool.rdbasst.ValueObject;

public class Node extends LinkerObjectImpl implements LinkerObject {

	private static final long serialVersionUID = 1L;
	private String name ;

	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
}
