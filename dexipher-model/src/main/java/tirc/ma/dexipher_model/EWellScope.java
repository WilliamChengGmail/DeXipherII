package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.EnumCode;

public enum EWellScope implements EnumCode {
	TWENTY_ONE_FRAME(0),
	RADIUS(1);

	private final int sn ;
	private EWellScope( int sn ) {
		this.sn = sn ;
	}
	public int getSN() {
		return sn ;
	}
	public static EWellScope parse( int sn ) {
		for( EWellScope o : values() ) {
			if ( o.getSN() == sn )
				return o ;
		}
		throw new RuntimeException("parse error!");
	}
}
