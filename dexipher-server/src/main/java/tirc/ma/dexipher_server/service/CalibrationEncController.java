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
import tirc.ma.dexipher_model.CalibrationEnc;
import tirc.ma.dexipher_model.CalibrationModel;
import tirc.ma.dexipher_model.DexipherModelException;

@RestController
@RequestMapping("/api/calibrationEnc")
public class CalibrationEncController {
	@Resource private ServerUtil util ;
	
	@Resource(type=CalibrationModel.class)
	private CalibrationModel calibrationModel ;
	
	@RequestMapping(value = "", method = RequestMethod.POST)
    public @ResponseBody ResponseEntity<?> createEnc(HttpServletRequest request,
    		@RequestBody CalibrationEnc calibrationEnc) {
    	
    	JSONResult result = new JSONResult();
    	
    	try{
    		calibrationModel.createEnc((Session)request.getAttribute("session"), calibrationEnc);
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
    @RequestMapping(value = "",method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findEnc(HttpServletRequest request,
    		@RequestParam(value = "instrumentModel") String instrumentModel,
    		@RequestParam(value = "lotId1") int lotId1,
    		@RequestParam(value = "lotId2") int lotId2) {    	
    	JSONResult result = new JSONResult();
    	CalibrationEnc ce = null;    	
    	try{
   		
        	ce = calibrationModel.findEnc((Session)request.getAttribute("session"),
        			instrumentModel.equals("null")?null:instrumentModel,
        			lotId1,lotId2);
        	
            if (ce == null) {
            	result.setErrorMsg("CalibrationEnc with instrumentModel " + instrumentModel + " and lotId1 "+ lotId1 +" lotId2 " + lotId2 +
            " not found.");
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
    	
    	return new ResponseEntity<>(ce, HttpStatus.OK);
    }
    @RequestMapping(value = "/id", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findAllEncIds(HttpServletRequest request) {    	
    	JSONResult result = new JSONResult();
    	List<String> ids = null;
    	
    	try{
    		ids = calibrationModel.findAllEncIds((Session)request.getAttribute("session"));
        	
            if (ids == null) {
            	result.setErrorMsg("No CalibrationEnc found.");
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
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findById(HttpServletRequest request,
    		@PathVariable("id") String id) {    	
    	JSONResult result = new JSONResult();
    	CalibrationEnc ce = null;    	
    	try{
   		
    		ce = calibrationModel.findById((Session)request.getAttribute("session"), id.equals("null")?null:id);
        	
            if (ce == null) {
            	result.setErrorMsg("CalibrationEnc with id " + id + " not found.");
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
    	
    	return new ResponseEntity<>(ce, HttpStatus.OK);
    }
}
