package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.EnumCode;

public enum EAssayWellStatus implements EnumCode {
	PREPARE(false,0),
	RECOGNITION_SUCCESS(true,1),
	MATCH_SUCCESS(true,2),
	EXPIRED(false,3),
	INTERRUPTED(false,4),
	ZQ_COUNT_ERROR(true,5),
	FOCUS_ERROR(false,6),
	RECOGNITION_ERROR(false,7),
	DUPLICATE_INCONSISTENT(true,8),
	UNKNOWN(true,9),
	ENC_MAPPING_ERROR(true,10);
	
	private final int sn ;
	private final boolean hasPic;
	private EAssayWellStatus( boolean hasPic, int sn ) {
		this.sn = sn ;
		this.hasPic = hasPic;
	}
	public int getSN() {
		return sn ;
	}
	public boolean getHasPic() {
		return hasPic ;
	}
	
	public static EAssayWellStatus parse( int sn ) {
		for( EAssayWellStatus o : values() ) {
			if ( o.getSN() == sn )
				return o ;
		}
		throw new RuntimeException("parse error!");
	}
}
