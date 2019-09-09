package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.EnumCode;

public enum ECurveFitting implements EnumCode {
	FOUR_PL(0),
	FIVE_PL1(1),
	FIVE_PL2(2),
	BEST(3),
	LINEAR(4);
	
	private final int sn ;
	private ECurveFitting( int sn ) {
		this.sn = sn ;
	}
	public int getSN() {
		return sn ;
	}
	public static ECurveFitting parse( int sn ) {
		for( ECurveFitting o : values() ) {
			if ( o.getSN() == sn )
				return o ;
		}
		throw new RuntimeException("parse error!");
	}
}
