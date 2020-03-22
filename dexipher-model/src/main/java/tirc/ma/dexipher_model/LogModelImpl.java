package tirc.ma.dexipher_model;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.transaction.annotation.Transactional;

import tirc.authority.Session;
import tirc.ma.dexipher_config.ServerSettings;
import tirc.ma.dexipher_config.VersionInfo;
import tirc.ma.dexipher_config.VersionInfo.Item;
import tirc.tool.rdbasst.GenericsDAO;
import tirc.tool.rdbasst.ObjectConverter;
import tirc.tool.rdbasst.SQLWhere;

public class LogModelImpl implements LogModel {
	private static final Logger logger = LoggerFactory.getLogger(LogModelImpl.class) ;
	@Autowired private GenericsDAO logDAO ;
	@Autowired private GenericsDAO nicknameDAO ;
	@Autowired private JdbcTemplate jdbcTemplate ;

	@Transactional
	@Override
	public void create(Log log) {
		try {
			logDAO.create(log);			
		}catch(Exception e) {
			logger.error(getClass().getName(),e);
		}
	}

	@Override
	public List<Log> findAll(Session session) {
		String sql="SELECT log.*,name.value "+
		           "FROM " + logDAO.getTableName() + " as log " +
				   "LEFT JOIN " + nicknameDAO.getTableName() + " as name " +
		           "ON log.dexipher_sn = name.id  "+
		           "ORDER BY log.created_ts desc";
		
		List<Log> logs = null;
		try {
			logs = jdbcTemplate.query(sql, new Mapper() ) ;
		} catch (EmptyResultDataAccessException ex) {
			return null;
		}
		return logs;
	}

	@Override
	public Log findByID(Session session, String logID) {
		String sql="SELECT log.*,name.value "+
		           "FROM " + logDAO.getTableName() + " as log " +
				   "LEFT JOIN " + nicknameDAO.getTableName() + " as name " +
		           "ON log.dexipher_sn = name.id  "+
		           "WHERE log.id=? ";
		
		Log log = null;
		try {
			log = jdbcTemplate.queryForObject(sql, new Mapper() ,logID) ;
		} catch (EmptyResultDataAccessException ex) {
			return null;
		}
		return log;
	}

	@Override
	public List<Log> findByFilter(Session session, String instrumentSn, String dexipherSn, ELogType logType,String packageName,
			String sourceType, EAction action, String detail, String account, LocalDate begin, LocalDate end,String nickname,String sourceId) {
		String sql="SELECT log.*,name.value "+
		           "FROM " + logDAO.getTableName() + " as log " +
				   "LEFT JOIN " + nicknameDAO.getTableName() + " as name " +
		           "ON log.dexipher_sn = name.id  ";
		
		SQLWhere where = new SQLWhere(SQLWhere.NullMode.IGNORE) ;
		where.and( "instrument_sn like ? ", ((instrumentSn==null)?null:"%"+instrumentSn+"%") ) ;
		where.and( "dexipher_sn like ? ", ((dexipherSn==null)?null:"%"+dexipherSn+"%") ) ;
		where.and( "log_type = ? ", ((logType==null)?null:logType.getSN()) ) ;
		where.and( "package_name like ? ", ((packageName==null)?null:"%"+packageName+"%") ) ;
		where.and( "source_type like ? ", ((sourceType==null)?null:"%"+sourceType+"%") ) ;
		where.and( "action = ? ", ((action==null)?null:action.getSN()) ) ;
		where.and( "detail like ? ", ((detail==null)?null:"%"+detail+"%") ) ;
		where.and( "account like ? ", ((account==null)?null:"%"+account+"%") ) ;
		where.and( "name.value like ? ", ((nickname==null)?null:"%"+nickname+"%") ) ;
		where.and( "source_id like ? ", ((sourceId==null)?null:"%"+sourceId+"%") ) ;
		LocalDateTime bt = null ;
		if ( begin != null ) {
			bt = LocalDateTime.of(begin.getYear(), begin.getMonthValue(), begin.getDayOfMonth(), 0, 0, 0) ;
		}
		LocalDateTime et = null ;
		if ( end != null ) {
			et = LocalDateTime.of(end.getYear(), end.getMonthValue(), end.getDayOfMonth(), 23, 59, 59 ) ;
		}
		where.and( "created_ts >= ? ", ObjectConverter.convert(bt, java.sql.Timestamp.class)) ;
		where.and( "created_ts <= ? ", ObjectConverter.convert(et, java.sql.Timestamp.class)) ;
		String order = " ORDER BY log.created_ts desc";
		return jdbcTemplate.query(sql+where.toSQL()+order,new Mapper(),where.getValues());
	}

	@Transactional
	@Override
	public void delete(Session session, String logID) {
		logDAO.deleteByPK(logID);
	}
	
	@Override
	public String getNickname(Session session, String dexipherSn) {
		/*[FIX] GenericsDAOImpl throws runtime exception when dexipherSn is null.
		 * <T> T findByPK( Class<T> type, Object... pkValues);  pkValues cannot be null.
		 */
		if(dexipherSn == null)
			return null;
		
		Nickname obj = nicknameDAO.findByPK(Nickname.class, dexipherSn);
		if(obj != null)
			return obj.getValue();
		else
			return null;
	}
	@Override
	public void setNickname(Session session, Nickname nickname) {
		try {
			nicknameDAO.create(nickname);
		}catch(DuplicateKeyException e) {
			nicknameDAO.update(nickname);
		}	
	}
	protected class Mapper implements RowMapper<Log> {
		public Log mapRow(ResultSet rs, int rowNum) throws SQLException {
			Log log = new Log() ;
			log.setId(rs.getString(1));
			log.setInstrumentSn(rs.getString(2));
			log.setDexipherSn(rs.getString(3));
			log.setLogType(ELogType.parse(rs.getInt(4)));
			log.setPackageName(rs.getString(5));
			log.setSourceType(rs.getString(6));
			log.setSourceId(rs.getString(7));
			log.setAction(EAction.parse(rs.getInt(8)));
			log.setDetail(rs.getString(9));
			log.setAccount(rs.getString(10));
			log.setCreatedTs(rs.getString(11));
			log.setNickname(rs.getString(12));
			return log;
		}
	}
	@Override
	public List<String> findAllInstrumentSn(Session session) {
		String sql="SELECT DISTINCT log.instrument_sn "+
		           "FROM " + logDAO.getTableName() + " as log "+
		           "WHERE log.instrument_sn != 'null';";
		return jdbcTemplate.queryForList(sql,String.class);
	}

	@Override
	public List<String> findAllDexipherSn(Session session) {
		String sql="SELECT DISTINCT log.dexipher_sn "+
		           "FROM " + logDAO.getTableName() + " as log "+
		           "WHERE log.dexipher_sn != 'null';";
		return jdbcTemplate.queryForList(sql,String.class);
	}

	@Override
	public ServerInfo getServerInfo() {
		ServerInfo info = new ServerInfo();
		info.setVersionInfo(VersionInfo.getInstance().getItem(Item.VERSION));
		
		String path = ServerSettings.getInstance().getFrame_location();
		Path p = Paths.get(path);
		File f = new File(p.getRoot().toString());
		long freeSpace = 0;
		if(f.exists() ) 
			freeSpace = f.getFreeSpace()/1024/1024/1024;
		info.setFreeSpace(freeSpace);
		
		return info;
			
	}
	
	@Override
	public void create(Session session, String instrumentSn,EAction action, Class<?> sourceType, String sourceId,
			String object,String note) {
		try {
			Log log = new Log();
			log.setId(UUID.randomUUID().toString());
			log.setLogType(ELogType.OPERATION);
			log.setPackageName(getClass().getPackage().getName());
			log.setCreatedTs(ObjectConverter.convert(LocalDateTime.now(), String.class));
			log.setDexipherSn(session.getSn());
			log.setAccount(session.getAccount());
			log.setNickname(getNickname(session, session.getSn()));
			
			log.setInstrumentSn(instrumentSn);
			log.setAction(action);

			//#606 - Log訊息及Report支援多國語系			
			//log.setSourceType(sourceType==null?null:sourceType.getSimpleName());
			if (null != sourceType) {
				log.setSourceType("@@auditlog.src."+sourceType.getSimpleName());
			}
			
			log.setSourceId(sourceId);
			
			//#606 - Log訊息及Report支援多國語系			
			if(note != null) {
				if (note.startsWith("@@")) {
					log.setDetail(note);
				} else {
					log.setDetail(log.getAccount()+" "+log.getAction().toString().toLowerCase()+" "+object+"("+note+")");
				}
			} else {
				log.setDetail(log.getAccount()+" "+log.getAction().toString().toLowerCase());
			}
			
			create(log);
		}catch(Exception e) {
			logger.error(getClass().getName(),e);
		}
	}
	@Override
	public void createError(Session session, Exception exception) {
		try {
			Log log = new Log();
			log.setId(UUID.randomUUID().toString());
			log.setLogType(ELogType.SOFTWARE_ERR);
			log.setAction(EAction.ERROR);
			log.setPackageName("tirc.ma.dexipher_model");
			log.setCreatedTs(ObjectConverter.convert(LocalDateTime.now(), String.class));
			log.setDexipherSn(session.getSn());
			log.setAccount(session.getAccount());
			log.setNickname(getNickname(session, session.getSn()));
			log.setInstrumentSn(null);
			
			//#606 - Log訊息及Report支援多國語系	
			//log.setSourceType(exception.getClass().getSimpleName());
			log.setSourceType("@@auditlog.src.Exception");		
			
			log.setSourceId(null);
			log.setDetail(exception.getMessage());
			create(log);
		}catch(Exception e) {
			logger.error(getClass().getName(),e);
		}
	}
}
