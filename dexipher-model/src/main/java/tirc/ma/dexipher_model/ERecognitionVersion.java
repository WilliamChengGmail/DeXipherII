package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.EnumCode;

public enum ERecognitionVersion implements EnumCode {
	NONE(0),
	V6(1),
	V7(2),
	MIXED(3);

	private final int sn ;
	private ERecognitionVersion( int sn ) {
		this.sn = sn ;
	}
	public int getSN() {
		return sn ;
	}
	public static ERecognitionVersion parse( int sn ) {
		for( ERecognitionVersion o : values() ) {
			if ( o.getSN() == sn )
				return o ;
		}
		throw new RuntimeException("parse error!");
	}
}
