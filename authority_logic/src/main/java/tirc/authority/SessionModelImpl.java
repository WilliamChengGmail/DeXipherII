package tirc.authority;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import javax.annotation.Resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import tirc.tool.rdbasst.ObjectConverter;

public class SessionModelImpl implements SessionModel {
	private static final Logger logger = LoggerFactory.getLogger(SessionModelImpl.class) ;
	@Resource
	private AuthorityModel authModel ;

	@Override
	public void setAuthModel(AuthorityModelImpl authModel) {
		this.authModel = authModel;
	}

	private Map<String, Session>sessions = new HashMap<String, Session>() ;

	@Override
	public Session findSession(String sessionID) {
		return sessions.get(sessionID) ;
	}

	@Override
	public void releaseSession( Session session ) {
		sessions.remove( session.getId() ) ;
	}

	@Override
	public Session createSession( String account, String password, String license, String version) {
		//logger.debug("createSession({},{},{})", account, password, license );
		tirc.authority.User user = authModel.findUserByAccount(account) ;
		if ( user == null ) {
			//logger.debug("{} not found", account );
			return null ;
		}
		if ( !user.isCorrectPassword(password) ) {
			//logger.debug("password error");
			return null;
		}
		if( !user.isEnabled() )
			return null;
		
		Session session = new Session() ;
		session.setId( UUID.randomUUID().toString() );
		session.setAccount( user.getAccount() );
		session.setPassword( user.getEncryption() );
		session.setUserName( user.getUserName() );
		session.setLicense( license ) ;
		session.setSn(version);

		session.setCreatedTS( ObjectConverter.convert( LocalDateTime.now(), String.class) );
		session.setUpdatedTS( ObjectConverter.convert( LocalDateTime.now(), String.class) );
		session.setDefaultDataRole( user.getDefaultDataRole() );
		session.setGrantedDataRoles( user.getGrantedDataRoles() );
		sessions.put(session.getId(), session) ;
		return session ;
	}

}
