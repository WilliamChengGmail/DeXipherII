package tirc.ma.dexipher_model;

import tirc.authority.Session;

public interface LockModel {
	boolean lock(Session session, String id);
	boolean unlock(Session session, String id);
	void alive(Session session);
	boolean isExecutable(Session session, String id);
}
