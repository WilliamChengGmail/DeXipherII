package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.EnumCode;

public enum EProtocolStatus implements EnumCode {
	EDIT(0),
	EDIT_COMPLETED(1),
	APPLIED(2) ;


	private final int sn ;
	private EProtocolStatus( int sn ) {
		this.sn = sn ;
	}
	public int getSN() {
		return sn ;
	}
	public static EProtocolStatus parse( int sn ) {
		for( EProtocolStatus o : values() ) {
			if ( o.getSN() == sn )
				return o ;
		}
		throw new RuntimeException("parse error!");
	}
}
