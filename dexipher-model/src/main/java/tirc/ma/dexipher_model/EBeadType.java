package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.EnumCode;

public enum EBeadType implements EnumCode {
	ANALYTE(0),
	CONTROL(1),
	BLANK(2) ;

	private final int sn ;
	private EBeadType( int sn ) {
		this.sn = sn ;
	}
	public int getSN() {
		return sn ;
	}
	public static EBeadType parse( int sn ) {
		for( EBeadType o : values() ) {
			if ( o.getSN() == sn )
				return o ;
		}
		throw new RuntimeException("parse error!");
	}
}
