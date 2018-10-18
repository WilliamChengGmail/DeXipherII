package tirc.ma.dexipher_adapter;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import tirc.authority.Session;
import tirc.ma.dexipher_model.KitEnc;
import tirc.ma.dexipher_model.KitEncModel;
//@Component
public class KitEncAdapterModelImpl implements KitEncModel{
	private static Logger logger = LoggerFactory.getLogger( KitEncAdapterModelImpl.class ) ;
	private Gson gson = new Gson(); 
	@Override
	public void create(Session session, KitEnc kitEnc) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"POST","api/kitEnc",null,gson.toJson(kitEnc));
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
	public KitEnc findByID(Session session, String id) {
		//OBJECT RETURNED
		KitEnc ke = null;
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET","api/kitEnc/"+id.trim(),null,null);
			
			if(response != null) {
				ke = gson.fromJson(response, KitEnc.class);
			}			
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return ke;
	}

	@Override
	public List<String> findAllKitEncIds(Session session) {
		//OBJECT RETURNED
		List<String> ids = new ArrayList<String>();
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET","api/kitEnc/id",null,null);
			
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
	public void deleteById(Session session, String id) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"DELETE","api/kitEnc/"+id.trim(),null,null);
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
	public void uploadKitEnc(Session session, String id, InputStream inputStream) throws IOException {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>();
			params.put("upload", null);
			byte[] bytes = IOUtils.toByteArray(inputStream);
			inputStream.close();
			String response = Util.sendRequest(session,"POST","api/kitEnc/"+id.trim(),params,Base64.encodeBase64String(bytes));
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
	public InputStream downloadKitEnc(Session session, String id) throws IOException {
		//OBJECT RETURNED
		InputStream is = null;
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>();
			params.put("download", null);
			Object response = Util.sendRequestForByteReturn(session,"GET",
					"api/kitEnc/"+id.trim(),params,null);
			
			if(response != null) {
				if(!(response instanceof String)) {
					byte[] imageByte = (byte[])response;
					is = new ByteArrayInputStream(imageByte);
				}
			}			
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		return is;
	}

}
