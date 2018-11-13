package tirc.ma.dexipher_server.service;

import java.util.List;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.google.gson.Gson;

import tirc.authority.Session;
import tirc.ma.dexipher_model.ClientInfo;
import tirc.ma.dexipher_model.DexipherModelException;
import tirc.ma.dexipher_model.RawAssayModel;

@RestController
@RequestMapping("/api/clientInfo")
public class ClientInfoController {
	@Resource private ServerUtil util ;
	
	@Resource
	private RawAssayModel rawAssayModel ;

	@RequestMapping(value = "", method = RequestMethod.POST)
    public @ResponseBody ResponseEntity<?> updateClientInfo(HttpServletRequest request,@RequestBody ClientInfo clientInfo) {
    	
    	JSONResult result = new JSONResult();
    	
    	try{
    		rawAssayModel.updateClientInfo((Session)request.getAttribute("session"),clientInfo);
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
    public @ResponseBody ResponseEntity<?> getAllClientInfo(HttpServletRequest request) {    
    	
    	JSONResult result = new JSONResult();
    	List<ClientInfo> list = null;
    	
    	try{
    		list = rawAssayModel.getAllClientInfo((Session)request.getAttribute("session"));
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
