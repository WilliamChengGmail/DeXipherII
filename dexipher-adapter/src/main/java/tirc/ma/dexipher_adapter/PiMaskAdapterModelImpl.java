package tirc.ma.dexipher_adapter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import tirc.authority.Session;
import tirc.ma.dexipher_model.Panel;
import tirc.ma.dexipher_model.PiMask;
import tirc.ma.dexipher_model.PiMaskModel;
//@Component
public class PiMaskAdapterModelImpl implements PiMaskModel{
	private static Logger logger = LoggerFactory.getLogger( PiMaskAdapterModelImpl.class ) ;
	private Gson gson = new Gson(); 
	
	@Override
	public void create(Session session, PiMask piMask) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"POST","api/piMask",null,gson.toJson(piMask));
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
	public List<PiMask> findAll(Session session) {
		//OBJECT RETURNED
		List<PiMask> list = new ArrayList<PiMask>();
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET","api/piMask",null,null);
			
			if(response != null) {
				list = gson.fromJson(response, new TypeToken<List<PiMask>>(){}.getType());
			}			
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return list;
	}

	@Override
	public void update(Session session, PiMask piMask) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"PUT","api/piMask/"+piMask.getId().trim(),null,gson.toJson(piMask));
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
	}
}
