package tirc.tool.rdbasst;

public enum TestEnum implements EnumCode {
	FIELD1(2),
	FIELD2(3)
	;

	private TestEnum( int sn ) {
		this.sn = sn ;
	}

	private int sn ;

	public int getSN() {
		return sn ;
	}

	public TestEnum parse( int name ) {
		for( TestEnum o : values() ) {
			if ( o.getSN() == sn )
				return o ;
		}
		throw new RuntimeException("parse error!");
	}


}
