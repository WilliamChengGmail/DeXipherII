package tirc.ma.dexipher_server.service;

import java.util.ArrayList;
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

import tirc.authority.Role;
import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.DexipherModelException;
import tirc.ma.dexipher_model.Panel;
import tirc.ma.dexipher_model.PanelModel;
import tirc.tool.rdbasst.Identifier;

@RestController
@RequestMapping("/api/panel")
public class PanelController {
	@Resource private ServerUtil util ;
	
	@Resource(type=PanelModel.class)
	private PanelModel panelModel ;

	@RequestMapping(value = "", method = RequestMethod.POST)
    public @ResponseBody ResponseEntity<?> create(HttpServletRequest request,
    		@RequestBody Panel panel) {
    	
    	JSONResult result = new JSONResult();
    	
    	try{
    		panelModel.create((Session)request.getAttribute("session"), panel);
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
    public @ResponseBody ResponseEntity<?> update(HttpServletRequest request,
    		@PathVariable("id") String id, 
    		@RequestBody Panel panel) {
    	JSONResult result = new JSONResult();
    	
    	try{
    		Panel foundPanel = panelModel.findByID((Session)request.getAttribute("session"), id.equals("null")?null:id);
    		
    		if(foundPanel == null){
    			result.setErrorMsg("Unable to upate. Panel with id " + id + " not found.");
    			return new ResponseEntity<JSONResult>(result, HttpStatus.NOT_FOUND);
    		}
    		panelModel.update((Session)request.getAttribute("session"), panel);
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
	  public @ResponseBody ResponseEntity<?> delete(HttpServletRequest request,
			  @PathVariable("id") String id) {
	    	JSONResult result = new JSONResult();
	    	
	    	try{
	    		Session session = (Session)request.getAttribute("session");
	    		
	    		Panel foundPanel = panelModel.findByID(session, id.equals("null")?null:id);
	    		
	    		if(foundPanel == null){
	    			result.setErrorMsg("Unable to delete. Panel with id " + id + " not found.");
	    			return new ResponseEntity<JSONResult>(result, HttpStatus.NOT_FOUND);
	    		}
	    		
	    		panelModel.delete(session, id.equals("null")?null:id);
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
    public @ResponseBody ResponseEntity<?> findByID(HttpServletRequest request,
    		@PathVariable("id") String id) {    	
    	JSONResult result = new JSONResult();
    	Panel panel = null;    	
    	try{
   		
    		panel = panelModel.findByID((Session)request.getAttribute("session"), id.equals("null")?null:id);
        	
            if (panel == null) {
            	result.setErrorMsg("Panel with id " + id + " not found.");
            	return new ResponseEntity<JSONResult>(result, HttpStatus.NOT_FOUND);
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
    	
    	return new ResponseEntity<Panel>(panel, HttpStatus.OK);
    }
    @RequestMapping(value = "",params = "name", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findByName(HttpServletRequest request,
    		@RequestParam(value = "name") String name) {    	
    	JSONResult result = new JSONResult();
    	Panel panel = null;    	
    	try{
   		
        	panel = panelModel.findByName((Session)request.getAttribute("session"), name.equals("null")?null:name);
        	
            if (panel == null) {
            	result.setErrorMsg("Panel with name " + name + " not found.");
            	return new ResponseEntity<JSONResult>(result, HttpStatus.NOT_FOUND);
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
    	
    	return new ResponseEntity<Panel>(panel, HttpStatus.OK);
    }
    @RequestMapping(value = "/id", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findAll(HttpServletRequest request) {    	
    	JSONResult result = new JSONResult();
    	List<String> ids = null;
    	
    	try{
    		ids = panelModel.findAll((Session)request.getAttribute("session"));
        	
            if (ids == null) {
            	result.setErrorMsg("No panel found.");
            	return new ResponseEntity<JSONResult>(result, HttpStatus.NOT_FOUND);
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
    	
    	return new ResponseEntity<List<String>>(ids, HttpStatus.OK);
    }
    @RequestMapping(value = "/existence",params = "name", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> existsByName(HttpServletRequest request,
    		@RequestParam(value = "name") String name) {    	
    	JSONResult result = new JSONResult();
    	boolean bExistence = false;  	
    	
    	try{
    		bExistence = panelModel.existsByName((Session)request.getAttribute("session"), name.equals("null")?null:name);
    	}
    	catch(DexipherModelException e1) {
    		util.logException((Session)request.getAttribute("session"),e1,UserController.class);
    		return new ResponseEntity<>(util.generateJSONResult(e1), HttpStatus.FORBIDDEN);
    	}
    	catch(Exception e){
    		util.logException((Session)request.getAttribute("session"),e,UserController.class);
    		return new ResponseEntity<JSONResult>(util.generateJSONResult(e), HttpStatus.FORBIDDEN);
    	}
    	
    	return new ResponseEntity<Boolean>(bExistence, HttpStatus.OK);
    }
  
}