package tirc.ma.dexipher_server.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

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
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.DexipherModelException;
import tirc.ma.dexipher_model.EPrivilege;
import tirc.ma.dexipher_model.EViewType;
import tirc.ma.dexipher_model.FunctionPrivilege;
import tirc.ma.dexipher_model.LogModel;
import tirc.ma.dexipher_model.ReportDataField;
import tirc.ma.dexipher_model.Role;
import tirc.ma.dexipher_model.User;

@RestController
@RequestMapping("/api/user")
public class UserController {
	@Resource private AccountModel accountModel ;
	@Resource private ServerUtil util ;
	
	private ReportDataField generateReportDataField(Map<String,Boolean> map) {
		ReportDataField fields = new ReportDataField();
		fields.setCancerType(map.get("cancerType"));
		fields.setFrameID(map.get("frameID"));
		fields.setFrameSeq(map.get("frameSeq"));
		fields.setMfi(map.get("MFI"));
		fields.setMfi_cv(map.get("mfi_cv"));
		fields.setMfi_sd(map.get("mfi_sd"));
		fields.setMicroDiscCount(map.get("microDiscCount"));
		fields.setMicroDiscDesc(map.get("microDiscDesc"));
		fields.setMicroDiscType(map.get("microDiscType"));
		fields.setPatientDOB(map.get("patientDOB"));
		fields.setPatientName(map.get("patientName"));
		fields.setPiCodeNo(map.get("piCodeNo"));
		fields.setSampleDesc(map.get("sampleDesc"));
		fields.setSpecimenID(map.get("specimenID"));
		fields.setWell(map.get("well"));
		fields.setWellType(map.get("wellType"));
		fields.setDilution(map.get("dilution"));
		fields.setScanType(map.get("scanType"));
		return fields;
	}
	@RequestMapping(value = "", method = RequestMethod.POST)
    public @ResponseBody ResponseEntity<?> createUser(HttpServletRequest request,
    		@RequestBody Map<String, Object> map) {
    	JSONResult result = new JSONResult();
    	try{	
			User user = new User();
			user.setAccount((String)map.get("account"));
			user.setCreateTS((String)map.get("createTS"));
			user.setDefaultDataRole((String)map.get("defaultDataRole"));
			user.setEmail((String)map.get("email"));
			user.setEnabled((boolean)map.get("enabled"));
			ArrayList<String> grantedDataRolesList =(ArrayList<String>) map.get("grantedDataRoles"); 
			user.setGrantedDataRoles(new HashSet<String>(grantedDataRolesList));
			user.setID((String)map.get("ID"));
			user.setLanguage((String)map.get("language"));
			user.setName((String)map.get("name"));
			user.setEncryption((String)map.get("encryption"));
			user.setUserName((String)map.get("userName"));
			user.setMinBeadCount(((int)map.get("minBeadCount")));
			user.setMaxRepMfiCv(((int)map.get("maxRepMfiCv")));
			user.setViewType(EViewType.valueOf((String)map.get("viewType")));
			user.setRadius(((int)map.get("radius")));
			user.setReportDataField(generateReportDataField((Map<String,Boolean>) map.get("reportDataField")));
    		accountModel.createUser((Session)request.getAttribute("session"), user);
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
    public @ResponseBody ResponseEntity<?> updateUser(HttpServletRequest request,
    		@PathVariable("id") String id, 
    		@RequestBody Map<String, Object> map) {
    	JSONResult result = new JSONResult();
    	try{
    		Session session = (Session)request.getAttribute("session");
    		
    		User foundUser = accountModel.findUserByID(session, id.equals("null")?null:id);
    		
    		if(foundUser == null){
    			result.setErrorMsg("Unable to update. User with id " + id + " not found.");
    			return new ResponseEntity<>(result, HttpStatus.NOT_FOUND);
    		}
    		
			User user = new User();
			user.setID(id);
			user.setAccount((String)map.get("account"));
			user.setCreateTS((String)map.get("createTS"));
			user.setDefaultDataRole((String)map.get("defaultDataRole"));
			user.setEmail((String)map.get("email"));
			user.setEnabled((boolean)map.get("enabled"));
			ArrayList<String> grantedDataRolesList =(ArrayList<String>) map.get("grantedDataRoles"); 
			user.setGrantedDataRoles(new HashSet<String>(grantedDataRolesList));
			user.setLanguage((String)map.get("language"));
			user.setName((String)map.get("name"));
			user.setEncryption((String)map.get("encryption"));
			user.setUserName((String)map.get("userName"));
			user.setMinBeadCount(((int)map.get("minBeadCount")));
			user.setMaxRepMfiCv(((int)map.get("maxRepMfiCv")));
			user.setViewType(EViewType.valueOf((String)map.get("viewType")));
			user.setRadius(((int)map.get("radius")));
			user.setReportDataField(generateReportDataField((Map<String,Boolean>) map.get("reportDataField")));
    		accountModel.updateUser((Session)request.getAttribute("session"), user);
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
	  public @ResponseBody ResponseEntity<?> removeUser(HttpServletRequest request,
			  @PathVariable("id") String id) {
	    	JSONResult result = new JSONResult();
	    	
	    	try{
	    		Session session = (Session)request.getAttribute("session");
	    		
	    		User foundUser = accountModel.findUserByID(session, id.equals("null")?null:id);
	    		
	    		if(foundUser == null){
	    			result.setErrorMsg("Unable to delete. User with id " + id + " not found.");
	    			return new ResponseEntity<JSONResult>(result, HttpStatus.NOT_FOUND);
	    		}
	    		
	    		accountModel.deleteUser(session, id.equals("null")?null:id);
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
    public @ResponseBody ResponseEntity<?> findUserByID(HttpServletRequest request,
    		@PathVariable("id") String id) {    	
    	JSONResult result = new JSONResult();
    	User user = null;    	
    	try{
   		
        	user = accountModel.findUserByID((Session)request.getAttribute("session"), id.equals("null")?null:id);
        	
            if (user == null) {
            	result.setErrorMsg("User with id " + id + " not found.");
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
    	
    	return new ResponseEntity<User>(user, HttpStatus.OK);
    }
    @RequestMapping(value  = "", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findAllUsers(HttpServletRequest request) {    	
    	JSONResult result = new JSONResult();
    	
    	Collection<User> users = null;
    	
    	try{
			users = accountModel.findAllUsers((Session)request.getAttribute("session"));
			
			if (users == null) {
				result.setErrorMsg("No user found.");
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
    	
    	return new ResponseEntity<Collection<User>>(users, HttpStatus.OK);
    }
    @RequestMapping(value  = "",params = "account", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findUserByAccount(HttpServletRequest request,
    	   @RequestParam(value = "account") String account) {    	
    	JSONResult result = new JSONResult();
    	User user = null; 
    	
    	try{
    		 
        	user = accountModel.findUserByAccount((Session)request.getAttribute("session"),
        			account.equals("null")?null:account);
        	
            if (user == null) {
            	result.setErrorMsg("User with account " + account + " not found.");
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
    	
    	return new ResponseEntity<User>(user, HttpStatus.OK);
    }
    @RequestMapping(value  = "",params = "dataGroup", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findUsersByGrantedDataGroup(HttpServletRequest request,
    	   @RequestParam(value = "dataGroup") String dataGroup) {    	
    	JSONResult result = new JSONResult();
    	Collection<User> users = null; 
    	
    	try{
    		 
        	users = accountModel.findUsersByGrantedDataGroup((Session)request.getAttribute("session"), dataGroup.equals("null")?null:dataGroup);
        	
            if (users == null) {
            	result.setErrorMsg("User with dataGroup " + dataGroup + " not found.");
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
    	
    	return new ResponseEntity<>(users, HttpStatus.OK);
    }
    @RequestMapping(value  = "/privilege", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findUserPrivilege(HttpServletRequest request,
    		@RequestParam("account") String account) {    	
    	JSONResult result = new JSONResult();
    	List<FunctionPrivilege> list = null;
    	try{  
    		list = accountModel.findUserPrivilege((Session)request.getAttribute("session"), account.equals("null")?null:account);
        	
            if (list == null) {
            	result.setErrorMsg("Privilege with account " + account + " not found.");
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
    @RequestMapping(value  = "/currentUserPrivilege", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findCurrentUserPrivilege(HttpServletRequest request) {    	
    	JSONResult result = new JSONResult();
    	List<FunctionPrivilege> list = null;
    	try{  
    		list = accountModel.findCurrentUserPrivilege((Session)request.getAttribute("session"));
        	
            if (list == null) {
            	result.setErrorMsg("CurrentUserPrivilege not found.");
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
    
    @RequestMapping(value  = "/currentUserPrivilegeMap", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findCurrentUserPrivilegeMap(HttpServletRequest request) {    	
    	JSONResult result = new JSONResult();
    	Map<EPrivilege, Boolean> map = null;
    	try{  
    		map = accountModel.findCurrentUserPrivilegeMap((Session)request.getAttribute("session"));
        	
            if (map == null) {
            	result.setErrorMsg("CurrentUserPrivilegeMap not found.");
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
    	
    	return new ResponseEntity<>(map, HttpStatus.OK);
    }    
    
    
    @RequestMapping(value  = "/{id}/granted_role", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findGrantedRoles(HttpServletRequest request,
    		@PathVariable("id") String id) {    	
    	JSONResult result = new JSONResult();
    	Collection<Role> roles = null;
    	try{  
    		User user = accountModel.findUserByID((Session)request.getAttribute("session"), id.equals("null")?null:id);
    		
    		if(user == null) {
    			result.setErrorMsg("User with id " + id + " not found.");
            	return new ResponseEntity<JSONResult>(result, HttpStatus.NOT_FOUND);
    		}
    		
    		roles = accountModel.findGrantedRoles((Session)request.getAttribute("session"), user);
        	
            if (roles == null) {
            	result.setErrorMsg("Granted role with user id " + id + " not found.");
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
    	
    	return new ResponseEntity<Collection<Role>>(roles, HttpStatus.OK);
    }
}