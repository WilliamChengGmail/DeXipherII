package tirc.tool.rdbasst;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class ExpLogic implements Logic {
	private String desc ;
	private Object[] values ;

	public ExpLogic( String desc ) {
		this.desc = desc ;
	}

	public ExpLogic( String desc, Object... values ) {
		this.desc = desc ;
		if ( desc.indexOf("?") >= 0 ) {
			if ( values == null )
				this.values = new Object[] { null } ;
			else {
				setValues( values );
			}
		}
	}

	public Object[] getValues() {
		return values;
	}

	public void setValues(Object[] values) {
		if ( values != null ) {
			List<Object> list = new ArrayList<Object>(values.length) ;
			for( Object o : values ) {
				if ( o instanceof Collection ) {
					for( Object oo : (Collection<?>)o) {
						list.add(oo) ;
					}
				} else if ( o instanceof Object[]  ) {
					for( Object oo : (Object[])o) {
						list.add(oo) ;
					}
				} else {
					list.add(o) ;
				}
			}
			this.values = list.toArray() ;
		} else {
			this.values = null ;
		}
		//System.out.println( this.values.length );
	}

	private String repeat( String str, String delim, int count ) {
		StringBuffer sb = new StringBuffer(128) ;
		for( int i=0; i<count; i++ ) {
			if (i>0)
				sb.append(delim) ;
			sb.append(str) ;
		}
		return sb.toString();
	}
	public String toSQL() {
		if ( values == null || values.length == 0  ) {
			return desc ;
		}
		return desc.replace("?", repeat("?", ",", values.length ) ) ;
	}

}
