package tirc.tool.rdbasst;

import java.sql.SQLException;
import java.util.Collection;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;

import org.springframework.jdbc.core.JdbcTemplate;

public interface GenericsDAO {

	String getTableName();

	void init() throws Exception;

	void create(ValueObject obj);
	void create(Collection<? extends ValueObject> obj);
	void update(ValueObject obj);
	void delete(ValueObject obj);

	void deleteByPK(Object... pkValues);
	<T> T findByPK( Class<T> type, Object... pkValues);

	void deleteByFilter(SQLWhere where);

	void empty();
	boolean exists(Object... pkValues);

	int rowCount();


	<T> List<T> findAll(Class<T> type);
	<T> List<T> findByFilter(Class<T> type, SQLWhere where);

	List<String> findAllIDs();
	List<String> findAllIDs(String orderDesc);
	List<String> findIDsByFilter(SQLWhere where);


	int countByFilter(SQLWhere where);

	boolean existsByFilter(SQLWhere where);

	<T> List<T> findAll(Class<T> type, String orderDesc);

	List<String> findIDsByFilter(SQLWhere where, String orderDesc);

	<T> List<T> findByFilter(Class<T> type, SQLWhere where, String orderDesc);

	void deleteByIDs(Collection<String> ids);

	<T> List<T> findBySQL(Class<T> type, String joinDesc, SQLWhere where);

	Collection<String> findIDsBySQL(String joinDesc, SQLWhere where);


}