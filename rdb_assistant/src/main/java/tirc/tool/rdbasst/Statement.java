package tirc.tool.rdbasst;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class Statement {
	private List<Object> objs = new ArrayList<Object>() ;
	private StringBuffer sql = new StringBuffer() ;

	public Statement() {

	}

	public List<Object> getValues() {
		return objs;
	}


	public String getSqlString() {
		return sql.toString() ;
	}

	public void addValue( Object obj ) {
		if ( obj instanceof java.lang.Class ) {
			objs.add( ObjectConverter.convert(obj, String.class) ) ;
		} else {
			objs.add(obj) ;
		}
	}

	public void addValues( Object[] objs ) {
		for( Object obj : objs ) {
			if ( obj instanceof Collection ) {
				for( Object o : ((Collection<?>)obj) ) {
					addValue(o) ;
				}
			} else {
				addValue(obj) ;
			}
		}
	}

	public void addValues( Collection<Object> objs) {
		for( Object obj : objs ) {
			if ( obj instanceof Collection ) {
				for( Object o : ((Collection<?>)obj) ) {
					addValue(o) ;
				}
			} else {
				addValue(obj) ;
			}
		}
	}

	public void clearValue() {
		objs.clear();
	}

	public Statement append( String str ) {
		if ( this.sql.length() > 0 ) {
			if ( !this.sql.substring(this.sql.length()-1).equals(" ") ) {
				this.sql.append(" ") ;
			}
		}
		this.sql.append( str );
		return this;
	}

	public Statement repeat( Object[] obj, String delim ) {
		if ( obj == null )
			return this;
		StringBuffer sb = new StringBuffer(128) ;
		for( int i=0; i<obj.length; i++ ) {
			if (i>0)
				sb.append(delim) ;
			sb.append( obj[i].toString() ) ;
		}
		append( sb.toString() ) ;
		return this;
	}

	public Statement repeat( String str, String delim, int count ) {
		StringBuffer sb = new StringBuffer(128) ;
		for( int i=0; i<count; i++ ) {
			if (i>0)
				sb.append(delim) ;
			sb.append(str) ;
		}
		append( sb.toString() ) ;
		return this;
	}

	public String dump() {
		int idx=0;
		StringBuffer sb = new StringBuffer(sql) ;
		if (objs!= null ) {
			for( Object o : objs ) {
				idx = sb.indexOf("?",idx) ;
				if (idx > 0)
					sb.replace( idx, idx+1, (o==null)?"null":ObjectConverter.convert(o, String.class) );
			}
		}
		return sb.toString() ;
	}
}
