package tirc.authority;

public class ObjectRight {
	protected boolean[] rights = new boolean[10];
	
	{
		for( int i=0; i<rights.length; i++ )
			rights[i] = false ;
	}

	public ObjectRight() {}

	public ObjectRight( boolean... rights ) {
		setRights( rights ) ;
	}

	public int size() {
		return rights.length ;
	}

	public void addRight( ObjectRight op ) {
		for( int i=0; i<size(); i++ ) {
			if ( op.rights[i] ) {
				rights[i] = true ;
			}
		}
	}

	public boolean hasRight( int idx ) {
		return rights[ idx ] ;
	}
	
	public void setRights( boolean... rights ) {
		for( int i=0; i<rights.length && i<this.rights.length; i++ ) {
			setRight( i, rights[i] ) ;
		}
	}

	public void setRight( int idx, boolean enabled ) {
		this.rights[idx] = enabled ;
	}

	public String toString() {
		String s = "";
		for( int i=0; i<size(); i++ ) {
			if ( rights[i] )
				s+="1" ;
			else
				s+="0" ;
		}
		return s;
	}
}
