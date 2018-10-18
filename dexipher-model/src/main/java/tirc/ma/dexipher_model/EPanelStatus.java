package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.EnumCode;

public enum EPanelStatus implements EnumCode {
	UPDATE_ABLE(0),
	READ_ONLY(1);

	private final int sn ;
	private EPanelStatus( int sn ) {
		this.sn = sn ;
	}
	public int getSN() {
		return sn ;
	}
	public static EPanelStatus parse( int sn ) {
		for( EPanelStatus o : values() ) {
			if ( o.getSN() == sn )
				return o ;
		}
		throw new RuntimeException("parse error!");
	}
}
