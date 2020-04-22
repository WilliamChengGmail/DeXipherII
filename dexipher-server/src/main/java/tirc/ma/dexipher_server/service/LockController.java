package tirc.ma.dexipher_server.service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import tirc.authority.Session;
import tirc.ma.dexipher_model.DexipherModelException;
import tirc.ma.dexipher_model.LockModel;

@RestController
@RequestMapping("/api/lock")
public class LockController {
	@Resource private ServerUtil util ;
	private static final Logger logger = LoggerFactory.getLogger( CommonController.class ) ;
	@Resource
	private LockModel lockModel ;

	@RequestMapping(value = "/{id}", method = RequestMethod.POST)
    public @ResponseBody ResponseEntity<?> lock(HttpServletRequest request,
    		@PathVariable("id") String id) {
		boolean result = false;
		
    	try{
    		Session session = (Session)request.getAttribute("session");
    		result = lockModel.lock(session, id);
    	}
    	catch(DexipherModelException e1) {
    		util.logException((Session)request.getAttribute("session"),e1,UserController.class);
    		return new ResponseEntity<>(util.generateJSONResult(e1), HttpStatus.FORBIDDEN);
    	}
    	catch(Exception e){
    		util.logException((Session)request.getAttribute("session"),e,UserController.class);
    		return new ResponseEntity<JSONResult>(util.generateJSONResult(e), HttpStatus.FORBIDDEN);
    	}
    	
    	return new ResponseEntity<>(result, HttpStatus.OK);
    }  
	
	@RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public @ResponseBody ResponseEntity<?> unlock(HttpServletRequest request,
    		@PathVariable("id") String id) {
		boolean result = false;
    	try{
    		Session session = (Session)request.getAttribute("session");
    		result = lockModel.unlock(session, id);
    	}
    	catch(DexipherModelException e1) {
    		util.logException((Session)request.getAttribute("session"),e1,UserController.class);
    		return new ResponseEntity<>(util.generateJSONResult(e1), HttpStatus.FORBIDDEN);
    	}
    	catch(Exception e){
    		util.logException((Session)request.getAttribute("session"),e,UserController.class);
    		return new ResponseEntity<JSONResult>(util.generateJSONResult(e), HttpStatus.FORBIDDEN);
    	}
    	
    	return new ResponseEntity<>(result, HttpStatus.OK);
    } 
	
	@RequestMapping(value = "/alive", method = RequestMethod.PUT)
    public @ResponseBody ResponseEntity<?> alive(HttpServletRequest request) {
		
    	try{
    		Session session = (Session)request.getAttribute("session");
    		lockModel.alive(session);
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
	
	
    @RequestMapping(value = "/{id}/executable", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> isExecutable(HttpServletRequest request,
    		@PathVariable("id") String id) {    
    	boolean result = false;    	
    	try{
    		Session session = (Session)request.getAttribute("session");
    		result = lockModel.isExecutable(session, id);
    	}
    	catch(DexipherModelException e1) {
    		util.logException((Session)request.getAttribute("session"),e1,UserController.class);
    		return new ResponseEntity<>(util.generateJSONResult(e1), HttpStatus.FORBIDDEN);
    	}
    	catch(Exception e){
    		util.logException((Session)request.getAttribute("session"),e,UserController.class);
    		return new ResponseEntity<JSONResult>(util.generateJSONResult(e), HttpStatus.FORBIDDEN);
    	}
    	
    	return new ResponseEntity<>(result, HttpStatus.OK);
    }
}
