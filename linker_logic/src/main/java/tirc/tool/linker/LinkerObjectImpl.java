package tirc.tool.linker;

import java.util.UUID;

import tirc.tool.rdbasst.ValueObject;

public class LinkerObjectImpl extends ValueObject implements LinkerObject {
	private String ID = UUID.randomUUID().toString() ;

	public String getID() {
		return ID;
	}

	public void setID(String iD) {
		ID = iD;
	}

	public int hashCode(){
		return this.ID.hashCode() ;
	}

	public boolean equals(Object obj) {
		if (this == obj)
	        return true;
	    if (obj == null)
	        return false;
	    if (getClass() != obj.getClass())
	        return false;
		LinkerObject o = (LinkerObject) obj ;
		if ( this.getID().equals( o.getID()) ){
			return true ;
		}
		return false ;
	}
}
