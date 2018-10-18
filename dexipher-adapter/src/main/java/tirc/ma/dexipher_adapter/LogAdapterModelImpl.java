package tirc.ma.dexipher_adapter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import tirc.authority.Session;
import tirc.ma.dexipher_model.EAction;
import tirc.ma.dexipher_model.ELogType;
import tirc.ma.dexipher_model.Log;
import tirc.ma.dexipher_model.LogModel;
import tirc.ma.dexipher_model.Nickname;
import tirc.ma.dexipher_model.ServerInfo;
import tirc.tool.rdbasst.ObjectConverter;

public class LogAdapterModelImpl implements LogModel {
	private static Logger logger = LoggerFactory.getLogger( LogAdapterModelImpl.class ) ;
	private Gson gson = new Gson(); 
	
	@Override
	public void create(Log log) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(null,"POST","api/log",null,gson.toJson(log));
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
	public Log findByID(Session session, String logId) {
		//OBJECT RETURNED
		Log log = null;
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET","api/log/"+logId.trim(),null,null);
			
			if(response != null) {
				log = gson.fromJson(response, Log.class);
			}			
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return log;
	}

	@Override
	public void delete(Session session, String id) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"DELETE","api/log/"+id.trim(),null,null);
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
	public List<Log> findByFilter(Session session, String instrumentSn,String dexipherSn, ELogType logType,String packageName,
			String sourceType,EAction action,String detail,String account,LocalDate begin, LocalDate end,String nickname,String sourceId) {
		//OBJECT RETURNED
		List<Log> logs = new ArrayList<Log>();
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>(); 
			params.put("instrumentSn", instrumentSn);
			params.put("dexipherSn", dexipherSn);
			params.put("logType", logType==null?null:logType.toString());
			params.put("packageName", packageName);
			params.put("sourceType", sourceType);
			params.put("action", action==null?null:action.toString());
			params.put("detail", detail);
			params.put("account", account);
			params.put("begin", begin==null?null:ObjectConverter.convert(begin, String.class));
			params.put("end", end==null?null:ObjectConverter.convert(end, String.class));
			params.put("nickname", nickname);
			params.put("sourceId", sourceId);
			
			String response = Util.sendRequest(session,"GET","api/log",params,null);
			
			if(response != null) {
				logs = gson.fromJson(response, new TypeToken<List<Log>>(){}.getType());
			}			
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return logs;
	}

	@Override
	public List<Log> findAll(Session session) {
		//OBJECT RETURNED
		List<Log> logs = new ArrayList<Log>();
		
		try {
			//SEND POST REQUEST AND GET RESPONSE	
			String response = Util.sendRequest(session,"GET","api/log",null,null);
			
			if(response != null) {
				logs = gson.fromJson(response, new TypeToken<List<Log>>(){}.getType());
			}			
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return logs;
	}


	@Override
	public void setNickname(Session session, Nickname nickname) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"POST","api/nickname",null,gson.toJson(nickname));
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
	public String getNickname(Session session, String dexipherSn) {
		String nickname = null; 
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET","api/nickname/"+dexipherSn.trim(),null,null);
			
			if(response != null) {
				nickname = gson.fromJson(response, String.class);
			}	
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return nickname;
	}

	@Override
	public List<String> findAllInstrumentSn(Session session) {
		//OBJECT RETURNED
		List<String> ids = null;
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET","api/log/instrumentSn",null,null);
			
			if(response != null) {
				ids = gson.fromJson(response, new TypeToken<List<String>>(){}.getType());
			}			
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
	public List<String> findAllDexipherSn(Session session) {
		//OBJECT RETURNED
		List<String> ids = null;
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET","api/log/dexipherSn",null,null);
			
			if(response != null) {
				ids = gson.fromJson(response, new TypeToken<List<String>>(){}.getType());
			}			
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
	public ServerInfo getServerInfo() {
		//OBJECT RETURNED
		ServerInfo info = null;
		
		try {
			//SEND POST REQUEST AND GET RESPONSE	
			String response = Util.sendRequest(null,"GET","common/serverInfo",null,null);
			
			if(response != null) {
				info = gson.fromJson(response, ServerInfo.class);
			}			
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return info;
	}
	/*
	 Not Support
	 */

	@Override
	public void create(Session session, String instrumentSn, EAction action, Class<?> sourceType, String sourceId,
			String object, String note) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void createError(Session session, Exception exception) {
		// TODO Auto-generated method stub
		
	}

}
