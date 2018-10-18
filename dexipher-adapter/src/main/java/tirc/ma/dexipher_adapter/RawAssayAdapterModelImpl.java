package tirc.ma.dexipher_adapter;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;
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
import tirc.ma.dexipher_model.Bead;
import tirc.ma.dexipher_model.ClientInfo;
import tirc.ma.dexipher_model.EAssayWellStatus;
import tirc.ma.dexipher_model.EFrameFormat;
import tirc.ma.dexipher_model.EFrameType;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.RawAssay;
import tirc.ma.dexipher_model.RawAssayModel;
import tirc.ma.dexipher_model.RawAssayWell;

//@Component
public class RawAssayAdapterModelImpl implements RawAssayModel{
	private static Logger logger = LoggerFactory.getLogger( RawAssayAdapterModelImpl.class ) ;
	private Gson gson = new Gson(); 

	@Override
	public boolean existsByName(Session session, String assayName) {
		//OBJECT RETURNED
		boolean bExist = false;
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>(); 
			params.put("name", assayName.trim());
			String response = Util.sendRequest(session,"GET","api/rawAssay/existence",params,null);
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

	@Override
	public void setFrame(Session session, String rawAssayID, EFrameFormat format, int wellIdx, int frameIdx,
			EFrameType type, InputStream is) throws IOException {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>();
			params.put("format", format==null?null:format.toString());
			params.put("type", type==null?null:type.toString());

			byte[] bytes = IOUtils.toByteArray(is);
			String imageStr = Base64.encodeBase64String(bytes);
			
			String response = Util.sendRequest(session,"POST","api/rawAssay/"+rawAssayID+"/well/"
			+wellIdx+"/frame/"+frameIdx,params,gson.toJson(imageStr));

//						Util.sendUploadRequest(session, "api/rawAssay/"+rawAssayID+"/well/"
//					+wellIdx+"/frame/"+frameIdx,params, bytes);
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
	public InputStream getFrame(Session session, String rawAssayID, EFrameFormat format, int wellIdx, int frameIdx,
			EFrameType type) throws IOException {
		//OBJECT RETURNED
		InputStream is = null;
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>();
			params.put("format", format==null?null:format.toString());
			params.put("type", type==null?null:type.toString());
			Object response = Util.sendRequestForByteReturn(session,"GET",
					"api/rawAssay/"+rawAssayID.trim()+"/well/"+wellIdx+"/frame/"+frameIdx,params,null);
			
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

	@Override
	public List<String> findAllCategories(Session session) {
		//OBJECT RETURNED
		List<String> list = null;
		try {		
			
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET",
					"api/rawAssay/category",null,null);
			
			if(response != null) {
				list = gson.fromJson(response, new TypeToken<List<String>>(){}.getType());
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
	public List<String> findAllRawAssays(Session session) {
		//OBJECT RETURNED
		List<String> list = null;
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET",
					"api/rawAssay/id",null,null);
			
			if(response != null) {
				list = gson.fromJson(response, new TypeToken<List<String>>(){}.getType());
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
	public void deleteRawAssay(Session session, String id) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"DELETE","api/rawAssay/"+id.trim(),null,null);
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
	public RawAssay findRawAssayById(Session session, String rawAssayID) {
		//OBJECT RETURNED
		RawAssay rawAssay = null;
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET","api/rawAssay/"+rawAssayID,null,null);
			
			if(response != null) {
				rawAssay = gson.fromJson(response, RawAssay.class);
			}			
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return rawAssay;
	}

	@Override
	public List<RawAssayWell> findAllRawAssayWells(Session session,String rawAssayId){
		//OBJECT RETURNED
		List<RawAssayWell> list = null;
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET",
					"api/rawAssay/"+rawAssayId.trim()+"/rawAssayWell",null,null);
			
			if(response != null) {
				list = gson.fromJson(response, new TypeToken<List<RawAssayWell>>(){}.getType());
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
	public void updateAssayWell(Session session, String rawAssayID, int wellIdx, String desc, Collection<Bead> beads,
			EAssayWellStatus status, ERecognitionVersion version) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>(); 
			params.put("wellStatus", status.toString());
			params.put("version", version.toString());
			
			Map<String, String> payload = new HashMap<String, String>();
			payload.put("description", desc);
			payload.put("bead", gson.toJson(beads));
			
			String response = Util.sendRequest(session,
					"PUT","api/rawAssay/"+rawAssayID.trim()+"/well/"+wellIdx +"/bead",params,gson.toJson(payload));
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
	public void updateClientInfo(Session session, ClientInfo info) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"POST","api/clientInfo",null,gson.toJson(info));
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
	public List<ClientInfo> getAllClientInfo(Session session) {
		//OBJECT RETURNED
		List<ClientInfo> list = new ArrayList<ClientInfo>();
		
		try {
			//SEND POST REQUEST AND GET RESPONSE	
			String response = Util.sendRequest(session,"GET","api/clientInfo",null,null);
			
			if(response != null) {
				list = gson.fromJson(response, new TypeToken<List<ClientInfo>>(){}.getType());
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
	public void refresh(Session session, String rawAssayId) {
		try {		
			Map<String,String> params = new HashMap<String,String>(); 
			params.put("rawAssayId",rawAssayId);
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET","api/rawAssay/refresh",params,null);

		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
	}
	/*
	 Not Support 
	 */
	@Override
	public void checkAssaySuspend() {
		// TODO Auto-generated method stub
		
	}
}
