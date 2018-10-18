package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.EnumCode;

public enum ESourceType implements EnumCode {
	PROTOCOL(0),
	PANEL(1),
	ASSAY(2),
	CALIBRATION(3),
	ACCOUNT(4),
	SETTING(5),
	SOFTWARE_ERR(6),
	HARDWARE_ERR(7)
	;

	private final int sn ;
	private ESourceType( int sn ) {
		this.sn = sn ;
	}
	public int getSN() {
		return sn ;
	}
	public static ESourceType parse( int sn ) {
		for( ESourceType o : values() ) {
			if ( o.getSN() == sn )
				return o ;
		}
		throw new RuntimeException("parse error!");
	}
}