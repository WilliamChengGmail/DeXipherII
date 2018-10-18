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

import tirc.authority.Role;
import tirc.authority.Session;
import tirc.ma.dexipher_model.Panel;
import tirc.ma.dexipher_model.PanelModel;
import tirc.ma.dexipher_model.User;
import tirc.tool.rdbasst.Identifier;
//@Component
public class PanelAdapterModelImpl implements PanelModel {
	private static Logger logger = LoggerFactory.getLogger( PanelAdapterModelImpl.class ) ;
	private Gson gson = new Gson(); 
	@Override
	public void create(Session session, Panel panel) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"POST","api/panel",null,gson.toJson(panel));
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
	public Panel findByID(Session session, String panelID) {
		//OBJECT RETURNED
		Panel panel = null;
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET","api/panel/"+panelID,null,null);
			
			if(response != null) {
				panel = gson.fromJson(response, Panel.class);
			}			
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return panel;
	}

	@Override
	public Panel findByName(Session session, String panelName) {
		//OBJECT RETURNED
		Panel panel = null;
		
		try {			
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>(); 
			params.put("name", panelName.trim());
			String response = Util.sendRequest(session,"GET","api/panel",params,null);
			
			if(response != null) {				
				panel = gson.fromJson(response,Panel.class);
			}
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return panel;
	}

	@Override
	public List<String> findAll(Session session) {
		//OBJECT RETURNED
		List<String> ids = new ArrayList<String>();
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET","api/panel/id",null,null);
			
			if(response != null) {
				ids = gson.fromJson(response, new TypeToken<List<String>>(){}.getType());
			}			
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return ids;
	}

	@Override
	public void update(Session session, Panel panel) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"PUT","api/panel/"+panel.getId().trim(),null,gson.toJson(panel));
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
	public void delete(Session session, String panelID) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"DELETE","api/panel/"+panelID.trim(),null,null);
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
	public boolean existsByName(Session session, String panelName) {
		//OBJECT RETURNED
		boolean bExist = false;
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>(); 
			params.put("name", panelName.trim());

			String response = Util.sendRequest(session,"GET","api/panel/existence",params,null);
			
			if(response != null) {
				bExist = gson.fromJson(response, Boolean.class);
			}			
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		return bExist;
	}

}
