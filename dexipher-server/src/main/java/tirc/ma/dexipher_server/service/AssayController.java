package tirc.ma.dexipher_server.service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.IOUtils;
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
import com.google.gson.reflect.TypeToken;

import tirc.authority.Session;
import tirc.ma.dexipher_model.Assay;
import tirc.ma.dexipher_model.AssayAbstract;
import tirc.ma.dexipher_model.AssayModel;
import tirc.ma.dexipher_model.AssaySample;
import tirc.ma.dexipher_model.Bead;
import tirc.ma.dexipher_model.DexipherModelException;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.EAssayStatus;
import tirc.ma.dexipher_model.EAssayWellStatus;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.KitEncAnalysis;
import tirc.ma.dexipher_model.KitEncCandidate;
import tirc.ma.dexipher_model.KitEncMappingSummary;
import tirc.ma.dexipher_model.LogModel;

@RestController
@RequestMapping("/api/assay")

public class AssayController {
	@Resource private ServerUtil util ;
	@Resource private LogModel logModel;
	@Resource private AssayModel assayModel ;
	
	@RequestMapping(value = "", method = RequestMethod.POST)
	public @ResponseBody ResponseEntity<?> createAssay(HttpServletRequest request,
			@RequestBody Assay assay) {

		try{
			assayModel.createAssay((Session)request.getAttribute("session"), assay);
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
	@RequestMapping(value = "", method = RequestMethod.POST,params = "type")
	public @ResponseBody ResponseEntity<?> createKitAssay(HttpServletRequest request,
			@RequestParam("assayId") String assayId,
			@RequestParam("type") String type,
			@RequestBody Map<Integer, KitEncCandidate> kitEncCandidateMap) {

		JSONResult result = new JSONResult();

		try{
			assayModel.createKitAssay((Session)request.getAttribute("session"), assayId,
					EAnalyzerType.valueOf(type),kitEncCandidateMap);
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
	public @ResponseBody ResponseEntity<?> findAssayByID(HttpServletRequest request,
			@PathVariable("id") String id) {    	
		JSONResult result = new JSONResult();
		Assay assay = null;    	
		try{

			assay = assayModel.findAssayByID((Session)request.getAttribute("session"), id.equals("null")?null:id);

			if (assay == null) {
				result.setErrorMsg("Assay with id " + id + " not found.");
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

		return new ResponseEntity<Assay>(assay, HttpStatus.OK);
	}
	@RequestMapping(value = "/assayAbstract", method = RequestMethod.GET)
	public @ResponseBody ResponseEntity<?> findAssayAbstract(HttpServletRequest request,
			@RequestParam("assayName") String assayName,
			@RequestParam("begin") String begin,
			@RequestParam("end") String end,
			@RequestParam("type") String type,
			@RequestParam("owner") String owner,
			@RequestParam("dataGroup") String dataGroup,
			@RequestParam("keyword") String keyword,
			@RequestParam("assayId") String assayId) {    	
		JSONResult result = new JSONResult();
		List<AssayAbstract> list = null;    	
		try{
			DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
			list = assayModel.findAssayAbstract((Session)request.getAttribute("session"),
					assayName.equals("null")?null:assayName,
					begin.equals("null")?null:LocalDate.parse(begin,dateFormatter),
					end.equals("null")?null:LocalDate.parse(end,dateFormatter),
					type.equals("null")?null:EAnalyzerType.valueOf(type),
					owner.equals("null")?null:owner,
					dataGroup.equals("null")?null:dataGroup,
					keyword.equals("null")?null:keyword,
					assayId.equals("null")?null:assayId
					);

			if (list == null) {
				result.setErrorMsg("No assayAbstract found.");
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
	
	@RequestMapping(value = "/{id}/assayResult", method = RequestMethod.GET)
	public @ResponseBody ResponseEntity<?> findAssayResult(HttpServletRequest request,
			@PathVariable("id") String id,
			@RequestParam("radius") String radius,
			@RequestParam("validBeadCount") String validBeadCount) {    	
		JSONResult result = new JSONResult();
		Assay assay = null;    	
		try{

			assay = assayModel.findAssayResult((Session)request.getAttribute("session"), id.equals("null")?null:id,
					Integer.valueOf(radius),Integer.valueOf(validBeadCount));

			if (assay == null) {
				result.setErrorMsg("AssayResult with id " + id + " not found.");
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

		return new ResponseEntity<Assay>(assay, HttpStatus.OK);
	}
	@RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
	public @ResponseBody ResponseEntity<?> deleteAssayById(HttpServletRequest request,
			@PathVariable("id") String id) {
		JSONResult result = new JSONResult();

		try{
			Session session = (Session)request.getAttribute("session");

			Assay foundAssay = assayModel.findAssayByID(session, id.equals("null")?null:id);

			if(foundAssay == null){
				result.setErrorMsg("Unable to delete. Assay with id " + id + " not found.");
				return new ResponseEntity<JSONResult>(result, HttpStatus.NOT_FOUND);
			}

			assayModel.deleteAssayById(session, id.equals("null")?null:id);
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
	@RequestMapping(value = "", method = RequestMethod.DELETE)
	public @ResponseBody ResponseEntity<?> deleteAssayByRawAssayId(HttpServletRequest request,
			@RequestParam("rawAssayId") String rawAssayId) {
		JSONResult result = new JSONResult();

		try{
			Session session = (Session)request.getAttribute("session");

			assayModel.deleteAssayByRawAssayId(session, rawAssayId.equals("null")?null:rawAssayId);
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
	@RequestMapping(value = "", method = RequestMethod.DELETE, params = "temp")
	public @ResponseBody ResponseEntity<?> deleteTempAssay(HttpServletRequest request,
			@RequestParam("rawAssayId") String rawAssayId) {
		JSONResult result = new JSONResult();

		try{
			Session session = (Session)request.getAttribute("session");

			assayModel.deleteTempAssay(session, rawAssayId.equals("null")?null:rawAssayId);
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
	@RequestMapping(value = "/{assayId}/well/{wellIdx}/bead", method = RequestMethod.PUT)
	public @ResponseBody ResponseEntity<?> updateAssayWell(HttpServletRequest request,
			@PathVariable("assayId") String assayId,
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
			
			assayModel.updateAssayWell(session,
					assayId.equals("null")?null:assayId,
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

	@RequestMapping(value = "/existingCategory", method = RequestMethod.GET)
	public @ResponseBody ResponseEntity<?> findExistingCategories(HttpServletRequest request) {    	
		JSONResult result = new JSONResult();
		Collection<String> collection = null;    	
		try{

			collection = assayModel.findExistingCategories((Session)request.getAttribute("session"));

			if (collection == null) {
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

		return new ResponseEntity<>(collection, HttpStatus.OK);
	}
	@RequestMapping(value = "/cancerType", method = RequestMethod.GET)
	public @ResponseBody ResponseEntity<?> findAllCancerTypes(HttpServletRequest request) {    	
		JSONResult result = new JSONResult();
		Set<String> set = null;    	
		try{

			set = assayModel.findAllCancerTypes((Session)request.getAttribute("session"));

			if (set == null) {
				result.setErrorMsg("No cancer type found.");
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

		return new ResponseEntity<>(set, HttpStatus.OK);
	}
	@RequestMapping(value = "/{id}/status", method = RequestMethod.PUT)
	public @ResponseBody ResponseEntity<?> updateAssayStatus(HttpServletRequest request,
			@PathVariable("id") String id,
			@RequestBody EAssayStatus status) {
		JSONResult result = new JSONResult();
		Session session = (Session)request.getAttribute("session");
		
		try{
			assayModel.updateAssayStatus(session, id, status);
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
	@RequestMapping(value = "/{id}/assaySample/{sampleId}", method = RequestMethod.PUT)
	public @ResponseBody ResponseEntity<?> updateAssaySample(HttpServletRequest request,
			@PathVariable("id") String id,
			@PathVariable("sampleId") String sampleId,
			@RequestBody AssaySample assaySample) {
		JSONResult result = new JSONResult();
		Session session = (Session)request.getAttribute("session");
		
		try{
			assayModel.updateAssaySample(session,id,assaySample);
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
    @RequestMapping(value = "", params="export",method = RequestMethod.POST)
    public @ResponseBody ResponseEntity<?> exportAssayData(HttpServletRequest request,@RequestBody String[] ids) {
    	JSONResult result = new JSONResult();
    	String returnStr = null;
    	try{
    		InputStream is = assayModel.exportAssayData((Session)request.getAttribute("session"),ids);
    		
    		if(is == null) {
            	result.setErrorMsg("No exported assay found.");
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
	    public ResponseEntity<?> importAssayData(HttpServletRequest request,@RequestBody String convertedStr) {
	    	JSONResult result = new JSONResult();
	    	String rawAssayId = null;
	    	try{
//	    		System.out.println("convertedStr : "+convertedStr);
	    		byte[] imageByte=Base64.decodeBase64(convertedStr);
	    		InputStream inputStream = new ByteArrayInputStream(imageByte);
	    		rawAssayId = assayModel.importAssayData((Session)request.getAttribute("session"), inputStream);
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
		@RequestMapping(value = "/{id}/kitEncMappingSummary", method = RequestMethod.GET)
		public @ResponseBody ResponseEntity<?> submitKitAssay(HttpServletRequest request,
				@PathVariable("id") String id, @RequestParam("type") String type) {    	
			JSONResult result = new JSONResult();
			KitEncMappingSummary summary = null;
			try{
				summary = assayModel.submitKitAssay((Session)request.getAttribute("session"),id, EAnalyzerType.valueOf(type));
				Map<Integer, KitEncCandidate> map = summary.getCandidateMap();
				
				if (map.size() == 0) {
					result.setErrorMsg("KitEncCandidate with assayId " + id + " not found.");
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

			return new ResponseEntity<>(summary, HttpStatus.OK);
		}  
		
		@RequestMapping(value = "/kitEncAnalysis", method = RequestMethod.POST)
		public @ResponseBody ResponseEntity<?> analyzeKitAssay(HttpServletRequest request,
				@RequestParam("autoMapping") String autoMapping, @RequestParam("type") String type,
				@RequestBody Map<Integer, KitEncCandidate> kitEncCandidateMap) {    	
			JSONResult result = new JSONResult();
			List<KitEncAnalysis> list = null;	
			try{
				list = assayModel.analyzeKitAssay((Session)request.getAttribute("session"), kitEncCandidateMap, EAnalyzerType.valueOf(type),
						Boolean.valueOf(autoMapping));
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
}
