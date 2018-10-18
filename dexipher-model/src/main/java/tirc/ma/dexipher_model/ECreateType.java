package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.EnumCode;

public enum ECreateType implements EnumCode {
	RUO_QUANTITATIVE(0),
	RUO_QUALITATIVE(1),
	MD_QUANTITATIVE(2),
	MD_QUALITATIVE(3),
	QUICK_READ(4);

	private final int sn ;
	private ECreateType( int sn ) {
		this.sn = sn ;
	}
	public int getSN() {
		return sn ;
	}
	public static ECreateType parse( int sn ) {
		for( ECreateType o : values() ) {
			if ( o.getSN() == sn )
				return o ;
		}
		throw new RuntimeException("parse error!");
	}
}
