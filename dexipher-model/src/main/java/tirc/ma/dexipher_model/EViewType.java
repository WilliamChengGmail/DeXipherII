package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.EnumCode;

public enum EViewType implements EnumCode {
	TWENTY_ONE_FRAME(0),
	RADIUS(1);

	private final int sn ;
	private EViewType( int sn ) {
		this.sn = sn ;
	}
	public int getSN() {
		return sn ;
	}
	public static EViewType parse( int sn ) {
		for( EViewType o : values() ) {
			if ( o.getSN() == sn )
				return o ;
		}
		throw new RuntimeException("parse error!");
	}
}
