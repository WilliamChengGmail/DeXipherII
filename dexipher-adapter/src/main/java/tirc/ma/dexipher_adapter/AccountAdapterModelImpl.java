package tirc.ma.dexipher_adapter;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import tirc.authority.DataObject;
import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.EPrivilege;
import tirc.ma.dexipher_model.EViewType;
import tirc.ma.dexipher_model.FunctionPrivilege;
import tirc.ma.dexipher_model.ReportDataField;
import tirc.ma.dexipher_model.Role;
import tirc.ma.dexipher_model.ServerSettings;
import tirc.ma.dexipher_model.User;

//@Component
public class AccountAdapterModelImpl implements AccountModel
{
	private static Logger logger = LoggerFactory.getLogger( AccountAdapterModelImpl.class ) ;
	private Gson gson = new Gson(); 
	
	public void setUrl(String url) {
		Util.host = url;
	}

	public void createRole(Session session, Role role) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"POST","api/role",null,gson.toJson(role));
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
	}
	@Override
	public void updateRole(Session session, Role role) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"PUT","api/role/"+role.getID(),null,gson.toJson(role));
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
	}
	@Override
	public void deleteRole(Session session, String roleID) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"DELETE","api/role/"+roleID,null,null);
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
	}

	@Override
	public Role findRoleByName(Session session, String roleName) {
		//OBJECT RETURNED
		Role role = null;
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>();
			params.put("name", roleName);
			String response = Util.sendRequest(session,"GET","api/role",params,null);
			
			if(response != null) {				
				Map<String, Object> map = gson.fromJson(response, new TypeToken<Map<String, Object>>(){}.getType());
	    		role = new Role();
	    		role.setCreateTS((String)map.get("createTS"));
	    		role.setDesc((String)map.get("desc"));
	    		role.setID((String)map.get("id"));
	    		role.setName((String)map.get("name"));
	    		
			}
			
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return role;
	}
	@Override
	public Collection<Role> findAllRoles(Session session) {
		//OBJECT RETURNED
		Collection<Role> roles = new ArrayList<Role>();
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET","api/role",null,null);
			
			if(response != null){
				ArrayList<Map<String, Object>> list = gson.fromJson(response, new TypeToken<ArrayList<Map<String, Object>>>(){}.getType());
				for(Map<String, Object> map:list) {
					Role role = new Role();
		    		role.setCreateTS((String)map.get("createTS"));
		    		role.setDesc((String)map.get("desc"));
		    		role.setID((String)map.get("id"));
		    		role.setName((String)map.get("name"));
					roles.add(role);
				}
			}
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return roles;
	}
	@Override
	public void createUser(Session session, User user) {
		try {

			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"POST","api/user",null,gson.toJson(user));
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
	}

	@Override
	public void updateUser(Session session, User user) {
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"PUT","api/user/"+user.getID(),null,gson.toJson(user));
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
	}

	@Override
	public void deleteUser(Session session, String userID) {
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"DELETE","api/user/"+userID,null,null);
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
	}
	private ReportDataField generateReportDataField(Map<String,Boolean> map) {
		ReportDataField fields = new ReportDataField();
		fields.setCancerType(map.get("cancerType"));
		fields.setFrameID(map.get("frameID"));
		fields.setFrameSeq(map.get("frameSeq"));
		fields.setMfi(map.get("mfi"));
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
	@Override
	public User findUserByID(Session session, String userID) {	
		//OBJECT RETURNED
		User user = null;
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET","api/user/"+userID,null,null);
			
			if(response != null) {
				Map<String, Object> map = gson.fromJson(response, new TypeToken<Map<String, Object>>(){}.getType());
				
				user = new User();
				user.setAccount((String)map.get("account"));
				user.setCreateTS((String)map.get("createTS"));
				user.setDefaultDataRole((String)map.get("defaultDataRole"));
				user.setEmail((String)map.get("email"));
				user.setEnabled((boolean)map.get("enabled"));
				ArrayList<String> grantedDataRolesList =(ArrayList<String>) map.get("grantedDataRoles"); 
				user.setGrantedDataRoles(new HashSet<String>(grantedDataRolesList));
				user.setID((String)map.get("id"));
				user.setLanguage((String)map.get("language"));
				user.setName((String)map.get("name"));
				user.setEncryption((String)map.get("encryption"));
				user.setUserName((String)map.get("userName"));
				user.setMinBeadCount(((Double)map.get("minBeadCount")).intValue());
				user.setMaxRepMfiCv(((Double)map.get("maxRepMfiCv")).intValue());
				user.setViewType(EViewType.valueOf((String)map.get("viewType")));
				user.setRadius(((Double)map.get("radius")).intValue());
				user.setReportDataField(generateReportDataField((Map<String,Boolean>) map.get("reportDataField")));
			}
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		logger.debug("User : "+gson.toJson(user));
		return user;
	}

	@Override
	public Collection<User> findAllUsers(Session session) {
		//OBJECT RETURNED
		Collection<User> users = new ArrayList<User>();
		
		try {			
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET","api/user",null,null);
		
			if(response != null) {
				ArrayList<Map<String, Object>> result = gson.fromJson(response, new TypeToken<ArrayList<Map<String, Object>>>(){}.getType());
				
				for(Map<String, Object> map:result) {
					User user = new User();
					user.setAccount((String)map.get("account"));
					user.setCreateTS((String)map.get("createTS"));
					user.setDefaultDataRole((String)map.get("defaultDataRole"));
					user.setEmail((String)map.get("email"));
					user.setEnabled((boolean)map.get("enabled"));
					ArrayList<String> grantedDataRolesList =(ArrayList<String>) map.get("grantedDataRoles"); 
					user.setGrantedDataRoles(new HashSet<String>(grantedDataRolesList));
					user.setID((String)map.get("id"));
					user.setLanguage((String)map.get("language"));
					user.setName((String)map.get("name"));
					user.setEncryption((String)map.get("encryption"));
					user.setUserName((String)map.get("userName"));
					user.setMinBeadCount(((Double)map.get("minBeadCount")).intValue());
					user.setMaxRepMfiCv(((Double)map.get("maxRepMfiCv")).intValue());
					user.setViewType(EViewType.valueOf((String)map.get("viewType")));
					user.setRadius(((Double)map.get("radius")).intValue());
					user.setReportDataField(generateReportDataField((Map<String,Boolean>) map.get("reportDataField")));
					users.add(user);
				}
			}	
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return users;
	}
	
	@Override
	public User findUserByAccount(Session session, String account) {
		//OBJECT RETURNED
		User user = null;
		
		try {			
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>(); 
			params.put("account", account);
			String response = Util.sendRequest(session,"GET","api/user",params,null);
			
			if(response != null) {				
				Map<String, Object> map = gson.fromJson(response, new TypeToken<Map<String, Object>>(){}.getType());
				user = new User();
				user.setAccount((String)map.get("account"));
				user.setCreateTS((String)map.get("createTS"));
				user.setDefaultDataRole((String)map.get("defaultDataRole"));
				user.setEmail((String)map.get("email"));
				user.setEnabled((boolean)map.get("enabled"));
				ArrayList<String> grantedDataRolesList =(ArrayList<String>) map.get("grantedDataRoles"); 
				user.setGrantedDataRoles(new HashSet<String>(grantedDataRolesList));
				user.setID((String)map.get("id"));
				user.setLanguage((String)map.get("language"));
				user.setName((String)map.get("name"));
				user.setEncryption((String)map.get("encryption"));
				user.setUserName((String)map.get("userName"));
				user.setMinBeadCount(((Double)map.get("minBeadCount")).intValue());
				user.setMaxRepMfiCv(((Double)map.get("maxRepMfiCv")).intValue());
				user.setViewType(EViewType.valueOf((String)map.get("viewType")));
				user.setRadius(((Double)map.get("radius")).intValue());
				user.setReportDataField(generateReportDataField((Map<String,Boolean>) map.get("reportDataField")));
			}
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return user;
	}
	
	@Override
	public List<FunctionPrivilege> findUserPrivilege(Session session, String account) {
		//OBJECT RETURNED
		List<FunctionPrivilege> list = new ArrayList<FunctionPrivilege>();
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>(); 
			params.put("account", account);
			String response = Util.sendRequest(session,"GET","api/user/privilege",params,null);
			
			if(response != null) {
				list =gson.fromJson(response, new TypeToken<List<FunctionPrivilege>>(){}.getType());
			}		
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return list;
	}
	
	@Override
	public Collection<Role> findGrantedRoles(Session session, User user) {
		//OBJECT RETURNED
		Collection<Role> roles = new ArrayList<Role>();
		
		try {			
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET","api/user/"+user.getID()+"/granted_role",null,null);

			if(response != null) {				
				ArrayList<Map<String, Object>> result = gson.fromJson(response, new TypeToken<ArrayList<Map<String, Object>>>(){}.getType());
				for(Map<String, Object> map:result) {
					Role role = new Role();
		    		role.setCreateTS((String)map.get("createTS"));
		    		role.setDesc((String)map.get("desc"));
		    		role.setID((String)map.get("id"));
		    		role.setName((String)map.get("name"));
					roles.add(role);
				}
			}	
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return roles;
	}

	@Override
	public List<FunctionPrivilege> findCurrentUserPrivilege(Session session) {
		//OBJECT RETURNED
		List<FunctionPrivilege> list = new ArrayList<FunctionPrivilege>();
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET","api/user/currentUserPrivilege",null,null);
			
			if(response != null) {
				list =gson.fromJson(response, new TypeToken<List<FunctionPrivilege>>(){}.getType());
			}		
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return list;
	}

	@Override
	public void updatePermissionByRole(Session session, Role role, Collection<FunctionPrivilege> menus) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"PUT","api/role/"+role.getID().trim()+"/permission",null,gson.toJson(menus));
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
	}

	@Override
	public List<FunctionPrivilege> findRolePrivilege(Session session, String roleName) {
		//OBJECT RETURNED
		List<FunctionPrivilege> list = new ArrayList<FunctionPrivilege>();
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>(); 
			params.put("roleName", roleName);
			String response = Util.sendRequest(session,"GET","api/role/privilege",params,null);
			
			if(response != null) {
				list =gson.fromJson(response, new TypeToken<List<FunctionPrivilege>>(){}.getType());
			}		
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return list;
	}
	
	@Override
	public Role findRoleByID(Session session, String roleID) {
		//OBJECT RETURNED
		Role role = null;
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET","api/role/"+roleID,null,null);
			
			if(response != null) {				
				Map<String, Object> map = gson.fromJson(response, new TypeToken<Map<String, Object>>(){}.getType());
	    		role = new Role();
	    		role.setCreateTS((String)map.get("createTS"));
	    		role.setDesc((String)map.get("desc"));
	    		role.setID((String)map.get("id"));
	    		role.setName((String)map.get("name"));
			}
			
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return role;
	}
	@Override
	public Collection<User> findAllUser(Session session) {
		return findAllUsers(session);
	}
	@Override
	public Map<EPrivilege, Boolean> findCurrentUserPrivilegeMap(Session session) {
		//OBJECT RETURNED
		Map<EPrivilege, Boolean> map = new HashMap<EPrivilege, Boolean>();
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET","api/user/currentUserPrivilegeMap",null,null);
			
			if(response != null) {
				map =gson.fromJson(response, new TypeToken<Map<EPrivilege, Boolean>>(){}.getType());
			}		
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return map;
	}
	


	@Override
	public Collection<Role> findRoles(Session session, User user) {
		//OBJECT RETURNED
		Collection<Role> roles = new ArrayList<Role>();
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>(); 
			params.put("userID", user.getID());
			String response = Util.sendRequest(session,"GET","api/role",params,null);
			
			if(response != null){
				ArrayList<Map<String, Object>> list = gson.fromJson(response, new TypeToken<ArrayList<Map<String, Object>>>(){}.getType());
				for(Map<String, Object> map:list) {
					Role role = new Role();
		    		role.setCreateTS((String)map.get("createTS"));
		    		role.setDesc((String)map.get("desc"));
		    		role.setID((String)map.get("id"));
		    		role.setName((String)map.get("name"));
					roles.add(role);
				}
			}
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return roles;
	}
	@Override
	public Session createSession(String userID,String password,ELicense licenseType, String sn){
		//OBJECT RETURNED
		Session session = null;
		
		try {
			//CREATE SENDING OBJECT
			Map<String, Object> map = new HashMap<String, Object>();
			map.put("userID", userID);
			map.put("password", password);
			map.put("licenseType", licenseType);
			map.put("sn", sn);
			
			/**
			 * SEND REQUEST AND GET RESPONSE
			 * @param session
			 * @param method
			 * @param url
			 * @param params
			 * @param payload
			 */
			
			String response = Util.sendRequest(null,"POST","common/session",null,gson.toJson(map));
			
			if(response != null) {
				session = gson.fromJson(response, Session.class);
			}
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return session;
	}

	@Override
	public Session createSession(String account, String password, ELicense licenseType, String softwareSn,
			String licenseKey, String hardwareSn) {
		//OBJECT RETURNED
		Session session = null;
		
		try {
			//CREATE SENDING OBJECT
			Map<String, Object> map = new HashMap<String, Object>();
			map.put("userID", account);
			map.put("password", password);
			map.put("licenseType", licenseType);
			map.put("sn", softwareSn);
			map.put("licenseKey", licenseKey);
			map.put("hardwareSn", hardwareSn);
			
			Map<String,String> params = new HashMap<String,String>(); 
			params.put("licenseCheck", null);
			
			String response = Util.sendRequest(null,"POST","common/session",params,gson.toJson(map));
			
			if(response != null) {
				session = gson.fromJson(response, Session.class);
			}
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return session;
	}
	@Override
	public Session findSessionByID(String sessionID) {
		//OBJECT RETURNED
		Session session = null;
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(null,"GET","common/session/"+sessionID,null,null);
			
			if(response != null)
				session = gson.fromJson(response, Session.class);
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return session;
	}

	@Override
	public void releaseSession(Session session) {
		//OBJECT RETURNED

		try {		
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(null,"DELETE","common/session/"+session.getId(),null,null);	
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
	}

	@Override
	public Collection<User> findUsersByGrantedDataGroup(Session session, String dataGroup) {
		//OBJECT RETURNED
		Collection<User> users = new ArrayList<User>();
		
		try {			
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>();
			params.put("dataGroup", dataGroup);
			String response = Util.sendRequest(session,"GET","api/user",params,null);
		
			if(response != null) {
				ArrayList<Map<String, Object>> result = gson.fromJson(response, new TypeToken<ArrayList<Map<String, Object>>>(){}.getType());
				
				for(Map<String, Object> map:result) {
					User user = new User();
					user.setAccount((String)map.get("account"));
					user.setCreateTS((String)map.get("createTS"));
					user.setDefaultDataRole((String)map.get("defaultDataRole"));
					user.setEmail((String)map.get("email"));
					user.setEnabled((boolean)map.get("enabled"));
					ArrayList<String> grantedDataRolesList =(ArrayList<String>) map.get("grantedDataRoles"); 
					user.setGrantedDataRoles(new HashSet<String>(grantedDataRolesList));
					user.setID((String)map.get("id"));
					user.setLanguage((String)map.get("language"));
					user.setName((String)map.get("name"));
					user.setEncryption((String)map.get("encryption"));
					user.setUserName((String)map.get("userName"));
					users.add(user);
				}
			}	
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return users;
	}
	
	@Override
	public void refresh() {

		try {		
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(null,"POST","common/refresh",null,null);

		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
	}
	@Override
	public void grant(Session session, Role role, EPrivilege privilege) {
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>(); 
			params.put("roleId", role.getID());
			params.put("privilege", privilege.toString());
			String response = Util.sendRequest(session,"POST","api/relation",params,null);

		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
	}

	@Override
	public void grant(Session session, User user, Role role) {
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>(); 
			params.put("userId", user.getID());
			params.put("roleId", role.getID());
			String response = Util.sendRequest(session,"POST","api/relation",params,null);

		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
	}
	
	@Override
	public void revoke(Session session, User user, Role role) {
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>(); 
			params.put("userId", user.getID());
			params.put("roleId", role.getID());
			String response = Util.sendRequest(session,"DELETE","api/relation",params,null);

		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
	}

	@Override
	public void revoke(Session session, Role role, EPrivilege privilege) {
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>(); 
			params.put("roleId", role.getID());
			params.put("privilege", privilege.toString());
			String response = Util.sendRequest(session,"DELETE","api/relation",params,null);

		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
	}
	
	@Override
	public DataObject findDataObjectByID(Session session, String objectID) {
		//OBJECT RETURNED
		DataObject obj = null;
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET","api/dataObject/"+objectID,null,null);
			
			if(response != null)
				obj = gson.fromJson(response, DataObject.class);
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return obj;
	}

	@Override
	public void createDataObject(Session session, DataObject obj) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"POST","api/dataObject",null,gson.toJson(obj));
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
	}

	@Override
	public void updateDataObject(Session session, DataObject obj) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"PUT","api/dataObject/"+obj.getId(),null,gson.toJson(obj));
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
	}

	@Override
	public void deleteDataObject(Session session, String objectID) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"DELETE","api/dataObject/"+objectID.trim(),null,null);
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
	}

	@Override
	public Collection<String> findAllDataGroup(Session session) {
		//OBJECT RETURNED
		List<String> ids = null;
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET","api/dataObject/dataGroup",null,null);
			
			if(response != null)
				ids = gson.fromJson(response, new TypeToken<List<String>>(){}.getType());
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return ids;
	}
	@Override
	public boolean hasWritePermission(Session session, String objectId) {
		//OBJECT RETURNED
		Boolean bPermission = null;
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET","api/dataObject/"+objectId+"/writePermission",null,null);
			
			if(response != null)
				bPermission = gson.fromJson(response, Boolean.class);
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return bPermission;
	}

	@Override
	public void transferUserGrantedObjects(Session session, String sourceUserAccount, String destUserAccount) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>(); 
			params.put("transferSourceAccount", sourceUserAccount);
			params.put("transferDestAccount", destUserAccount);
			String response = Util.sendRequest(session,"PATCH","api/dataObject",params,null);
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
	}

	@Override
	public void transferGroupGrantedObjects(Session session, String sourceGroup, String destGroup) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>(); 
			params.put("transferSourceGroup", sourceGroup);
			params.put("transferDestGroup", destGroup);
			String response = Util.sendRequest(session,"PATCH","api/dataObject",params,null);
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
	}

	@Override
	public boolean isStorageWarning() {
		//OBJECT RETURNED
		boolean bStorageWarning = false;
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(null,"GET","common/storageWarning",null,null);
			
			if(response != null) {
				bStorageWarning = gson.fromJson(response, Boolean.class);
			}			
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return bStorageWarning;
	}

	@Override
	public void setServerSettings(Session session,ServerSettings setting) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"PUT","api/serverSettings",null,gson.toJson(setting));
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
	}

	@Override
	public ServerSettings getServerSettings(Session session) {
		//OBJECT RETURNED
		ServerSettings serverSettings = null;
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET","api/serverSettings",null,null);
			
			if(response != null) {
				serverSettings = gson.fromJson(response, ServerSettings.class);
			}			
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		return serverSettings;
	}

	/* not support for web service */
	@Override
	public Collection<String> findGrantedObjects(String type, String account, Set<String> grantedDataRoles, int right) {
		return null;
	}

	@Override
	public Collection<DataObject> findDataObjectByAccount(String account) {
		// TODO Auto-generated method stub
		return null;
	}
}
