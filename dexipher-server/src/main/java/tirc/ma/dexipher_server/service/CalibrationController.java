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
import tirc.ma.dexipher_model.Calibration;
import tirc.ma.dexipher_model.CalibrationEnc;
import tirc.ma.dexipher_model.CalibrationModel;
import tirc.ma.dexipher_model.DexipherModelException;

@RestController
@RequestMapping("/api/calibration")
public class CalibrationController {
	@Resource private ServerUtil util ;
	
	@Resource
	private CalibrationModel calibrationModel ;
	
	@RequestMapping(value = "", method = RequestMethod.POST)
    public @ResponseBody ResponseEntity<?> createCalibration(HttpServletRequest request,
    		@RequestBody Calibration calibration) {
    	
    	JSONResult result = new JSONResult();
    	
    	try{
    		calibrationModel.createCalibration((Session)request.getAttribute("session"), calibration);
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
    public @ResponseBody ResponseEntity<?> findCalibrations(HttpServletRequest request,
    		@RequestParam(value = "instrumentModel") String instrumentModel,
    		@RequestParam(value = "instrumentSN") String instrumentSN) {    	
    	JSONResult result = new JSONResult();
    	List<Calibration> list = null;
    	
    	try{
    		list = calibrationModel.findCalibrations((Session)request.getAttribute("session"),
    				instrumentModel.equals("null")?null:instrumentModel,
    				instrumentSN.equals("null")?null:instrumentSN);
        	
            if (list == null) {
            	result.setErrorMsg("Calibration with instrumentModel "+instrumentModel+" and instrumentSN "+
            			instrumentSN+" not found.");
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
    	
    	return new ResponseEntity<>(list, HttpStatus.OK);
    }
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findCalibrationByID(HttpServletRequest request,
    		@PathVariable("id") String id) {    	
    	JSONResult result = new JSONResult();
    	Calibration c = null;    	
    	try{
   		
    		c = calibrationModel.findCalibrationByID((Session)request.getAttribute("session"), id.equals("null")?null:id);
        	
            if (c == null) {
            	result.setErrorMsg("Calibration with id " + id + " not found.");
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
    	
    	return new ResponseEntity<>(c, HttpStatus.OK);
    }
}
