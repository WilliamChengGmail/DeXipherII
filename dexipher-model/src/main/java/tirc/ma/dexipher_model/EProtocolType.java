package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.EnumCode;

public enum EProtocolType implements EnumCode {
	QUANTITATIVE(0),
	QUALITATIVE(1) ;


	private final int sn ;
	private EProtocolType( int sn ) {
		this.sn = sn ;
	}
	public int getSN() {
		return sn ;
	}
	public static EProtocolType parse( int sn ) {
		for( EProtocolType o : values() ) {
			if ( o.getSN() == sn )
				return o ;
		}
		throw new RuntimeException("parse error!");
	}
}
