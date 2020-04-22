package tirc.ma.dexipher_model;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;

import org.springframework.scheduling.annotation.Scheduled;

import tirc.authority.Session;

public class LockModelImpl implements LockModel{
	Map<String, LockObject> map = new HashMap<String, LockObject>();
	private final int TIMEOUT = 30;
	
	@Override
	public synchronized boolean lock(Session session, String id) {
		 if(id==null)
			 return false;
		
		 if(map.containsKey(id)) {
			 LockObject lo = map.get(id);
			 if(lo.getUserId().equals(session.getId())) {
				 lo.setTimestamp(System.currentTimeMillis());
				 return true; 
			 }
		 }else {
			 map.put(id, new LockObject(session.getId(), id, System.currentTimeMillis()));
			 return true;
		 }
		 return false;
	}

	@Override
	public synchronized boolean unlock(Session session, String id) {
		if(id==null)
			 return false;
		
		if(map.containsKey(id)) {
			 LockObject lo = map.get(id);
			 if(lo.getUserId().equals(session.getId())) {
				 map.remove(id);
				 return true; 
			 }
		}
		return false;
	}

	@Override
	public synchronized void alive(Session session) {
		for(Entry<String, LockObject> entry : map.entrySet()) {
			LockObject lo = entry.getValue(); 
			if(lo.getUserId().equals(session.getId()))
				lo.setTimestamp(System.currentTimeMillis());
		}
	}
	
	@Scheduled(fixedRate = 30000 ) //check timeout 30 sec
	public synchronized void checkTimeout() {
        Iterator<Map.Entry<String, LockObject>> itr = map.entrySet().iterator(); 
        
        while(itr.hasNext()){ 
             Map.Entry<String, LockObject> entry = itr.next(); 
             LockObject lo = entry.getValue();
             
             if((System.currentTimeMillis() - lo.getTimestamp()) > TIMEOUT * 1000) {
            	 itr.remove(); 
             }	
        }
	}

	@Override
	public boolean isExecutable(Session session, String id) {
		if(id==null)
			 return false;
		
		if(map.containsKey(id)) {
			 LockObject lo = map.get(id);
			 return (lo.getUserId().equals(session.getId()));
		}
		return true;
	}
}
