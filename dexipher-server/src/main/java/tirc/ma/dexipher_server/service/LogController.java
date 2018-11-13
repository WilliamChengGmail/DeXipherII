package tirc.ma.dexipher_server.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.google.gson.Gson;

import tirc.authority.Session;
import tirc.ma.dexipher_model.DexipherModelException;
import tirc.ma.dexipher_model.EAction;
import tirc.ma.dexipher_model.ELogType;
import tirc.ma.dexipher_model.ESourceType;
import tirc.ma.dexipher_model.Log;
import tirc.ma.dexipher_model.LogModel;
import tirc.ma.dexipher_model.ProtocolAbstract;
import tirc.tool.rdbasst.ObjectConverter;

@RestController
@RequestMapping("/api/log")
public class LogController {
	@Resource private ServerUtil util ;
	private static final Logger logger = LoggerFactory.getLogger( CommonController.class ) ;
	@Resource
	private LogModel logModel ;

	@RequestMapping(value = "", method = RequestMethod.POST)
    public @ResponseBody ResponseEntity<?> create(@RequestBody Log log) {
    	
    	JSONResult result = new JSONResult();
    	
    	try{
    		logModel.create(log);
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
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }  
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findByID(HttpServletRequest request,
    		@PathVariable("id") String id) {    	
    	JSONResult result = new JSONResult();
    	Log log = null;    	
    	try{
   		
    		log = logModel.findByID((Session)request.getAttribute("session"), id.equals("null")?null:id);
        	
            if (log == null) {
            	result.setErrorMsg("log with id " + id + " not found.");
            	return new ResponseEntity<>(result, HttpStatus.NOT_FOUND);
            }
    	}
    	catch(DexipherModelException e1) {
    		util.logException((Session)request.getAttribute("session"),e1,UserController.class);
    		return new ResponseEntity<>(util.generateJSONResult(e1), HttpStatus.FORBIDDEN);
    	}
    	catch(Exception e){
    		util.logException((Session)request.getAttribute("session"),e,UserController.class);
    		return new ResponseEntity<JSONResult>(util.generateJSONResult(e), HttpStatus.FORBIDDEN);
    	}
    	
    	return new ResponseEntity<>(log, HttpStatus.OK);
    }

    @RequestMapping(value = "", method = RequestMethod.GET ,params = "instrumentSn")
    public @ResponseBody ResponseEntity<?> findByFilter(HttpServletRequest request,
    		@RequestParam(value = "instrumentSn") String instrumentSn,
    		@RequestParam(value = "dexipherSn") String dexipherSn,
    		@RequestParam(value = "logType") String logType,
    		@RequestParam(value = "packageName") String packageName,
    		@RequestParam(value = "sourceType") String sourceType,
    		@RequestParam(value = "action") String action,
    		@RequestParam(value = "detail") String detail,
    		@RequestParam(value = "account") String account,
    		@RequestParam(value = "begin") String begin,
    		@RequestParam(value = "end") String end,
    		@RequestParam(value = "nickname") String nickname,
    		@RequestParam(value = "sourceId") String sourceId){    
    	
    	JSONResult result = new JSONResult();
    	List<Log> logs = null;
    	
    	try{
    		DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    		
    		logs = logModel.findByFilter((Session)request.getAttribute("session"),
    				instrumentSn.equals("null")?null:instrumentSn,
    				dexipherSn.equals("null")?null:dexipherSn,    						
    				logType.equals("null")?null:ELogType.valueOf(logType),
    				packageName.equals("null")?null:packageName,
    				sourceType.equals("null")?null:sourceType,
    				action.equals("null")?null:EAction.valueOf(action),
    				detail.equals("null")?null:detail,
    				account.equals("null")?null:account,
    				begin.equals("null")?null:LocalDate.parse(begin, dateFormatter),
    				end.equals("null")?null:LocalDate.parse(end, dateFormatter),
    				nickname.equals("null")?null:nickname,
    				sourceId.equals("null")?null:sourceId);
        	
            if (logs == null) {
            	result.setErrorMsg("No Log found.");
            	return new ResponseEntity<>(result, HttpStatus.NOT_FOUND);
            }
    	}
    	catch(DexipherModelException e1) {
    		util.logException((Session)request.getAttribute("session"),e1,UserController.class);
    		return new ResponseEntity<>(util.generateJSONResult(e1), HttpStatus.FORBIDDEN);
    	}
    	catch(Exception e){
    		util.logException((Session)request.getAttribute("session"),e,UserController.class);
    		return new ResponseEntity<JSONResult>(util.generateJSONResult(e), HttpStatus.FORBIDDEN);
    	}
    	
    	return new ResponseEntity<>(logs, HttpStatus.OK);
    }
    @RequestMapping(value = "", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findAll(HttpServletRequest request) {    
    	
    	JSONResult result = new JSONResult();
    	List<Log> logs = null;
    	
    	try{
    		logs = logModel.findAll((Session)request.getAttribute("session"));
        	
            if (logs == null) {
            	result.setErrorMsg("No Log found.");
            	return new ResponseEntity<>(result, HttpStatus.NOT_FOUND);
            }
    	}
    	catch(DexipherModelException e1) {
    		util.logException((Session)request.getAttribute("session"),e1,UserController.class);
    		return new ResponseEntity<>(util.generateJSONResult(e1), HttpStatus.FORBIDDEN);
    	}
    	catch(Exception e){
    		util.logException((Session)request.getAttribute("session"),e,UserController.class);
    		return new ResponseEntity<JSONResult>(util.generateJSONResult(e), HttpStatus.FORBIDDEN);
    	}
    	
    	return new ResponseEntity<>(logs, HttpStatus.OK);
    }
    
	  @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
	  public @ResponseBody ResponseEntity<?> delete(HttpServletRequest request,
			  @PathVariable("id") String id) {
	    	JSONResult result = new JSONResult();
	    	
	    	try{
	    		Session session = (Session)request.getAttribute("session");
	    		
	    		Log foundLog = logModel.findByID(session, id.equals("null")?null:id);
	    		
	    		if(foundLog == null){
	    			result.setErrorMsg("Unable to delete. Log with id " + id + " not found.");
	    			return new ResponseEntity<>(result, HttpStatus.NOT_FOUND);
	    		}
	    		
	    		logModel.delete(session, id);
	    	}
	    	catch(DexipherModelException e1) {
	    		util.logException((Session)request.getAttribute("session"),e1,UserController.class);
	    		return new ResponseEntity<>(util.generateJSONResult(e1), HttpStatus.FORBIDDEN);
	    	}
	    	catch(Exception e){
	    		util.logException((Session)request.getAttribute("session"),e,UserController.class);
	    		return new ResponseEntity<JSONResult>(util.generateJSONResult(e), HttpStatus.FORBIDDEN);
	    	}
	    	
	    	return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
	  }  
	  
	    @RequestMapping(value = "/instrumentSn", method = RequestMethod.GET)
	    public @ResponseBody ResponseEntity<?> findAllInstrumentSn(HttpServletRequest request) {    	
	    	JSONResult result = new JSONResult();
	    	List<String> ids = null;    	
	    	try{
	   		
	    		ids = logModel.findAllInstrumentSn((Session)request.getAttribute("session"));
	        	
	            if (ids == null) {
	            	result.setErrorMsg("No instrument sn found.");
	            	return new ResponseEntity<>(result, HttpStatus.NOT_FOUND);
	            }
	    	}
	    	catch(DexipherModelException e1) {
	    		util.logException((Session)request.getAttribute("session"),e1,UserController.class);
	    		return new ResponseEntity<>(util.generateJSONResult(e1), HttpStatus.FORBIDDEN);
	    	}
	    	catch(Exception e){
	    		util.logException((Session)request.getAttribute("session"),e,UserController.class);
	    		return new ResponseEntity<JSONResult>(util.generateJSONResult(e), HttpStatus.FORBIDDEN);
	    	}
	    	
	    	return new ResponseEntity<>(ids, HttpStatus.OK);
	    }
	    @RequestMapping(value = "/dexipherSn", method = RequestMethod.GET)
	    public @ResponseBody ResponseEntity<?> findAllDexipherSn(HttpServletRequest request) {    	
	    	JSONResult result = new JSONResult();
	    	List<String> ids = null;    	
	    	try{
	   		
	    		ids = logModel.findAllDexipherSn((Session)request.getAttribute("session"));
	        	
	            if (ids == null) {
	            	result.setErrorMsg("No Dexipher sn found.");
	            	return new ResponseEntity<>(result, HttpStatus.NOT_FOUND);
	            }
	    	}
	    	catch(DexipherModelException e1) {
	    		util.logException((Session)request.getAttribute("session"),e1,UserController.class);
	    		return new ResponseEntity<>(util.generateJSONResult(e1), HttpStatus.FORBIDDEN);
	    	}
	    	catch(Exception e){
	    		util.logException((Session)request.getAttribute("session"),e,UserController.class);
	    		return new ResponseEntity<JSONResult>(util.generateJSONResult(e), HttpStatus.FORBIDDEN);
	    	}
	    	
	    	return new ResponseEntity<>(ids, HttpStatus.OK);
	    }	    
}
