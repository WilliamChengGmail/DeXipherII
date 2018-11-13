package tirc.ma.dexipher_server.service;

import java.util.Map;

import javax.annotation.Resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.google.gson.Gson;

import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.DexipherModelException;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.LogModel;
import tirc.ma.dexipher_model.RawAssayModel;
import tirc.ma.dexipher_model.ServerInfo;
@RestController
@RequestMapping("/common")
public class CommonController {
	private static final Logger logger = LoggerFactory.getLogger( CommonController.class ) ;
	@Resource(type=AccountModel.class)
	private AccountModel accountModel ;
	@Resource
	private RawAssayModel rawAssayModel ;
	@Resource
	private LogModel logModel ;
    @RequestMapping(value = "/refresh", method = RequestMethod.POST)
    public @ResponseBody ResponseEntity<?> refresh() {
		JSONResult result = new JSONResult();

    	try{
    		accountModel.refresh();
    	}
    	catch(DexipherModelException e1) {
    		logger.error(logger.getName(), e1);
    		result.setErrorCode(e1.getClass().getCanonicalName());
    		result.setErrorMsg(e1.getMessage());
    		result.setReason(e1.getReason().toString());
    		result.setParams(new Gson().toJson(e1.getParams()));
    		return new ResponseEntity<JSONResult>(result, HttpStatus.FORBIDDEN);
    	}
    	catch(Exception e){
    		logger.error(logger.getName(), e);
    		result.setErrorCode(e.getClass().getCanonicalName());
    		result.setErrorMsg(e.getMessage());
    		return new ResponseEntity<JSONResult>(result, HttpStatus.FORBIDDEN);
    	}
    	return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
    
    @RequestMapping(value = "/session", method = RequestMethod.POST)
    public @ResponseBody ResponseEntity<?> createSession(@RequestBody Map<String, Object> map) {
		JSONResult result = new JSONResult();
		Session session = null;
    	try{
    		session = accountModel.createSession((String)map.get("userID"), 
    				(String)map.get("password"), 
    				ELicense.valueOf((String)map.get("licenseType")),(String)map.get("sn"));
    		if(session == null) {
    			result.setErrorMsg("Create session fail");
    			return new ResponseEntity<JSONResult>(result, HttpStatus.FORBIDDEN);
    		}
    	}
    	catch(DexipherModelException e1) {
    		logger.error(logger.getName(), e1);
    		result.setErrorCode(e1.getClass().getCanonicalName());
    		result.setErrorMsg(e1.getMessage());
    		result.setReason(e1.getReason().toString());
    		result.setParams(new Gson().toJson(e1.getParams()));
    		return new ResponseEntity<JSONResult>(result, HttpStatus.FORBIDDEN);
    	}
    	catch(Exception e){
    		logger.error(logger.getName(), e);
    		result.setErrorCode(e.getClass().getCanonicalName());
    		result.setErrorMsg(e.getMessage());
    		return new ResponseEntity<JSONResult>(result, HttpStatus.FORBIDDEN);
    	}
    	return new ResponseEntity<Session>(session, HttpStatus.OK);
    }
    
    @RequestMapping(value = "/session", method = RequestMethod.POST, params = "licenseCheck")
    public @ResponseBody ResponseEntity<?> createSessionWithLicense(@RequestBody Map<String, Object> map) {
		JSONResult result = new JSONResult();
		Session session = null;
    	try{
    		session = accountModel.createSession((String)map.get("userID"), 
    				(String)map.get("password"), 
    				ELicense.valueOf((String)map.get("licenseType")),
    				(String)map.get("sn"),
    				(String)map.get("licenseKey"),
    				(String)map.get("hardwareSn"));
    		if(session == null) {
    			result.setErrorMsg("Create session fail");
    			return new ResponseEntity<JSONResult>(result, HttpStatus.FORBIDDEN);
    		}
    	}
    	catch(DexipherModelException e1) {
    		logger.error(logger.getName(), e1);
    		result.setErrorCode(e1.getClass().getCanonicalName());
    		result.setErrorMsg(e1.getMessage());
    		result.setReason(e1.getReason().toString());
    		result.setParams(new Gson().toJson(e1.getParams()));
    		return new ResponseEntity<JSONResult>(result, HttpStatus.FORBIDDEN);
    	}
    	catch(Exception e){
    		logger.error(logger.getName(), e);
    		result.setErrorCode(e.getClass().getCanonicalName());
    		result.setErrorMsg(e.getMessage());
    		return new ResponseEntity<JSONResult>(result, HttpStatus.FORBIDDEN);
    	}
    	return new ResponseEntity<Session>(session, HttpStatus.OK);
    }
    
    @RequestMapping(value = "/session/{id}", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findSessionByID(@PathVariable("id") String id) {
		JSONResult result = new JSONResult();
		Session session = null;
    	try{
    		session = accountModel.findSessionByID(id.equals("null")?null:id);
    		
    		if(session == null) {
    			result.setErrorMsg("Find session with id "+id+" fail");
    			return new ResponseEntity<JSONResult>(result, HttpStatus.NOT_FOUND);
    		}
    	}
    	catch(DexipherModelException e1) {
    		logger.error(logger.getName(), e1);
    		result.setErrorCode(e1.getClass().getCanonicalName());
    		result.setErrorMsg(e1.getMessage());
    		result.setReason(e1.getReason().toString());
    		result.setParams(new Gson().toJson(e1.getParams()));
    		return new ResponseEntity<JSONResult>(result, HttpStatus.FORBIDDEN);
    	}
    	catch(Exception e){
    		logger.error(logger.getName(), e);
    		result.setErrorCode(e.getClass().getCanonicalName());
    		result.setErrorMsg(e.getMessage());
    		return new ResponseEntity<JSONResult>(result, HttpStatus.FORBIDDEN);
    	}
    	return new ResponseEntity<>(session, HttpStatus.OK);
    }
    @RequestMapping(value = "/session/{id}", method = RequestMethod.DELETE)
    public @ResponseBody ResponseEntity<?> releaseSession(@PathVariable("id") String id) {
		JSONResult result = new JSONResult();
    	try{
    		Session session = accountModel.findSessionByID(id.equals("null")?null:id);
    		
    		if(session == null) {
    			result.setErrorMsg("Find session with id "+id+" fail");
    			return new ResponseEntity<JSONResult>(result, HttpStatus.NOT_FOUND);
    		}
    		accountModel.releaseSession(session);
    	}
    	catch(DexipherModelException e1) {
    		logger.error(logger.getName(), e1);
    		result.setErrorCode(e1.getClass().getCanonicalName());
    		result.setErrorMsg(e1.getMessage());
    		result.setReason(e1.getReason().toString());
    		result.setParams(new Gson().toJson(e1.getParams()));
    		return new ResponseEntity<JSONResult>(result, HttpStatus.FORBIDDEN);
    	}
    	catch(Exception e){
    		logger.error(logger.getName(), e);
    		result.setErrorCode(e.getClass().getCanonicalName());
    		result.setErrorMsg(e.getMessage());
    		return new ResponseEntity<JSONResult>(result, HttpStatus.FORBIDDEN);
    	}
    	return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

	@RequestMapping(value = "/storageWarning",method = RequestMethod.GET)
	public @ResponseBody ResponseEntity<?> isStorageWarning() {
		JSONResult result = new JSONResult();
    	boolean bStorageWarning = false;    	
    	try{
    		bStorageWarning = accountModel.isStorageWarning();
    	}
    	catch(DexipherModelException e1) {
    		logger.error(logger.getName(), e1);
    		result.setErrorCode(e1.getClass().getCanonicalName());
    		result.setErrorMsg(e1.getMessage());
    		result.setReason(e1.getReason().toString());
    		result.setParams(new Gson().toJson(e1.getParams()));
    		return new ResponseEntity<JSONResult>(result, HttpStatus.FORBIDDEN);
    	}
    	catch(Exception e){
    		logger.error(logger.getName(), e);
    		result.setErrorCode(e.getClass().getCanonicalName());
    		result.setErrorMsg(e.getMessage());
    		return new ResponseEntity<JSONResult>(result, HttpStatus.FORBIDDEN);
    	}
    	
    	return new ResponseEntity<>(bStorageWarning, HttpStatus.OK);
	} 	
	@RequestMapping(value = "/serverInfo",method = RequestMethod.GET)
	public @ResponseBody ResponseEntity<?> getServerInfo() {
		JSONResult result = new JSONResult();
		ServerInfo info = null;	
    	try{
    		info = logModel.getServerInfo();
    	}
    	catch(DexipherModelException e1) {
    		logger.error(logger.getName(), e1);
    		result.setErrorCode(e1.getClass().getCanonicalName());
    		result.setErrorMsg(e1.getMessage());
    		result.setReason(e1.getReason().toString());
    		result.setParams(new Gson().toJson(e1.getParams()));
    		return new ResponseEntity<JSONResult>(result, HttpStatus.FORBIDDEN);
    	}
    	catch(Exception e){
    		logger.error(logger.getName(), e);
    		result.setErrorCode(e.getClass().getCanonicalName());
    		result.setErrorMsg(e.getMessage());
    		return new ResponseEntity<JSONResult>(result, HttpStatus.FORBIDDEN);
    	}
    	
    	return new ResponseEntity<>(info, HttpStatus.OK);
	} 	
}
