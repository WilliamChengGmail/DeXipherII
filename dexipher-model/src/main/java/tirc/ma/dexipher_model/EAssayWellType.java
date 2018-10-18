package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.EnumCode;

public enum EAssayWellType implements EnumCode {
	CONTROL(0),
	SAMPLE(1),
	STANDARD(2),
	POS_CTRL(3),
	NEG_CTRL(4),
	RAW(5);

	private final int sn ;
	private EAssayWellType( int sn ) {
		this.sn = sn ;
	}
	public int getSN() {
		return sn ;
	}
	public static EAssayWellType parse( int sn ) {
		for( EAssayWellType o : values() ) {
			if ( o.getSN() == sn )
				return o ;
		}
		throw new RuntimeException("parse error!");
	}
}
