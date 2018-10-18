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
import tirc.ma.dexipher_model.Calibration;
import tirc.ma.dexipher_model.CalibrationEnc;
import tirc.ma.dexipher_model.CalibrationModel;
//@Component
public class CalibrationAdapterModelImpl implements CalibrationModel{
	private static Logger logger = LoggerFactory.getLogger( CalibrationAdapterModelImpl.class ) ;
	private Gson gson = new Gson(); 
	@Override
	public void createEnc(Session session, CalibrationEnc calibrationEnc) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"POST","api/calibrationEnc",null,gson.toJson(calibrationEnc));
		} 
		catch (Exception e1) {
			e1.printStackTrace();
		}
	}

	@Override
	public CalibrationEnc findEnc(Session session, String instrumentModel, int lotId1, int lotId2) {
		//OBJECT RETURNED
		CalibrationEnc ce = null;
		
		try {			
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>(); 
			params.put("instrumentModel", instrumentModel.trim());
			params.put("lotId1", String.valueOf(lotId1));
			params.put("lotId2", String.valueOf(lotId2));
			String response = Util.sendRequest(session,"GET","api/calibrationEnc",params,null);
			
			if(response != null) {				
				ce = gson.fromJson(response,CalibrationEnc.class);
			}
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return ce;
	}

	@Override
	public List<String> findAllEncIds(Session session) {
		//OBJECT RETURNED
		List<String> ids = new ArrayList<String>();
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET","api/calibrationEnc/id",null,null);
			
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
	public void createCalibration(Session session, Calibration calibration) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"POST","api/calibration",null,gson.toJson(calibration));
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
	public CalibrationEnc findById(Session session, String id) {
		//OBJECT RETURNED
		CalibrationEnc ce = null;
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET","api/calibrationEnc/"+id.trim(),null,null);
			
			if(response != null) {
				ce = gson.fromJson(response, CalibrationEnc.class);
			}			
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return ce;
	}

	@Override
	public List<Calibration> findCalibrations(Session session, String instrumentModel, String instrumentSN) {
		//OBJECT RETURNED
		List<Calibration> list = new ArrayList<Calibration>();
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>(); 
			params.put("instrumentModel", instrumentModel.trim());
			params.put("instrumentSN", instrumentSN.trim());
			String response = Util.sendRequest(session,"GET","api/calibration",params,null);
			
			if(response != null) {
				list = gson.fromJson(response, new TypeToken<List<Calibration>>(){}.getType());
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
	public Calibration findCalibrationByID(Session session, String id) {
		//OBJECT RETURNED
		Calibration c = null;
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET","api/calibration/"+id.trim(),null,null);
			
			if(response != null) {
				c = gson.fromJson(response, Calibration.class);
			}			
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return c;
	}

}
