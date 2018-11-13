package tirc.ma.dexipher_server.service;

import java.util.Collection;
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

import tirc.authority.DataObject;
import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.DexipherModelException;
import tirc.ma.dexipher_model.Panel;

@RestController
@RequestMapping("/api/dataObject")
public class DataObjectController {
	@Resource private ServerUtil util ;
	
	@Resource
	private AccountModel accountModel ;

	@RequestMapping(value = "", method = RequestMethod.POST)
    public @ResponseBody ResponseEntity<?> createDataObject(HttpServletRequest request,
    		@RequestBody DataObject obj) {
    	
    	JSONResult result = new JSONResult();
    	
    	try{
    		accountModel.createDataObject((Session)request.getAttribute("session"), obj);
    	}
    	catch(DexipherModelException e1) {
    		util.logException((Session)request.getAttribute("session"),e1,UserController.class);
    		return new ResponseEntity<>(util.generateJSONResult(e1), HttpStatus.FORBIDDEN);
    	}
    	catch(Exception e){
    		util.logException((Session)request.getAttribute("session"),e,UserController.class);
    		return new ResponseEntity<JSONResult>(util.generateJSONResult(e), HttpStatus.FORBIDDEN);
    	}
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }  
	
    @RequestMapping(value = "/{id}", method = RequestMethod.PUT)
    public @ResponseBody ResponseEntity<?> updateDataObject(HttpServletRequest request,
    		@PathVariable("id") String id, 
    		@RequestBody DataObject obj) {
    	JSONResult result = new JSONResult();
    	
    	try{
    		DataObject foundDataObject = accountModel.findDataObjectByID((Session)request.getAttribute("session"), id.equals("null")?null:id);
    		
    		if(foundDataObject == null){
    			result.setErrorMsg("Unable to upate. DataObject with id " + id + " not found.");
    			return new ResponseEntity<JSONResult>(result, HttpStatus.NOT_FOUND);
    		}
    		accountModel.updateDataObject((Session)request.getAttribute("session"), obj);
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
	  @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
	  public @ResponseBody ResponseEntity<?> deleteDataObject(HttpServletRequest request,
			  @PathVariable("id") String id) {
	    	JSONResult result = new JSONResult();
	    	
	    	try{
	    		Session session = (Session)request.getAttribute("session");
	    		
	    		DataObject foundDataObject = accountModel.findDataObjectByID((Session)request.getAttribute("session"), id.equals("null")?null:id);
	    		
	    		if(foundDataObject == null){
	    			result.setErrorMsg("Unable to delete. DataObject with id " + id + " not found.");
	    			return new ResponseEntity<JSONResult>(result, HttpStatus.NOT_FOUND);
	    		}
	    		
	    		accountModel.deleteDataObject(session, id.equals("null")?null:id);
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
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findDataObjectByID(HttpServletRequest request,
    		@PathVariable("id") String id) {    	
    	JSONResult result = new JSONResult();
    	DataObject obj = null;    	
    	try{
   		
    		obj = accountModel.findDataObjectByID((Session)request.getAttribute("session"), id.equals("null")?null:id);
        	
            if (obj == null) {
            	result.setErrorMsg("DataObject with id " + id + " not found.");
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
    	
    	return new ResponseEntity<>(obj, HttpStatus.OK);
    }
    @RequestMapping(value = "/{id}/writePermission", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> hasWritePermission(HttpServletRequest request,
    		@PathVariable("id") String id) {    	
    	JSONResult result = new JSONResult();
    	boolean bPermission = false;   	
    	try{
    		bPermission = accountModel.hasWritePermission((Session)request.getAttribute("session"), id.equals("null")?null:id);
    	}
    	catch(DexipherModelException e1) {
    		util.logException((Session)request.getAttribute("session"),e1,UserController.class);
    		return new ResponseEntity<>(util.generateJSONResult(e1), HttpStatus.FORBIDDEN);
    	}
    	catch(Exception e){
    		util.logException((Session)request.getAttribute("session"),e,UserController.class);
    		return new ResponseEntity<JSONResult>(util.generateJSONResult(e), HttpStatus.FORBIDDEN);
    	}
    	
    	return new ResponseEntity<>(bPermission, HttpStatus.OK);
    }
    @RequestMapping(value = "/dataGroup", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findAllDataGroup(HttpServletRequest request) {    	
    	JSONResult result = new JSONResult();
    	Collection<String> ids= null;    	
    	try{
   		
    		ids = accountModel.findAllDataGroup((Session)request.getAttribute("session"));
        	
            if (ids == null) {
            	result.setErrorMsg("DataGroup not found.");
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
    @RequestMapping(value = "", params = "transferSourceAccount", method = RequestMethod.PATCH)
    public @ResponseBody ResponseEntity<?> transferUserGrantedObjects(HttpServletRequest request,
    		@RequestParam("transferSourceAccount") String transferSourceAccount,
    		@RequestParam("transferDestAccount") String transferDestAccount) {
    	JSONResult result = new JSONResult();
    	
    	try{
    		accountModel.transferUserGrantedObjects((Session)request.getAttribute("session"), transferSourceAccount, transferDestAccount);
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
    @RequestMapping(value = "", params = "transferSourceGroup", method = RequestMethod.PATCH)
    public @ResponseBody ResponseEntity<?> transferGroupGrantedObjects(HttpServletRequest request,
    		@RequestParam("transferSourceGroup") String transferSourceGroup, 
    		@RequestParam("transferDestGroup") String transferDestGroup) {
    	JSONResult result = new JSONResult();
    	
    	try{
    		accountModel.transferGroupGrantedObjects((Session)request.getAttribute("session"), transferSourceGroup, transferDestGroup);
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
}