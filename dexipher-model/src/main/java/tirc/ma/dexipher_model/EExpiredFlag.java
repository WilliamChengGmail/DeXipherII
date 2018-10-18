package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.EnumCode;

public enum EExpiredFlag implements EnumCode {
	NO_EXPIRED(0),
	EXPIRED(1);

	private final int sn ;
	private EExpiredFlag( int sn ) {
		this.sn = sn ;
	}
	public int getSN() {
		return sn ;
	}
	public static EExpiredFlag parse( int sn ) {
		for( EExpiredFlag o : values() ) {
			if ( o.getSN() == sn )
				return o ;
		}
		throw new RuntimeException("parse error!");
	}
}
