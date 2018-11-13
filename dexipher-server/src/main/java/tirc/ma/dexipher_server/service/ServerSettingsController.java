package tirc.ma.dexipher_server.service;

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
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.google.gson.Gson;

import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.DexipherModelException;
import tirc.ma.dexipher_model.LogModel;
import tirc.ma.dexipher_model.Nickname;
import tirc.ma.dexipher_model.ServerSettings;

@RestController
@RequestMapping("/api/serverSettings")
public class ServerSettingsController {
	@Resource private ServerUtil util ;
	
	@Resource
	private AccountModel accountModel ;

	@RequestMapping(value = "", method = RequestMethod.PUT)
    public @ResponseBody ResponseEntity<?> setServerSettings(HttpServletRequest request,
    		@RequestBody ServerSettings settings) {
    	
    	JSONResult result = new JSONResult();
    	
    	try{
    		accountModel.setServerSettings((Session)request.getAttribute("session"), settings);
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
    @RequestMapping(value = "", method = RequestMethod.GET)
    public @ResponseBody ResponseEntity<?> getServerSettings(HttpServletRequest request) {    	
    	JSONResult result = new JSONResult();
    	ServerSettings settings = null;    	
    	try{
   		
    		settings = accountModel.getServerSettings((Session)request.getAttribute("session"));
        	
            if (settings == null) {
            	result.setErrorMsg("ServerSettings not found.");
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
    	
    	return new ResponseEntity<>(settings, HttpStatus.OK);
    }
}
