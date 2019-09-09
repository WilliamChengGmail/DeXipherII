package tirc.ma.dexipher_model;

import javax.sql.DataSource;

//import org.apache.tomcat.jdbc.pool.DataSource;
import org.apache.tomcat.jdbc.pool.PoolProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import com.sun.jna.platform.win32.Advapi32Util;
import com.sun.jna.platform.win32.WinReg;
import com.zaxxer.hikari.HikariConfig;

import tirc.ma.dexipher_config.ServerSettings;
/*
 	<!-- 
	<bean id="dataSource" primary="true" class="org.apache.tomcat.jdbc.pool.DataSource" destroy-method="close">
        <property name="driverClassName" value="com.microsoft.sqlserver.jdbc.SQLServerDriver" />
        <property name="url" value="jdbc:sqlserver://192.168.1.58" />
        <property name="username" value="DeXipher2" />
        <property name="password" value="DeXipher2" />
    </bean>
    -->
 */
public class DataSourceBean {

	private static final Logger logger = LoggerFactory.getLogger(DataSourceBean.class);

	private boolean hikariDataSourceUsed = true;
	
	public boolean isHikariDataSourceUsed() {
		return hikariDataSourceUsed;
	}

	public void setHikariDataSourceUsed(boolean hikariDataSourceUsed) {
		this.hikariDataSourceUsed = hikariDataSourceUsed;
	}
	
	@Bean(destroyMethod = "close")
    @Primary
    public DataSource dataSource() {  
    	    	
    	String db_url = ServerSettings.getInstance().getDb_url();
    	if (null==db_url || db_url.isEmpty()) {
        	String tcpPort = "";  // default ms sql port
    		Object obj = Advapi32Util.registryGetValue(WinReg.HKEY_LOCAL_MACHINE, 
        			"SOFTWARE\\Microsoft\\Microsoft SQL Server\\DEXIPHER\\MSSQLServer\\SuperSocketNetLib\\Tcp", "TcpPort");        	
        	if (null!=obj) {
        		tcpPort = (String)obj;
        	}
        	logger.debug("db port:{}", tcpPort);
        	if (tcpPort.isEmpty()) {
        		db_url = String.format(ServerSettings.DB_CONN_URL_STR, "127.0.0.1");
        	} else {
        		db_url = String.format(ServerSettings.DB_CONN_URL_STR, "127.0.0.1:"+tcpPort);
        	}
    	} else {
    		db_url = String.format(ServerSettings.DB_CONN_URL_STR, db_url);
    	}
    	logger.info("db url:{}", db_url);
    	
    	String db_username = ServerSettings.getInstance().getDb_username();
    	if (null==db_username || db_username.isEmpty()) {
    		db_username = ServerSettings.DEFAULT_DB_USER;
    	}
    	
    	String db_password = ServerSettings.getInstance().getDb_username();
    	if (null==db_password || db_password.isEmpty()) {
    		db_password = ServerSettings.DEFAULT_DB_PASSWORD;
    	}
    	
    	DataSource dataSource;
    	if (hikariDataSourceUsed) {
    		dataSource = createHikariDataSource(db_url, db_username, db_password);
    	} else {
    		dataSource = createTomcatDataSource(db_url, db_username, db_password);
    	}
    	logger.info("DataSouce ClassName: {}", dataSource.getClass().getName());

    	return dataSource;       

    }
	
    //#394 - using hikari datasource, hikari has the better performance than tomcat. 
    private DataSource createHikariDataSource(String db_url, String db_username, String db_password) {
        HikariConfig config = new com.zaxxer.hikari.HikariConfig();        
        config.setConnectionTestQuery("SELECT 1");
        config.setMinimumIdle(1);
        config.setMaximumPoolSize(5);
        config.setPoolName("hikariPool");
        config.setDriverClassName("com.microsoft.sqlserver.jdbc.SQLServerDriver");        
        config.setJdbcUrl(db_url);
        config.setUsername(db_username);
        config.setPassword(db_password);
        
        DataSource dataSource = new com.zaxxer.hikari.HikariDataSource(config);
        return dataSource;    	
    }
    
    private DataSource createTomcatDataSource(String db_url, String db_username, String db_password) {
    	PoolProperties p = new PoolProperties();
        p.setValidationQuery("SELECT 1");
        p.setValidationQueryTimeout(1000);
        p.setTestOnBorrow(true);
        p.setRemoveAbandoned(true);
        p.setRemoveAbandonedTimeout(60);
        p.setDriverClassName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        p.setUrl(db_url);
        p.setUsername(db_username);
        p.setPassword(db_password);
        
        org.apache.tomcat.jdbc.pool.DataSource dataSource = new org.apache.tomcat.jdbc.pool.DataSource();
    	dataSource.setPoolProperties(p);    	
    	return dataSource;
    }


    
}