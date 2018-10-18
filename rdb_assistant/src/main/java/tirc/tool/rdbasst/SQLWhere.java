package tirc.tool.rdbasst;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class SQLWhere implements Logic {
	public enum NullMode { NORMAL, IGNORE, TO_IS_NULL }
	private List<LogicJoint> list = new ArrayList<LogicJoint>() ;
	private SQLWhere parent ;
	private NullMode mode = NullMode.NORMAL ;

	public SQLWhere() {
	}

	public SQLWhere( NullMode mode ) {
		this.mode = mode ;
	}

	public SQLWhere andGroup() {
		SQLWhere gl = new SQLWhere(mode) ;
		gl.parent = this ;
		LogicJoint joint = new LogicJoint( "and", gl ) ;
		list.add( joint ) ;
		return gl ;
	}

	public int size() {
		return list.size() ;
	}

	public SQLWhere orGroup() {
		SQLWhere gl = new SQLWhere(mode) ;
		gl.parent = this ;
		LogicJoint joint = new LogicJoint( "or", gl ) ;
		list.add( joint ) ;
		return gl ;
	}

	public SQLWhere endGroup() {
		return parent ;
	}

	public void add( LogicJoint joint ) {
		if ( joint.logic instanceof SQLWhere ) {
			((SQLWhere) joint.logic).parent = this ;
		}
		list.add(joint) ;
	}

	public void removeJoint( int i ) {
		list.remove(i) ;
	}

	public LogicJoint getJoint( int i ) {
		return list.get(i) ;
	}

	public int jointSize() {
		return list.size() ;
	}

	private SQLWhere addJoint( String andOr, ExpLogic exp, NullMode mode ) {
		String sql = exp.toSQL() ;
		if ( exp.getValues() == null ) {

		} else if ( exp.getValues().length == 0 ) {
			if ( mode == NullMode.IGNORE ) {
				return this ;
			} else {
				if ( mode == NullMode.TO_IS_NULL && sql.indexOf("=") > 0 ) {
					sql = sql.replace("=", " IS NULL" ) ;
					sql = sql.replace("?", "") ;
					exp = new ExpLogic( sql ) ;
				} else if ( sql.toUpperCase().indexOf(" IN") > 0 ) {
					exp = new ExpLogic( "1=2" ) ;
				}
			}
		} else if ( exp.getValues().length == 1 ) {
			if ( mode == NullMode.IGNORE && exp.getValues()[0] == null ) {
				return this ;
			} else {
				if ( mode == NullMode.TO_IS_NULL && sql.indexOf("=") > 0 ) {
					sql = sql.replace("=", " IS NULL" ) ;
					sql = sql.replace("?", "") ;
					exp = new ExpLogic( sql ) ;
				}
			}
		}
		LogicJoint joint = new LogicJoint( andOr, exp ) ;
		list.add( joint ) ;
		return this;
	}

	public SQLWhere and( String exp, Object value ) {
		return and( exp, value, mode ) ;
	}

	public SQLWhere and( String exp, Object value, NullMode mode ) {
		return addJoint( "and", new ExpLogic(exp, value ), mode ) ;
	}

	public SQLWhere or( String exp, Object value ) {
		return or( exp, value, mode ) ;
	}

	public SQLWhere or( String exp, Object value, NullMode mode ) {
		return addJoint( "or", new ExpLogic(exp, value), mode ) ;
	}

	@Override
	public String toSQL() {
		StringBuffer sb = new StringBuffer(256) ;
		for( LogicJoint joint : list ) {
			if ( joint.logic instanceof SQLWhere ) {
				String s = joint.logic.toSQL().trim() ;
				if ( s.equals(""))
					continue ;
				sb.append( ((sb.length()==0)?"":(" "+joint.andor).toUpperCase()+" ") ) ;
				sb.append( "(" + s + ")" ) ;
			} else {
				sb.append( ((sb.length()==0)?"":(" "+joint.andor).toUpperCase()+" ") + joint.logic.toSQL() ) ;
			}
		}
		String out = sb.toString() ;
		if ( parent == null ) {
			return ((out.length()==0)?"":"WHERE ") + out ;
		}
		return out ;
	}

	public String debugSQL() {
		String sql = toSQL() ;
		Object[] values = getValues() ;
		for( Object v : values )
			if ( v == null ) {
				sql = sql.replaceFirst("\\?", "<null>"  ) ;
			} else {
				sql = sql.replaceFirst("\\?", "<" + v.getClass().getSimpleName() + ">[" + ObjectConverter.convert(v, String.class ) + "]"  ) ;
			}
		return sql ;
	}

	public String dumpValues() {
		Object[] values = getValues() ;
		StringBuilder sb = new StringBuilder() ;
		for( Object value : values ) {
			if ( value == null )
				sb.append( "null, " ) ;
			else
				sb.append( ObjectConverter.convert(value, String.class) + ", " ) ;
		}
		return sb.toString();
	}

	@Override
	public Object[] getValues() {
		List<Object> values = new ArrayList<Object>() ;
		for( LogicJoint joint : list ) {
			Object[] v = joint.logic.getValues() ;
			if ( v != null ) {
//				System.out.println( this + "=>" + joint.logic + "=>" + v.length + "  " + v[0] );
				for( int i=0; i<v.length; i++ )
					values.add(v[i]) ;
			}
		}
		return values.toArray() ;
	}

	public void addValuesTo( List<Object> ps ) {
		for( LogicJoint joint : list ) {
			if ( joint.logic.getValues() != null ) {
				for( int i=0; i<joint.logic.getValues().length; i++ )
					ps.add(joint.logic.getValues()[i]) ;
			}
		}
	}

	class LogicJoint {
		public LogicJoint( String andor, Logic logic ) {
			this.andor = andor ;
			this.logic = logic ;
		}
		public String andor ;
		public Logic logic ;
	}
}
