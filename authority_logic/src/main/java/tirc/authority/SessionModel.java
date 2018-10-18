package tirc.authority;

public interface SessionModel {
	Session findSession( String sessionID ) ;
	void releaseSession( Session session ) ;
	Session createSession(String account, String password, String desc, String version);
	void setAuthModel(AuthorityModelImpl authModel);
}
