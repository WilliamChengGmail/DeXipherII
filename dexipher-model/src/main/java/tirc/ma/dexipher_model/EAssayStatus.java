package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.EnumCode;

public enum EAssayStatus implements EnumCode {
	EDIT(0),
	EDIT_COMPLETED(1),
	ASSAYING(2),
	SUSPEND(3),
	ASSAYED(4),
	FINISHED(5);

	private final int sn ;
	private EAssayStatus( int sn ) {
		this.sn = sn ;
	}
	public int getSN() {
		return sn ;
	}
	public static EAssayStatus parse( int sn ) {
		for( EAssayStatus o : values() ) {
			if ( o.getSN() == sn )
				return o ;
		}
		throw new RuntimeException("parse error!");
	}
}
