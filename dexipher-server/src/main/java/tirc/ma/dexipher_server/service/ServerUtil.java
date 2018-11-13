package tirc.ma.dexipher_server.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.gson.Gson;

import tirc.authority.Session;
import tirc.ma.dexipher_model.DexipherModelException;
import tirc.ma.dexipher_model.LogModel;

@Service
public class ServerUtil {
	@Autowired private LogModel logModel ;
	
	public void logException(Session session, Exception e, Class<?> clazz) {
		Logger logger = LoggerFactory.getLogger( clazz ) ;
		logger.error(logger.getName(), e);
		
		logModel.createError(session, e);
	}
	
	public JSONResult generateJSONResult(Exception e) {
		JSONResult result = new JSONResult(); 
		result.setErrorCode(e.getClass().getCanonicalName());
		result.setErrorMsg(e.getMessage());
		
		if(e instanceof DexipherModelException) {
			result.setReason(((DexipherModelException)e).getReason().toString());
			result.setParams(new Gson().toJson(((DexipherModelException)e).getParams()));
		}
		return result;
	} 
}
