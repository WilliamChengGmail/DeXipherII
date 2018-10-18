package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.EnumCode;

public enum ELogType implements EnumCode {
	OPERATION(0),
	HARDWARE_ERR(1),
	SOFTWARE_ERR(2);

	private final int sn ;
	private ELogType( int sn ) {
		this.sn = sn ;
	}
	public int getSN() {
		return sn ;
	}
	public static ELogType parse( int sn ) {
		for( ELogType o : values() ) {
			if ( o.getSN() == sn )
				return o ;
		}
		throw new RuntimeException("parse error!");
	}
}