package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.EnumCode;

public enum EAction implements EnumCode {
	INSERT(0),
	UPDATE(1),
	DELETE(2),
	IMPORT(3),
	EXPORT(4),
	RUN(5),
	CALIBRATE(6),
	LOGIN(7),
	LOGOUT(8),
	APPLY_PROTOCOL(9),
	PERMISSION(10),
	REPORT(11),
	EXPORT_EXCEL(12),
	SAVE(13),
	CREATE(14),
	CANCEL(15),
	CLONE(16),
	MODIFY(17),
	CHANGE(18),
	STOP(19),
	RESUME(20),
	PAUSE(21),
	BACKUP(22),
	ERROR(23)
	;

	private final int sn ;
	private EAction( int sn ) {
		this.sn = sn ;
	}
	public int getSN() {
		return sn ;
	}
	public static EAction parse( int sn ) {
		for( EAction o : values() ) {
			if ( o.getSN() == sn )
				return o ;
		}
		throw new RuntimeException("parse error!");
	}
}
