package tirc.ma.dexipher_server.service;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.List;
import java.util.Map;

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
import org.springframework.web.multipart.MultipartFile;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import tirc.authority.Session;
import tirc.ma.dexipher_model.AssayModel;
import tirc.ma.dexipher_model.Bead;
import tirc.ma.dexipher_model.DexipherModelException;
import tirc.ma.dexipher_model.EAssayWellStatus;
import tirc.ma.dexipher_model.EFrameFormat;
import tirc.ma.dexipher_model.EFrameType;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.Protocol;
import tirc.ma.dexipher_model.RawAssay;
import tirc.ma.dexipher_model.RawAssayModel;
import tirc.ma.dexipher_model.RawAssayWell;
@RestController
@RequestMapping("/api/rawAssay")
public class RawAssayController {
	@Resource private ServerUtil util ;
	
	@Resource
	private RawAssayModel rawAssayModel ;
	@Resource
	private AssayModel assayModel ;
	
	
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findRawAssayById(HttpServletRequest request,
    		@PathVariable("id") String id) {    	
    	JSONResult result = new JSONResult();
    	RawAssay rawAssay = null;    	
    	try{
   		
    		rawAssay = rawAssayModel.findRawAssayById((Session)request.getAttribute("session"), id.equals("null")?null:id);
        	
            if (rawAssay == null) {
            	result.setErrorMsg("RawAssay with id " + id + " not found.");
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
    	
    	return new ResponseEntity<>(rawAssay, HttpStatus.OK);
    }
	@RequestMapping(value = "/{id}", method = RequestMethod.PUT)
    public @ResponseBody ResponseEntity<?> updateAssayInfo(HttpServletRequest request,
    		@PathVariable("id") String id, @RequestBody RawAssay rawAssay) {
    	
    	JSONResult result = new JSONResult();
    	
    	try{    		
    		RawAssay foundRawAssay = rawAssayModel.findRawAssayById((Session)request.getAttribute("session"), id.equals("null")?null:id);
    		
    		if(foundRawAssay == null){
    			result.setErrorMsg("Unable to upate. RawAssay with id " + id + " not found.");
    			return new ResponseEntity<JSONResult>(result, HttpStatus.NOT_FOUND);
    		}
    		
    		assayModel.updateAssayInfo((Session)request.getAttribute("session"), rawAssay);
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
	
	@RequestMapping(value = "/{rawAssayId}/well/{wellIdx}/bead", method = RequestMethod.PUT)
	public @ResponseBody ResponseEntity<?> updateAssayWell(HttpServletRequest request,
			@PathVariable("rawAssayId") String rawAssayId,
			@PathVariable("wellIdx") int wellIdx, 
			@RequestParam("wellStatus") String wellStatus,
			@RequestParam("version") String version,
			@RequestBody Map<String, String> payload) 
	{
		JSONResult result = new JSONResult();
		Session session = (Session)request.getAttribute("session");
		
		try{
			String desc = payload.get("description");
			String beadStr = payload.get("bead");
			Collection<Bead> beads = new Gson().fromJson(beadStr, new TypeToken<Collection<Bead>>(){}.getType());
			
			rawAssayModel.updateAssayWell(session,
					rawAssayId.equals("null")?null:rawAssayId,
					wellIdx,
					desc.equals("null")?null:desc,
					beads,
					EAssayWellStatus.valueOf(wellStatus),
					ERecognitionVersion.valueOf(version));
			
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
	
    @RequestMapping(value = "/existence",params = "name", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> existsByName(HttpServletRequest request,
    		@RequestParam(value = "name") String name) {    	
    	JSONResult result = new JSONResult();
    	boolean bExistence = false;  	
    	
    	try{
    		bExistence = rawAssayModel.existsByName((Session)request.getAttribute("session"), name.equals("null")?null:name);
    	}
    	catch(DexipherModelException e1) {
    		util.logException((Session)request.getAttribute("session"),e1,UserController.class);
    		return new ResponseEntity<>(util.generateJSONResult(e1), HttpStatus.FORBIDDEN);
    	}
    	catch(Exception e){
    		util.logException((Session)request.getAttribute("session"),e,UserController.class);
    		return new ResponseEntity<JSONResult>(util.generateJSONResult(e), HttpStatus.FORBIDDEN);
    	}
    	
    	return new ResponseEntity<>(bExistence, HttpStatus.OK);
    }

    public File convert(MultipartFile file) throws IOException
    {    
        File convFile = new File(file.getOriginalFilename());
        convFile.createNewFile(); 
        FileOutputStream fos = new FileOutputStream(convFile); 
        fos.write(file.getBytes());
        fos.close(); 
        return convFile;
    }

    @RequestMapping(value = "/{rawAssayId}/well/{wellIdx}/frame/{frameIdx}", method = RequestMethod.POST)
    public ResponseEntity<?> setFrame(HttpServletRequest request,
    		@PathVariable("rawAssayId") String rawAssayId,
    		@PathVariable("wellIdx") int wellIdx,
    		@PathVariable("frameIdx") int frameIdx, 
    		@RequestParam("format") String format,
    		@RequestParam("type") String type,
    		@RequestBody String encodeImg) {
    	JSONResult result = new JSONResult();
    	try{
    		byte[] imageByte=Base64.decodeBase64(encodeImg);
    		InputStream inputStream = new ByteArrayInputStream(imageByte);

    		rawAssayModel.setFrame((Session)request.getAttribute("session"), 
    				rawAssayId.equals("null")?null:rawAssayId,
    				format.equals("null")?null:EFrameFormat.valueOf(format),wellIdx,frameIdx,
    			    type.equals("null")?null:EFrameType.valueOf(type),    						
    			    		inputStream);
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
    @RequestMapping(value = "/{rawAssayId}/well/{wellIdx}/frame/{frameIdx}", 
    		method = RequestMethod.GET,produces = MediaType.IMAGE_JPEG_VALUE)
    public @ResponseBody ResponseEntity<?> getFrame(HttpServletRequest request,
    		@PathVariable("rawAssayId") String rawAssayId,
    		@PathVariable("wellIdx") int wellIdx,
    		@PathVariable("frameIdx") int frameIdx, 
    		@RequestParam("format") String format,
    		@RequestParam("type") String type) {
    	JSONResult result = new JSONResult();
    	InputStream is = null;
    	String imageStr;
    	byte[] bytes;
    	try{
    		is = rawAssayModel.getFrame((Session)request.getAttribute("session"), rawAssayId.equals("null")?null:rawAssayId,
    				format.equals("null")?null:EFrameFormat.valueOf(format),wellIdx,frameIdx,
    			    type.equals("null")?null:EFrameType.valueOf(type));
    		
    		if(is == null) {
            	result.setErrorMsg("Frame with rawAssayId " + rawAssayId + " , wellIdx " + wellIdx+
            			",frameIdx "+frameIdx+"not found.");
            	return new ResponseEntity<JSONResult>(result, HttpStatus.NOT_FOUND);
    		}
			bytes = IOUtils.toByteArray(is);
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
    @RequestMapping(value = "/category", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findAllCategories(HttpServletRequest request) {    	
    	JSONResult result = new JSONResult();
    	List<String> list = null;    	
    	try{
   		
    		list = rawAssayModel.findAllCategories((Session)request.getAttribute("session"));
        	
            if (list == null) {
            	result.setErrorMsg("No category found.");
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
    	
    	return new ResponseEntity<>(list, HttpStatus.OK);
    }
    @RequestMapping(value = "/id", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findAllRawAssays(HttpServletRequest request) {    	
    	JSONResult result = new JSONResult();
    	List<String> list = null;    	
    	try{
   		
    		list = rawAssayModel.findAllRawAssays((Session)request.getAttribute("session"));
        	
            if (list == null) {
            	result.setErrorMsg("No rawAssay found.");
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
    	
    	return new ResponseEntity<>(list, HttpStatus.OK);
    }
	  @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
	  public @ResponseBody ResponseEntity<?> deleteRawAssay(HttpServletRequest request,
			  @PathVariable("id") String id) {
	    	JSONResult result = new JSONResult();
	    	
	    	try{
	    		Session session = (Session)request.getAttribute("session");
	    		
//	    		RawAssay foundRawAssay = rawAssayModel.findRawAssayByID(session, id.equals("null")?null:id);
//	    		
//	    		if(foundRawAssay == null){
//	    			result.setErrorMsg("Unable to delete. RawAssay with id " + id + " not found.");
//	    			return new ResponseEntity<JSONResult>(result, HttpStatus.NOT_FOUND);
//	    		}
	    		
	    		rawAssayModel.deleteRawAssay(session, id.equals("null")?null:id);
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

	    @RequestMapping(value = "/{rawAssayId}/well/{wellIdx}/image",params = "export",method = RequestMethod.GET,produces="application/zip")
	    public @ResponseBody ResponseEntity<?> exportImage(HttpServletRequest request,@PathVariable("rawAssayId") String rawAssayId,
	    		@PathVariable("wellIdx") int wellIdx) {
	    	JSONResult result = new JSONResult();
	    	byte[] bytes;
	    	try{
	    		InputStream is = assayModel.exportAssayImage((Session)request.getAttribute("session"), rawAssayId, wellIdx);
	    		
	    		if(is == null) {
	            	result.setErrorMsg("RawAssay with id " + rawAssayId + ", wellIdx "+ wellIdx + " not found.");
	            	return new ResponseEntity<JSONResult>(result, HttpStatus.NOT_FOUND);
	    		}
				bytes = IOUtils.toByteArray(is);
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
	    	return new ResponseEntity<>(bytes,HttpStatus.OK);
	    } 	
	    @RequestMapping(value = "/{rawAssayId}/well/{wellIdx}/image",params = "import",method = RequestMethod.POST)
	    public @ResponseBody ResponseEntity<?> importImage(HttpServletRequest request,@PathVariable("rawAssayId") String rawAssayId,
	    		@PathVariable("wellIdx") int wellIdx,@RequestBody String convertedStr) {
	    	JSONResult result = new JSONResult();
	    	try{
	    		byte[] imageByte=Base64.decodeBase64(convertedStr);
	    		InputStream inputStream = new ByteArrayInputStream(imageByte);
	    		assayModel.importAssayImage((Session)request.getAttribute("session"), inputStream,rawAssayId,wellIdx);
	    	}
	    	catch(DexipherModelException e1) {
	    		util.logException((Session)request.getAttribute("session"),e1,UserController.class);
	    		return new ResponseEntity<>(util.generateJSONResult(e1), HttpStatus.FORBIDDEN);
	    	}
	    	catch(Exception e){
	    		util.logException((Session)request.getAttribute("session"),e,UserController.class);
	    		return new ResponseEntity<JSONResult>(util.generateJSONResult(e), HttpStatus.FORBIDDEN);
	    	}
	    	return new ResponseEntity<>(rawAssayId, HttpStatus.OK);
	    } 
	    @RequestMapping(value = "/{rawAssayId}/rawAssayWell", method = RequestMethod.GET)
	    public @ResponseBody ResponseEntity<?> findAllRawAssayWells(HttpServletRequest request,
	    		@PathVariable("rawAssayId") String rawAssayId) {    	
	    	JSONResult result = new JSONResult();
	    	List<RawAssayWell> list = null;    	
	    	try{
	   		
	    		list = rawAssayModel.findAllRawAssayWells((Session)request.getAttribute("session"),rawAssayId);
	        	
	            if (list == null) {
	            	result.setErrorMsg("No rawAssayWell found.");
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
	    	
	    	return new ResponseEntity<>(list, HttpStatus.OK);
	    }	    
	    @RequestMapping(value = "/refresh", method = RequestMethod.GET)
	    public @ResponseBody ResponseEntity<?> refresh(HttpServletRequest request,
	    		@RequestParam("rawAssayId") String rawAssayId) {
			JSONResult result = new JSONResult();

	    	try{
	    		rawAssayModel.refresh((Session)request.getAttribute("session"),rawAssayId);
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
