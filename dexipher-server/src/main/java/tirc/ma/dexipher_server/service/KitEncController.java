package tirc.ma.dexipher_server.service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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
import tirc.ma.dexipher_model.EFrameFormat;
import tirc.ma.dexipher_model.EFrameType;
import tirc.ma.dexipher_model.KitEnc;
import tirc.ma.dexipher_model.KitEncModel;
import tirc.ma.dexipher_model.Panel;
@RestController
@RequestMapping("/api/kitEnc")
public class KitEncController {
	@Resource private ServerUtil util ;
	
	@Resource(type=KitEncModel.class)
	private KitEncModel kitEncModel ;
	
	@RequestMapping(value = "", method = RequestMethod.POST)
    public @ResponseBody ResponseEntity<?> create(HttpServletRequest request,
    		@RequestBody KitEnc kitEnc) {
    	
    	JSONResult result = new JSONResult();
    	
    	try{
    		kitEncModel.create((Session)request.getAttribute("session"), kitEnc);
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
	@RequestMapping(value = "/{id}", method = RequestMethod.POST , params = "upload")
    public @ResponseBody ResponseEntity<?> uploadKitEnc(HttpServletRequest request,
    		@PathVariable("id") String id,
    		@RequestBody String convertedStr) {
    	
    	JSONResult result = new JSONResult();
    	
    	try{
    		byte[] byteAry=Base64.decodeBase64(convertedStr);
    		InputStream inputStream = new ByteArrayInputStream(byteAry);
    		kitEncModel.uploadKitEnc((Session)request.getAttribute("session"),id,inputStream);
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
    @RequestMapping(value = "/{id}", method = RequestMethod.GET , params = "download")
    public @ResponseBody ResponseEntity<?> downloadKitEnc(HttpServletRequest request,HttpServletResponse response,
    		@PathVariable("id") String id) {
    	JSONResult result = new JSONResult();
    	InputStream is = null;
    	byte[] bytes;
    	try{
    		is = kitEncModel.downloadKitEnc((Session)request.getAttribute("session"),id);
    		
    		if(is == null) {
            	result.setErrorMsg("KitEnc with id " + id +" not found.");
            	return new ResponseEntity<>(result, HttpStatus.NOT_FOUND);
    		}
			bytes = IOUtils.toByteArray(is);
			is.close();
			
			HttpHeaders headers = new HttpHeaders();
		    headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
		    response.setHeader("Content-Disposition", "attachment; filename=" + id + ".enc");
    	}
    	catch(DexipherModelException e1) {
    		util.logException((Session)request.getAttribute("session"),e1,UserController.class);
    		return new ResponseEntity<>(util.generateJSONResult(e1), HttpStatus.FORBIDDEN);
    	}
    	catch(Exception e){
    		util.logException((Session)request.getAttribute("session"),e,UserController.class);
    		return new ResponseEntity<JSONResult>(util.generateJSONResult(e), HttpStatus.FORBIDDEN);
    	}
    	return new ResponseEntity<>(bytes,HttpStatus.OK);
    }      
    @RequestMapping(value = "/id", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findAllKitEncIds(HttpServletRequest request) {    	
    	JSONResult result = new JSONResult();
    	List<String> ids = null;
    	
    	try{
    		ids = kitEncModel.findAllKitEncIds((Session)request.getAttribute("session"));
        	
            if (ids == null) {
            	result.setErrorMsg("No kitEnc found.");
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
    public @ResponseBody ResponseEntity<?> findByID(HttpServletRequest request,
    		@PathVariable("id") String id) {    	
    	JSONResult result = new JSONResult();
    	KitEnc ke = null;    	
    	try{
   		
    		ke = kitEncModel.findByID((Session)request.getAttribute("session"), id.equals("null")?null:id);
        	
            if (ke == null) {
            	result.setErrorMsg("KitEnc with id " + id + " not found.");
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
    	
    	return new ResponseEntity<>(ke, HttpStatus.OK);
    }
	  @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
	  public @ResponseBody ResponseEntity<?> deleteById(HttpServletRequest request,
			  @PathVariable("id") String id) {
	    	JSONResult result = new JSONResult();
	    	
	    	try{
	    		Session session = (Session)request.getAttribute("session");
	    		
	    		KitEnc ke = kitEncModel.findByID(session, id.equals("null")?null:id);
	    		
	    		if(ke == null){
	    			result.setErrorMsg("Unable to delete. KitEnc with id " + id + " not found.");
	    			return new ResponseEntity<>(result, HttpStatus.NOT_FOUND);
	    		}
	    		
	    		kitEncModel.deleteById(session, id.equals("null")?null:id);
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
