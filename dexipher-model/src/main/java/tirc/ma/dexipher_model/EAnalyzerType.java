package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.EnumCode;

public enum EAnalyzerType implements EnumCode {
	QUANTITATIVE_KIT(0),
	QUANTITATIVE_PROTOCOL(1),
	QUALITATIVE_PROTOCOL(2),
	QUALITATIVE_KIT(3),
	RAW_ASSAY(4),
	RAW_ASSAY_MIX(5),
	LAYOUT_KIT(6)
	;

	private final int sn ;
	private EAnalyzerType( int sn ) {
		this.sn = sn ;
	}
	public int getSN() {
		return sn ;
	}
	public static EAnalyzerType parse( int sn ) {
		for( EAnalyzerType o : values() ) {
			if ( o.getSN() == sn )
				return o ;
		}
		throw new RuntimeException("parse error!");
	}
}
