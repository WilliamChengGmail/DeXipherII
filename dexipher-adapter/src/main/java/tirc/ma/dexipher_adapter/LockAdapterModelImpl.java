package tirc.ma.dexipher_adapter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;

import tirc.authority.Session;
import tirc.ma.dexipher_model.LockModel;

public class LockAdapterModelImpl implements LockModel {
	private static Logger logger = LoggerFactory.getLogger( LockAdapterModelImpl.class ) ;
	private Gson gson = new Gson(); 

	@Override
	public boolean lock(Session session, String id) {
		//OBJECT RETURNED
		boolean result = false;
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session, "POST", "api/lock/"+id.trim(), null, null);
			if(response != null) {
				result = gson.fromJson(response, Boolean.class);
			}	
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return result;
	} 

	@Override
	public boolean unlock(Session session, String id) {
		//OBJECT RETURNED
		boolean result = false;
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session, "DELETE", "api/lock/"+id.trim(), null, null);
			
			if(response != null) {
				result = gson.fromJson(response, Boolean.class);
			}	
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return result;
	}
	
	@Override
	public void alive(Session session) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session, "PUT", "api/lock/alive", null, null);
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
	}
	
	@Override
	public boolean isExecutable(Session session, String id) {
		//OBJECT RETURNED
		boolean result = false;
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session, "GET", "api/lock/"+id.trim()+"/executable", null, null);
			
			if(response != null) {
				result = gson.fromJson(response, Boolean.class);
			}	
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return result;
	} 
}
