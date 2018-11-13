package tirc.ma.dexipher_server.service;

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
import tirc.ma.dexipher_model.Panel;
import tirc.ma.dexipher_model.PanelModel;
import tirc.ma.dexipher_model.PiMask;
import tirc.ma.dexipher_model.PiMaskModel;

@RestController
@RequestMapping("/api/piMask")
public class PiMaskController {
	@Resource private ServerUtil util ;
	
	@Resource(type=PiMaskModel.class)
	private PiMaskModel piMaskModel ;

	@RequestMapping(value = "", method = RequestMethod.POST)
    public @ResponseBody ResponseEntity<?> create(HttpServletRequest request,
    		@RequestBody PiMask piMask) {
		JSONResult result = new JSONResult();
		try{
    		piMaskModel.create((Session)request.getAttribute("session"), piMask);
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
    @RequestMapping(value = "", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findAll(HttpServletRequest request) {    	
    	List<PiMask> list = null;
    	JSONResult result = new JSONResult();
    	
    	try{
    		list = piMaskModel.findAll((Session)request.getAttribute("session"));
        	
            if (list == null) {
            	
            	result.setErrorMsg("No piMask found.");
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
    	
    	return new ResponseEntity<List<PiMask>>(list, HttpStatus.OK);
    }
    @RequestMapping(value = "/{id}", method = RequestMethod.PUT)
    public @ResponseBody ResponseEntity<?> update(HttpServletRequest request,
    		@PathVariable("id") String id, 
    		@RequestBody PiMask piMask) {
    	JSONResult result = new JSONResult();
    	
    	try{
    		boolean bExistence = false;
    		List<PiMask> list = piMaskModel.findAll((Session)request.getAttribute("session"));
    		
    		for(PiMask p : list) {
    			if(p.getId().equals(id)) {
    				bExistence = true;
    				break;
    			}
    		}
    		if(!bExistence) {
            	result.setErrorMsg("Unable to update. PiMask with id " + id + " not found.");
            	return new ResponseEntity<>(result, HttpStatus.NOT_FOUND);
    		}
    		piMaskModel.update((Session)request.getAttribute("session"), piMask);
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
