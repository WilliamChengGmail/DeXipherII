package tirc.ma.dexipher_server.service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
import tirc.ma.dexipher_model.EProtocolType;
import tirc.ma.dexipher_model.Panel;
import tirc.ma.dexipher_model.Protocol;
import tirc.ma.dexipher_model.ProtocolAbstract;
import tirc.ma.dexipher_model.ProtocolModel;
import tirc.tool.rdbasst.ObjectConverter;

@RestController
@RequestMapping("/api/protocol")
public class ProtocolController {
	@Resource private ServerUtil util ;
	
	@Resource(type=ProtocolModel.class)
	private ProtocolModel protocolModel ;

	@RequestMapping(value = "", method = RequestMethod.POST)
    public @ResponseBody ResponseEntity<?> create(HttpServletRequest request,
    		@RequestBody Protocol protocol) {
    	
    	JSONResult result = new JSONResult();
    	
    	try{
    		protocolModel.create((Session)request.getAttribute("session"), protocol);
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
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findByID(HttpServletRequest request,
    		@PathVariable("id") String id) {    	
    	JSONResult result = new JSONResult();
    	Protocol protocol = null;    	
    	try{
   		
    		protocol = protocolModel.findByID((Session)request.getAttribute("session"), id.equals("null")?null:id);
        	
            if (protocol == null) {
            	result.setErrorMsg("Protocol with id " + id + " not found.");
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
    	
    	return new ResponseEntity<Protocol>(protocol, HttpStatus.OK);
    }
    @RequestMapping(value = "/{id}", method = RequestMethod.PUT)
    public @ResponseBody ResponseEntity<?> update(HttpServletRequest request,
    		@PathVariable("id") String id, 
    		@RequestBody Protocol protocol) {
    	JSONResult result = new JSONResult();
    	
    	try{
    		Protocol foundProtocol = protocolModel.findByID((Session)request.getAttribute("session"), id.equals("null")?null:id);
    		
    		if(foundProtocol == null){
    			result.setErrorMsg("Unable to upate. Protocol with id " + id + " not found.");
    			return new ResponseEntity<JSONResult>(result, HttpStatus.NOT_FOUND);
    		}
    		protocolModel.update((Session)request.getAttribute("session"), protocol);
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

    @RequestMapping(value = "/id", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> find(HttpServletRequest request,
    		@RequestParam(value = "type") String type,
    		@RequestParam(value = "protocolName") String protocolName,
    		@RequestParam(value = "ownerID") String ownerID,
    		@RequestParam(value = "dataGroupName") String dataGroupName,
    		@RequestParam(value = "begin") String begin,
    		@RequestParam(value = "end") String end) {    
    	
    	JSONResult result = new JSONResult();
    	List<String> ids = null;
    	
    	try{
    		DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    		ids = protocolModel.find((Session)request.getAttribute("session"),
    				type.equals("null")?null:EProtocolType.valueOf(type),
    				protocolName.equals("null")?null:protocolName,
    				ownerID.equals("null")?null:ownerID,
    				dataGroupName.equals("null")?null:dataGroupName,
    				begin.equals("null")?null:LocalDate.parse(begin,dateFormatter),
    				end.equals("null")?null:LocalDate.parse(end,dateFormatter));
        	
            if (ids == null) {
            	result.setErrorMsg("No protocol found.");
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
    @RequestMapping(value = "/{id}/abstract", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findAbstractByID(HttpServletRequest request,
    		@PathVariable("id") String id) {    	
    	JSONResult result = new JSONResult();
    	ProtocolAbstract pa = null;    	
    	try{
    		pa = protocolModel.findAbstractByID((Session)request.getAttribute("session"), id.equals("null")?null:id);
        	
            if (pa == null) {
            	result.setErrorMsg("ProtocolAbstract with id " + id + " not found.");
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
    	
    	return new ResponseEntity<ProtocolAbstract>(pa, HttpStatus.OK);
    }
	  @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
	  public @ResponseBody ResponseEntity<?> delete(HttpServletRequest request,
			  @PathVariable("id") String id) {
	    	JSONResult result = new JSONResult();
	    	
	    	try{
	    		Session session = (Session)request.getAttribute("session");
	    		
	    		Protocol foundProtocol = protocolModel.findByID(session, id.equals("null")?null:id);
	    		
	    		if(foundProtocol == null){
	    			result.setErrorMsg("Unable to delete. Protocol with id " + id + " not found.");
	    			return new ResponseEntity<JSONResult>(result, HttpStatus.NOT_FOUND);
	    		}
	    		
	    		protocolModel.delete(session, id);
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
	  
    @RequestMapping(value = "/{id}", params="export",method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> exportProtocolData(HttpServletRequest request,
    		@PathVariable("id") String id) {
    	JSONResult result = new JSONResult();
    	String returnStr;
    	try{
    		InputStream is = protocolModel.exportProtocolData((Session)request.getAttribute("session"), id);
    		
    		if(is == null) {
            	result.setErrorMsg("Protocol with id " + id + " not found.");
            	return new ResponseEntity<JSONResult>(result, HttpStatus.NOT_FOUND);
    		}
			byte[] bytes = IOUtils.toByteArray(is);
			returnStr = Base64.encodeBase64String(bytes);
			is.close();
    	}
    	catch(DexipherModelException e1) {
    		util.logException((Session)request.getAttribute("session"),e1,UserController.class);
    		return new ResponseEntity<>(util.generateJSONResult(e1), HttpStatus.FORBIDDEN);
    	}
    	catch(Exception e){
    		util.logException((Session)request.getAttribute("session"),e,UserController.class);
    		return new ResponseEntity<JSONResult>(util.generateJSONResult(e), HttpStatus.FORBIDDEN);
    	}
    	return new ResponseEntity<>(returnStr,HttpStatus.OK);
    }      
    @RequestMapping(value = "", params="import", method = RequestMethod.POST)
    public ResponseEntity<?> importProtocolData(HttpServletRequest request,@RequestBody String convertedStr) {
    	JSONResult result = new JSONResult();
    	try{
    		byte[] imageByte=Base64.decodeBase64(convertedStr);
    		InputStream inputStream = new ByteArrayInputStream(imageByte);
    		protocolModel.importProtocolData((Session)request.getAttribute("session"), inputStream);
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
    @RequestMapping(value = "/existence",params = "name", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> existsByName(HttpServletRequest request,
    		@RequestParam(value = "name") String name) {    	
    	JSONResult result = new JSONResult();
    	boolean bExistence = false;  	
    	
    	try{
    		bExistence = protocolModel.existsByName((Session)request.getAttribute("session"), name.equals("null")?null:name);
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
