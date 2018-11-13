package tirc.ma.dexipher_server.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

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

import tirc.authority.Menu;
import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.DexipherModelException;
import tirc.ma.dexipher_model.FunctionPrivilege;
import tirc.ma.dexipher_model.Role;
import tirc.ma.dexipher_model.User;
import tirc.tool.rdbasst.ObjectConverter;

@RestController
@RequestMapping("/api/role")
public class RoleController {
	@Resource private ServerUtil util ;
	
	@Resource(type=AccountModel.class)
	private AccountModel accountModel ;

	@RequestMapping(value = "", method = RequestMethod.POST)
    public @ResponseBody ResponseEntity<?> createRole(HttpServletRequest request,
    		@RequestBody Map<String, Object> map) {
    	
    	JSONResult result = new JSONResult();
    	
    	try{
    		Role role = new Role();
    		role.setCreateTS((String)map.get("createTS"));
    		role.setDesc((String)map.get("desc"));
    		role.setID((String)map.get("ID"));
    		role.setName((String)map.get("name"));
    		accountModel.createRole((Session)request.getAttribute("session"), role);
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
    public @ResponseBody ResponseEntity<?> updateRole(HttpServletRequest request,
    		@PathVariable("id") String id, 
    		@RequestBody Map<String, Object> map) {
    	JSONResult result = new JSONResult();
    	
    	try{
    		Session session = (Session)request.getAttribute("session");
    		
    		Role foundRole = accountModel.findRoleByID(session, id.equals("null")?null:id);
    		
    		if(foundRole == null){
    			result.setErrorMsg("Unable to update. Role with id " + id + " not found.");
    			return new ResponseEntity<JSONResult>(result, HttpStatus.NOT_FOUND);
    		}
    		Role role = new Role();
    		role.setID(id);
    		role.setCreateTS((String)map.get("createTS"));
    		role.setDesc((String)map.get("desc"));
    		role.setName((String)map.get("name"));
    		
    		accountModel.updateRole((Session)request.getAttribute("session"), role);
    		role.setID(id.equals("null")?null:id);
    		accountModel.updateRole(session, role);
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
    @RequestMapping(value = "/{id}/permission", method = RequestMethod.PUT)
    public @ResponseBody ResponseEntity<?> updatePermissionByRole(HttpServletRequest request,
    		@PathVariable("id") String id, 
    		@RequestBody Collection<FunctionPrivilege> menus) {
    	JSONResult result = new JSONResult();
    	
    	try{
    		Session session = (Session)request.getAttribute("session");
    		
    		Role foundRole = accountModel.findRoleByID(session, id.equals("null")?null:id);
    		
    		if(foundRole == null){
    			result.setErrorMsg("Unable to upate. Role with id " + id + " not found.");
    			return new ResponseEntity<JSONResult>(result, HttpStatus.NOT_FOUND);
    		}

    		accountModel.updatePermissionByRole(session, foundRole , menus);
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
	  public @ResponseBody ResponseEntity<?> removeRole(HttpServletRequest request,
			  @PathVariable("id") String id) {
	    	JSONResult result = new JSONResult();
	    	
	    	try{
	    		Session session = (Session)request.getAttribute("session");
	    		
	    		Role foundRole = accountModel.findRoleByID(session, id.equals("null")?null:id);
	    		
	    		if(foundRole == null){
	    			result.setErrorMsg("Unable to delete. Role with id " + id + " not found.");
	    			return new ResponseEntity<JSONResult>(result, HttpStatus.NOT_FOUND);
	    		}
	    		
	    		accountModel.deleteRole(session, id.equals("null")?null:id);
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
    public @ResponseBody ResponseEntity<?> findRoleByID(HttpServletRequest request,
    		@PathVariable("id") String id) {    	
    	JSONResult result = new JSONResult();
    	Role role = null;    	
    	try{
   		
        	role = accountModel.findRoleByID((Session)request.getAttribute("session"), id.equals("null")?null:id);
        	
            if (role == null) {
            	result.setErrorMsg("Role with id " + id + " not found.");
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
    	
    	return new ResponseEntity<Role>(role, HttpStatus.OK);
    }
    @RequestMapping(value = "",params = "name", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findRoleByName(HttpServletRequest request,
    		@RequestParam(value = "name") String name) {    	
    	JSONResult result = new JSONResult();
    	Role role = null;    	
    	try{
   		
        	role = accountModel.findRoleByName((Session)request.getAttribute("session"), name.equals("null")?null:name);
        	
            if (role == null) {
            	result.setErrorMsg("Role with name " + name + " not found.");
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
    	
    	return new ResponseEntity<Role>(role, HttpStatus.OK);
    }
    @RequestMapping(value = "",params = "userID", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findRoles(HttpServletRequest request,
    		@RequestParam(value = "userID") String userID) {    	
    	JSONResult result = new JSONResult();
    	Collection<Role> roles = null;    	
    	try{
    		Session session = (Session)request.getAttribute("session");
    		User user = accountModel.findUserByID(session, userID);
    		if(user == null) {
    			result.setErrorMsg("User with id " + userID + " not found.");
            	return new ResponseEntity<>(result, HttpStatus.NOT_FOUND);
    		}
        	roles = accountModel.findRoles(session, user);
        	
            if (roles == null) {
            	result.setErrorMsg("Roles with user account " + user.getAccount() + " not found.");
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
    	
    	return new ResponseEntity<>(roles, HttpStatus.OK);
    }
    @RequestMapping(value = "", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findAllRoles(HttpServletRequest request) {    	
    	JSONResult result = new JSONResult();
    	Collection<Role> roles = null;
    	
    	try{
        	roles = accountModel.findAllRoles((Session)request.getAttribute("session"));
        	
            if (roles == null) {
            	result.setErrorMsg("No role found.");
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
    @RequestMapping(value  = "/privilege", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> findRolePrivilege(HttpServletRequest request,
    		@RequestParam(value = "roleName") String roleName) {    	
    	JSONResult result = new JSONResult();
    	List<FunctionPrivilege> list = null;
    	try{  
    		list = accountModel.findRolePrivilege((Session)request.getAttribute("session"),roleName.equals("null")?null:roleName);
        	
            if (list == null) {
            	result.setErrorMsg("Privilege with role name "+ roleName +" not found.");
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
}