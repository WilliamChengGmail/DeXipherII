package tirc.tool.rdbasst;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.sql.DatabaseMetaData;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.transaction.annotation.Transactional;


public class GenericsDAOImpl implements GenericsDAO {
	protected String CREATED_TS = "created_ts" ;
	protected String UPDATED_TS = "updated_ts" ;
	private static final Logger logger = LoggerFactory.getLogger(GenericsDAOImpl.class);
	private Map<String, MetaData> metaDatas ;
	private List<MetaData> pk ;

	protected JdbcTemplate jdbcTemplate ;
	public void setJdbcTemplate( JdbcTemplate jdbcTemplate  ) {
		this.jdbcTemplate = jdbcTemplate ;
	}
	protected String tableName ;
	public void setTableName( String tableName ) {
		this.tableName = tableName ;
	}

	@Override
	public String getTableName() {
		return tableName ;
	}

	@Override
	@PostConstruct
	public void init() throws Exception {
		jdbcTemplate.execute(new ConnectionCallback<Void>() {
			public Void doInConnection(Connection conn) {
				try {
					String sql = "SELECT * FROM " + tableName ;
					PreparedStatement ps = conn.prepareStatement(sql) ;
					ResultSet rs = ps.executeQuery() ;
					ResultSetMetaData metaData = rs.getMetaData() ;
					metaDatas = new HashMap<String, MetaData>() ;
					pk = new ArrayList<MetaData>() ;
					for( int i=1; i<=metaData.getColumnCount(); i++ ) {
						MetaData md = new MetaData() ;
						md.setCatalogName( metaData.getCatalogName(i) ) ;
						md.setColumnDisplaySize( metaData.getColumnDisplaySize(i) ) ;
						md.setColumnLabel( metaData.getColumnLabel(i) ) ;
						md.setColumnName( metaData.getColumnName(i) ) ;
						md.setColumnType( metaData.getColumnType(i) ) ;
						md.setColumnTypeName( metaData.getColumnTypeName(i) ) ;
						md.setPrecision( metaData.getPrecision(i) ) ;
						md.setScale( metaData.getScale(i) ) ;
						md.setSchemaName( metaData.getSchemaName(i) ) ;
						md.setTableName( metaData.getTableName(i) ) ;
						if ( md.getColumnTypeName().equals("timestamp")) {
							md.setColumnClass( java.sql.Timestamp.class ) ; //sql server 時名稱 會出現 [B，所以強制指定
						} else {
							md.setColumnClass( Class.forName(metaData.getColumnClassName(i)) ) ;
						}
						metaDatas.put( md.getColumnName(), md ) ;
						logger.debug(md.toString());
					}
					ps.close();
					rs.close();
					DatabaseMetaData meta=conn.getMetaData();
					String msg = tableName + " PRIMARY KEY ==>" ;
					try (ResultSet tables = meta.getTables(null, null, null, new String[] { "TABLE" })) {
					    while (tables.next()) {
					        String tableName2 = tables.getString("TABLE_NAME");
					        if ( !tableName2.equalsIgnoreCase(tableName) )
					        	continue ;
					        String catalog = tables.getString("TABLE_CAT");
					        String schema = tables.getString("TABLE_SCHEM");
					        try (ResultSet primaryKeys = meta.getPrimaryKeys(catalog, schema, tableName2)) {
					            while (primaryKeys.next()) {
					            	MetaData md = metaDatas.get( primaryKeys.getString("COLUMN_NAME") ) ;
					            	md.setPk(true);
					            	msg += md.getColumnName() + "," ;
					            	pk.add(md) ;
					            }
					        }
					    }
					}
					//logger.debug( msg );
				} catch(Exception ex) {
					ex.printStackTrace();
				}
				return null;
			}
		});

	}

	private <T> Object convert( Object obj, Class<T> requiredType ) {
		return ObjectConverter.convert(obj, requiredType ) ;
	}

	private Map<String, Method> setMethods = new HashMap<String, Method>() ;
	private void setValue( Object valueObject, MetaData md, Object value ) throws NoSuchMethodException {
		Method method = setMethods.get(valueObject.getClass().getName()+md.getColumnName()) ;
		if ( method == null ) {
			Method[] methods = valueObject.getClass().getMethods() ;
			for( Method m : methods ) {
				if ( m.getName().equalsIgnoreCase("set"+md.getColumnName()) || m.getName().equalsIgnoreCase("set"+md.getColumnName().replace("_", ""))) {
					if ( m.getParameterCount() == 1 ) {
						method = m ;
						setMethods.put(valueObject.getClass().getName()+md.getColumnName(), method );
						break;
					}
				}
			}
		}
		if ( method == null )
			throw new NoSuchMethodException( tableName + " " + md.getColumnName()) ;

		Object newTypeValue = convert( value, method.getParameterTypes()[0] ) ;
		if ( newTypeValue instanceof String )
			newTypeValue = ((String) newTypeValue).trim() ;

		try {
			if ( logger.isDebugEnabled() ) {
				if ( value != null )
					logger.debug( method.getName() + "(" + newTypeValue.getClass().getName() + " value=" + newTypeValue + ")" );
				else
					logger.debug( method.getName() + "(" +"value=null" + ")" ) ;
			}
			method.invoke(valueObject, newTypeValue );
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	private Map<String, Method> getMethods = new HashMap<String, Method>() ;
	private Object getValue( Object valueObject, MetaData md ) throws NoSuchMethodException {
		Method method = getMethods.get(valueObject.getClass().getName()+md.getColumnName()) ;
		if(method == null) {
			Method[] methods = valueObject.getClass().getMethods() ;
			for( Method m : methods ) {
				if ( m.getName().equalsIgnoreCase("get"+md.getColumnName())
	  			  || m.getName().equalsIgnoreCase("is"+md.getColumnName())
				  || m.getName().equalsIgnoreCase("is"+md.getColumnName().replace("_", ""))
				  || m.getName().equalsIgnoreCase("get"+md.getColumnName().replace("_", ""))) {
					if ( m.getParameterCount() == 0 ) {
						method = m ;
						getMethods.put(valueObject.getClass().getName()+md.getColumnName(), method );
						break;
					}
				}
			}
		}

		if ( method == null )
			throw new NoSuchMethodException(md.getColumnName()) ;

		Object ret = null;
		try {
			ret = method.invoke(valueObject);
		} catch (Exception e) {
			e.printStackTrace();
		}
		if ( ret instanceof String )
			ret = ((String) ret).trim() ;
		//logger.debug( "getValue({},{})", ret, md.getColumnClass().getName() + md.getColumnClass().getSimpleName() + md.getColumnClass().getTypeName() ) ;
		return convert(ret, md.getColumnClass() ) ;
	}
	
	@Override
	@Transactional
	public void create( Collection<? extends ValueObject> objs ) {
		Statement stat = new Statement() ;
		stat.append("INSERT INTO") ;
		stat.append( tableName ) ;
		stat.append("(") ;
		int i = 0 ;
		for( String columnName : metaDatas.keySet() ) {
			MetaData md = metaDatas.get(columnName) ;
			if ( i++ > 0 )
				stat.append(",") ;
			stat.append( md.getColumnName() );
		}
		stat.append(")") ;
		stat.append("VALUES(") ;
		stat.repeat("?", ",", metaDatas.size() ) ;
		stat.append(")") ;

	    jdbcTemplate.batchUpdate( stat.getSqlString(), new BatchPreparedStatementSetter() {
		    String s = stat.getSqlString() ;
	    	Iterator<? extends ValueObject> valueObjects = objs.iterator();
			@Override
			public void setValues(PreparedStatement ps, int i) throws SQLException {
				ValueObject obj = valueObjects.next() ;
				//System.out.println( obj );
				int j = 0 ;
				for( String columnName : metaDatas.keySet() ) {
					MetaData md = metaDatas.get(columnName) ;
					if ( columnName.equals("created_ts") || columnName.equals("updated_ts") ) {
						ps.setObject( j+1, java.sql.Timestamp.valueOf( LocalDateTime.now() ) );
					} else {
						try {
							Object o = getValue( obj, md ) ;
							//System.out.println(md.getColumnName()+"-->"+o) ;
							if ( logger.isDebugEnabled() ) {
								s = s.replaceFirst("\\?", (o!=null)?o.toString():"null" ) ;
							}
							ps.setObject( j+1, o );
						} catch (java.lang.NoSuchMethodException ex) {
							logger.warn("{} ==> not found", md.getColumnName());
							ps.setObject( j+1, null );
							if ( logger.isDebugEnabled() ) {
								s = s.replaceFirst("\\s", "null") ;
							}
						}
					}
					j++;
				}
				logger.debug("{}", s );
			}

			@Override
			public int getBatchSize() {
				return objs.size() ;
			}
		  });

	}

	@Override
	@Transactional
	public void deleteByIDs( Collection<String> ids ) {
		Statement stat = new Statement() ;
		stat.append("DELETE FROM") ;
		stat.append( tableName + " " ) ;
		SQLWhere where = new SQLWhere() ;
		where.and("id IN (?)", ids ) ;
		stat.append( where.toSQL() ) ;
		stat.addValues( where.getValues() );
		logger.debug( stat.dump() );
//		logger.debug( stat.getSqlString() );
//		for( Object obj : stat.getValues() ) {
//			logger.debug( "," + obj.toString() );
//		}
		jdbcTemplate.update( stat.getSqlString() , stat.getValues().toArray() ) ;
	}

	@Override
	public void create( ValueObject obj ) {
		List<ValueObject> list = new ArrayList<ValueObject>(1) ;
		list.add(obj) ;
		create( list ) ;
	}

	@Override
	public void update( ValueObject obj ) {
		if ( pk.size() == 0 )
			throw new RuntimeException("PK must be required to perform the update operation");
		Statement stat = new Statement() ;
		stat.append("UPDATE " + tableName ) ;
		stat.append("SET") ;
		int fieldCount = 0 ;
		SQLWhere where = new SQLWhere() ;
		for( String columnName : metaDatas.keySet() ) {
			MetaData md = metaDatas.get(columnName) ;
			if ( md.isPk() ) {
				try {
					where.and(md.getColumnName() + "=?", getValue(obj, md) ) ;
				} catch (NoSuchMethodException e) {
					throw new RuntimeException( "PK must be required" ) ;
				}
			} else {
				if ( columnName.equals("created_ts")) {
					continue ;
				}
				if ( columnName.equals("updated_ts")) {
					stat.addValue( java.sql.Timestamp.valueOf( LocalDateTime.now() ) );
				} else {
					try {
						stat.addValue( getValue(obj, md) );
					} catch (NoSuchMethodException e) {
						continue ;
					}
				}
				if ( fieldCount++ > 0 )
					stat.append(",") ;
				stat.append(md.getColumnName() + "=?" );

			}
		}
		stat.append( where.toSQL() ) ;
		stat.addValues( where.getValues() );

		logger.debug( stat.dump() ) ;
		jdbcTemplate.update( stat.getSqlString(), stat.getValues().toArray() ) ;
	}

	@Override
	public void delete( ValueObject obj ) {
		if ( pk.size() == 0 )
			throw new RuntimeException("PK must be required to perform the update operation");
		Statement stat = new Statement() ;
		stat.append("DELETE FROM " + tableName ) ;
		SQLWhere where = new SQLWhere() ;

		for( MetaData md : pk ) {
			try {
				where.and(md.getColumnName() + "=?", getValue(obj, md) ) ;
			} catch (NoSuchMethodException e) {
				throw new RuntimeException( "PK must be required" ) ;
			}
		}
		stat.append( where.toSQL() ) ;
		stat.addValues( where.getValues() );

		logger.debug( stat.dump() ) ;
		jdbcTemplate.update( stat.getSqlString(), stat.getValues().toArray() ) ;
	}

	@Override
	public void deleteByPK(Object... pkValues) {
		Statement stat = new Statement() ;
		stat.append("DELETE FROM " + tableName ) ;

		if ( pk.size() == 0 || pk.size() != pkValues.length )
			throw new RuntimeException( "PK length no match" );

		SQLWhere where = new SQLWhere() ;
		int idx=0;
		for( MetaData md : pk ) {
			where.and(md.getColumnName() + "=?", ObjectConverter.convert(pkValues[idx++], md.getColumnClass()) ) ;
		}
		stat.append( where.toSQL() ) ;
		stat.addValues( where.getValues() );

		logger.debug( stat.dump() ) ;
		jdbcTemplate.update( stat.getSqlString(), stat.getValues().toArray() ) ;
	}

	@Override
	public void empty() {
		Statement stat = new Statement() ;
		stat.append( "DELETE FROM " + tableName ) ;
		stat.append( "WHERE 1=1" ) ;
		logger.debug( stat.dump() ) ;
		jdbcTemplate.update( stat.getSqlString(), stat.getValues().toArray() ) ;
	}

	public class DataRowMapper<T> implements RowMapper<T> {
		Class<T> type ;
		public DataRowMapper( Class<T> type ) {
			this.type = type ;
		}

        public T mapRow(ResultSet rs, int rowNum) throws SQLException {
        	try {
	        	int idx=1;
	        	T valueObject = type.newInstance() ;
	        	for( String columnName : metaDatas.keySet() ) {
	        		MetaData md = metaDatas.get(columnName) ;
	        		try {
	        			setValue( valueObject, md, rs.getObject(idx++) ) ;
	        		} catch(Exception ex) {
	        			ex.printStackTrace();
	        		}
	        	}
	        	return valueObject ;
        	} catch (Exception ex) {
        		ex.printStackTrace();
        		throw new RuntimeException( ex.getMessage() ) ;
        	}
        }
	}

	@Override
	public boolean exists(Object...pkValues) {
		if ( pk.size()==0 || pk.size() != pkValues.length )
			throw new RuntimeException( "PK length no match" );

		Statement stat = new Statement() ;
		stat.append( "SELECT count(*) FROM " + tableName ) ;

		SQLWhere where = new SQLWhere() ;
		int idx=0;
		for( MetaData md : pk ) {
			where.and(md.getColumnName() + "=?", ObjectConverter.convert(pkValues[idx++], md.getColumnClass()) ) ;
		}
		stat.append( where.toSQL() ) ;
		stat.addValues( where.getValues() );

		logger.debug( stat.dump() ) ;
		if ( jdbcTemplate.queryForObject(stat.getSqlString(), stat.getValues().toArray(), Integer.class ) > 0 ) {
			return true ;
		} else {
			return false ;
		}
	}

	@Override
	public <T> List<T> findBySQL( Class<T> type, String joinDesc, SQLWhere where ) {

		Statement stat = new Statement() ;
		stat.append( "SELECT ") ;

		int idx=0;
    	for( String columnName : metaDatas.keySet() ) {
    		MetaData md = metaDatas.get(columnName) ;
    		if ( idx++ > 0 ) {
    			stat.append( "," ) ;
    		}
    		stat.append( tableName + "." + md.getColumnName() ) ;
    	}
		stat.append("FROM " + tableName ) ;

		if ( joinDesc != null )
			stat.append( joinDesc ) ;

		stat.append( where.toSQL() ) ;
		stat.addValues( where.getValues() );

		logger.debug( stat.dump() ) ;
		try {
			return jdbcTemplate.query(stat.getSqlString(), stat.getValues().toArray(), new DataRowMapper<T>( type ) );
		} catch(EmptyResultDataAccessException ex) {
			return null;
		}

	}

	@Override
	public Collection<String> findIDsBySQL( String joinDesc, SQLWhere where ) {

		Statement stat = new Statement() ;
		stat.append( "SELECT RTRIM(" + tableName + ".id)") ;
		stat.append("FROM " + tableName ) ;

		if ( joinDesc != null )
			stat.append( joinDesc ) ;

		if ( where != null ) {
			stat.append( where.toSQL() ) ;
			stat.addValues( where.getValues() );
		}

		logger.debug( stat.dump() ) ;
		return jdbcTemplate.queryForList(stat.getSqlString(), stat.getValues().toArray(), String.class ) ;
	}

	@Override
	public <T> T findByPK( Class<T> type, Object... pkValues ) {
		if ( pk.size()==0 || pk.size() != pkValues.length )
			throw new RuntimeException( "PK length no match" );

		Statement stat = new Statement() ;
		stat.append( "SELECT") ;

		int idx=0;
    	for( String columnName : metaDatas.keySet() ) {
    		MetaData md = metaDatas.get(columnName) ;
    		if ( idx++ > 0 ) {
    			stat.append( "," ) ;
    		}
    		stat.append( md.getColumnName() ) ;
    	}
		stat.append("FROM " + tableName ) ;

		SQLWhere where = new SQLWhere() ;
		idx=0;
		for( MetaData md : pk ) {
			where.and(md.getColumnName() + "=?", ObjectConverter.convert(pkValues[idx++], md.getColumnClass()) ) ;
		}
		stat.append( where.toSQL() ) ;
		stat.addValues( where.getValues() );

		logger.debug( stat.dump() ) ;
		try {
			return jdbcTemplate.queryForObject(stat.getSqlString(), stat.getValues().toArray(), new DataRowMapper<T>( type ) );
		} catch(EmptyResultDataAccessException ex) {
			return null;
		}

	}

	@Override
	public List<String> findAllIDs() {
		String sql = "SELECT RTRIM(id) FROM " + tableName ;
		return jdbcTemplate.queryForList(sql, String.class) ;
	}

	@Override
	public List<String> findAllIDs( String orderDesc ) {
		String sql = "SELECT RTRIM(id) FROM " + tableName ;
		if ( orderDesc != null )
			sql += " ORDER BY " + orderDesc ;
		return  jdbcTemplate.queryForList(sql, String.class) ;
	}

	@Override
	public int rowCount() {
		Statement stat = new Statement() ;
		stat.append( "SELECT count(*) FROM " + tableName ) ;

		logger.debug( stat.dump() ) ;
		return jdbcTemplate.queryForObject(stat.getSqlString(), Integer.class );
	}

	@Override
	public int countByFilter( SQLWhere where ) {
		Statement stat = new Statement() ;
		stat.append( "SELECT count(*) FROM " + tableName ) ;
		stat.append( where.toSQL() ) ;
		logger.debug( stat.getSqlString() + " values size=" + where.getValues().length );
		return jdbcTemplate.queryForObject(stat.getSqlString(), Integer.class, where.getValues() );
	}

	@Override
	public void deleteByFilter( SQLWhere where ) {
		Statement stat = new Statement() ;
		stat.append( "DELETE FROM " + tableName ) ;
		stat.append( where.toSQL() ) ;
		stat.addValues( where.getValues() );

		logger.debug( stat.dump() ) ;
		jdbcTemplate.update(stat.getSqlString(), stat.getValues().toArray() );
	}

	@Override
	public <T> List<T> findAll( Class<T> type, String orderDesc ) {
		Statement stat = new Statement() ;
		stat.append( "SELECT ") ;

		int idx=0;
    	for( String columnName : metaDatas.keySet() ) {
    		MetaData md = metaDatas.get(columnName) ;
    		if ( idx++ > 0 ) {
    			stat.append( "," ) ;
    		}
    		stat.append( md.getColumnName() ) ;
    	}
		stat.append("FROM " + tableName ) ;
		if ( orderDesc != null )
			stat.append( "ORDER BY " + orderDesc ) ;
		return jdbcTemplate.query(stat.getSqlString(), new DataRowMapper<T>( type ) );
	}

	@Override
	public <T> List<T> findAll( Class<T> type) {
		Statement stat = new Statement() ;
		stat.append( "SELECT ") ;

		int idx=0;
    	for( String columnName : metaDatas.keySet() ) {
    		MetaData md = metaDatas.get(columnName) ;
    		if ( idx++ > 0 ) {
    			stat.append( "," ) ;
    		}
    		stat.append( md.getColumnName() ) ;
    	}
		stat.append("FROM " + tableName ) ;
		return jdbcTemplate.query(stat.getSqlString(), new DataRowMapper<T>( type ) );
	}

	@Override
	public boolean existsByFilter( SQLWhere where ) {
		int count = countByFilter( where ) ;
		if ( count > 0 )
			return true ;
		return false ;
	}

	@Override
	public <T> List<T> findByFilter( Class<T> type, SQLWhere where ) {
		Statement stat = new Statement() ;
		stat.append( "SELECT") ;

		int idx=0;
    	for( String columnName : metaDatas.keySet() ) {
    		MetaData md = metaDatas.get(columnName) ;
    		if ( idx++ > 0 ) {
    			stat.append( "," ) ;
    		}
    		stat.append( md.getColumnName() ) ;
    	}
		stat.append("FROM " + tableName ) ;
		stat.append( where.toSQL() ) ;
		stat.addValues( where.getValues() );

		logger.debug( stat.dump() ) ;
		return jdbcTemplate.query(stat.getSqlString(), new DataRowMapper<T>(type), stat.getValues().toArray());
	}

	@Override
	public <T> List<T> findByFilter( Class<T> type, SQLWhere where, String orderDesc ) {
		Statement stat = new Statement() ;
		stat.append( "SELECT ") ;

		int idx=0;
    	for( String columnName : metaDatas.keySet() ) {
    		MetaData md = metaDatas.get(columnName) ;
    		if ( idx++ > 0 ) {
    			stat.append( "," ) ;
    		}
    		stat.append( md.getColumnName() ) ;
    	}
		stat.append(" FROM " + tableName ) ;
		stat.append( where.toSQL() ) ;
		stat.addValues( where.getValues() );
		if ( orderDesc != null )
			stat.append( "ORDER BY " + orderDesc ) ;
		logger.debug( stat.dump() ) ;
		return jdbcTemplate.query(stat.getSqlString(), new DataRowMapper<T>(type), stat.getValues().toArray());
	}

	@Override
	public List<String> findIDsByFilter( SQLWhere where ) {
		Statement stat = new Statement() ;
		stat.append( "SELECT RTRIM(id) FROM " + tableName ) ;
		stat.append( where.toSQL() ) ;
		stat.addValues(where.getValues() );

		logger.debug( stat.dump() ) ;
		return jdbcTemplate.queryForList(stat.getSqlString(), stat.getValues().toArray(), String.class ) ;
	}

	@Override
	public List<String> findIDsByFilter( SQLWhere where, String orderDesc ) {
		Statement stat = new Statement() ;
		stat.append( "SELECT RTRIM(id) FROM " + tableName ) ;
		stat.append( where.toSQL() ) ;
		stat.addValues(where.getValues() );
		if ( orderDesc != null )
			stat.append( "ORDER BY " + orderDesc ) ;

		logger.debug( stat.dump() ) ;
		List<String> ids = jdbcTemplate.queryForList(stat.getSqlString(), stat.getValues().toArray(), String.class );
		return ids ;
	}
}
