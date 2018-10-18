package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.EnumCode;

public enum EWeight implements EnumCode {
	ONE_DIVIVE_Y(0),
	ONE_DIVIVE_X(1),
	ONE_DIVIVE_Y_SQUARE(2),
	ONE_DIVIVE_X_SQUARE(3),
	NONE(4),
	BEST(5)
	;

	private final int sn ;
	private EWeight( int sn ) {
		this.sn = sn ;
	}
	public int getSN() {
		return sn ;
	}
	public static EWeight parse( int sn ) {
		for( EWeight o : values() ) {
			if ( o.getSN() == sn )
				return o ;
		}
		throw new RuntimeException("parse error!");
	}
}
