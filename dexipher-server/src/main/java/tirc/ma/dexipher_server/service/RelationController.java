package tirc.ma.dexipher_server.service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
import tirc.ma.dexipher_model.Role;
import tirc.ma.dexipher_model.User;

@RestController
@RequestMapping("/api/relation")
public class RelationController {
	@Resource private ServerUtil util ;
	
	@Resource
	private AccountModel accountModel ;

	@RequestMapping(value = "", params = "privilege",method = RequestMethod.POST)
    public @ResponseBody ResponseEntity<?> grantRoleAndPrivilege(HttpServletRequest request,
    		@RequestParam(value = "roleId") String roleId,
    		@RequestParam(value = "privilege") String privilege) {
    	
    	JSONResult result = new JSONResult();
    	
    	try{
    		Session session = (Session)request.getAttribute("session");
    		Role role = accountModel.findRoleByID(session, roleId);
    		if(role == null){
    			result.setErrorMsg("Unable to grant. Role with id " + roleId + " not found.");
    			return new ResponseEntity<>(result, HttpStatus.NOT_FOUND);
    		}
    		accountModel.grant(session, role, EPrivilege.valueOf(privilege));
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
	@RequestMapping(value = "",params = "userId", method = RequestMethod.POST)
    public @ResponseBody ResponseEntity<?> grantUserAndRole(HttpServletRequest request,
    		@RequestParam(value = "userId") String userId,
    		@RequestParam(value = "roleId") String roleId) {
    	
    	JSONResult result = new JSONResult();
    	
    	try{
    		Session session = (Session)request.getAttribute("session");
    		Role role = accountModel.findRoleByID(session, roleId);
    		if(role == null){
    			result.setErrorMsg("Unable to grant. Role with id " + roleId + " not found.");
    			return new ResponseEntity<>(result, HttpStatus.NOT_FOUND);
    		}
    		User user = accountModel.findUserByID(session, userId);
    		if(user == null){
    			result.setErrorMsg("Unable to grant. User with id " + userId + " not found.");
    			return new ResponseEntity<>(result, HttpStatus.NOT_FOUND);
    		}
    		accountModel.grant(session, user, role);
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
	
	  @RequestMapping(value = "",params = "userId", method = RequestMethod.DELETE)
	  public @ResponseBody ResponseEntity<?> revokeUserAndRole(HttpServletRequest request,
	    		@RequestParam(value = "userId") String userId,
	    		@RequestParam(value = "roleId") String roleId) {
	    	JSONResult result = new JSONResult();
	    	
	    	try{
	    		Session session = (Session)request.getAttribute("session");
	    		Role role = accountModel.findRoleByID(session, roleId);
	    		if(role == null){
	    			result.setErrorMsg("Unable to revoke. Role with id " + roleId + " not found.");
	    			return new ResponseEntity<>(result, HttpStatus.NOT_FOUND);
	    		}
	    		User user = accountModel.findUserByID(session, userId);
	    		if(user == null){
	    			result.setErrorMsg("Unable to revoke. User with id " + userId + " not found.");
	    			return new ResponseEntity<>(result, HttpStatus.NOT_FOUND);
	    		}
	    		accountModel.revoke(session, user, role);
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
	  @RequestMapping(value = "",params = "privilege", method = RequestMethod.DELETE)
	  public @ResponseBody ResponseEntity<?> revokeRoleAndPrivilege(HttpServletRequest request,
	    		@RequestParam(value = "roleId") String roleId,
	    		@RequestParam(value = "privilege") String privilege) {
	    	JSONResult result = new JSONResult();
	    	
	    	try{
	    		Session session = (Session)request.getAttribute("session");
	    		Role role = accountModel.findRoleByID(session, roleId);
	    		if(role == null){
	    			result.setErrorMsg("Unable to revoke. Role with id " + roleId + " not found.");
	    			return new ResponseEntity<>(result, HttpStatus.NOT_FOUND);
	    		}
	    		accountModel.revoke(session, role, EPrivilege.valueOf(privilege));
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