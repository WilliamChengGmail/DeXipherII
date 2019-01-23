package tirc.ma.dexipher_adapter;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.lang.reflect.Constructor;
import java.net.URLEncoder;
import java.security.KeyStore;
import java.util.HashMap;
import java.util.Map;

import javax.net.ssl.HandshakeCompletedEvent;
import javax.net.ssl.HandshakeCompletedListener;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;

import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import tirc.authority.Session;
import tirc.ma.dexipher_model.DexipherModelException;
import tirc.ma.dexipher_model.DexipherModelException.Reason;
import tirc.ma.dexipher_model.User;

public class Util {
	private static final Logger logger = LoggerFactory.getLogger( Util.class ) ;
	public static String host = "127.0.0.1";
	//kclient keystore path
	private static String keystoreFilePath = "/cert/kclient.keystore";
	private static String keystroePassworld = "123456";
	//tclient keystore path
	private static String tkeystoreFilePath = "/cert/tclient.keystore";
	private static String tkeystroePassworld = "123456";
	private static int httpReturnStatusCode = 0; 
	
	public static String sendRequest(Session session,String method,String url,Map<String,String> params,String json) throws Exception{
		//handshake
		SSLSocket socket = createConnection();
		//create writer
		PrintWriter out = new PrintWriter(new BufferedWriter(new OutputStreamWriter(socket.getOutputStream())));
		//create reader
		BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
		//send request
		writeRequest(out, session, method, url, params, json); 
		//read response
		String response = readResponse(in);
		
		in.close();
		out.close();
		socket.close();
		
		if (null!=response) {
			int size = response.length();
			if (size>128) size = 128;

			logger.debug("RESPONSE1: {}", response.substring(0,size));
		}
		
		//return response after analyzing
		return processResponse(response, session, method, url, params, json);
	}
	public static Object sendRequestForByteReturn(Session session,String method,String url,Map<String,String> params,String json) throws Exception{
		//handshake
		SSLSocket socket = createConnection();
		//create writer
		PrintWriter out = new PrintWriter(new BufferedWriter(new OutputStreamWriter(socket.getOutputStream())));
		//send request
		writeRequest(out,session, method, url, params, json); 
		//read response
		byte[] byteArray = readByteArray(socket.getInputStream());
		if(byteArray != null && byteArray.length > 0) {
			socket.getInputStream().close();
			out.close();
			socket.close();
			
			return byteArray;
		}
		else {
			BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
			String response = readResponse(in);
			if (null!=response) {
				int size = response.length();
				if (size>128) size = 128;
				logger.debug("RESPONSE: {}", response.substring(0,size));
			}
			
			in.close();
			out.close();
			socket.close();
			
			return processResponse(response, session, method, url, params, json);
		}
	}
	
	private static SSLSocket createConnection() throws Exception{
		KeyStore ks = KeyStore.getInstance("JKS");				
		ks.load(Util.class.getResourceAsStream(keystoreFilePath), keystroePassworld.toCharArray());

		KeyStore tks = KeyStore.getInstance("JKS");
		tks.load(Util.class.getResourceAsStream(tkeystoreFilePath), tkeystroePassworld.toCharArray());		

		KeyManagerFactory kmf = KeyManagerFactory.getInstance("SunX509");
		kmf.init(ks, keystroePassworld.toCharArray());

		TrustManagerFactory tmf = TrustManagerFactory.getInstance("SunX509"); 
		tmf.init(tks);

		SSLContext sc = SSLContext.getInstance("TLS"); 
		TrustManager[] trustManagers = tmf.getTrustManagers(); 
		sc.init(kmf.getKeyManagers(), trustManagers, null); 
		
		SSLSocket socket = null;
		int retryCount = 1;
		boolean bContinueRun = true;
		while(bContinueRun) {
			try {			
				SSLSocketFactory ssf = sc.getSocketFactory(); 
				socket = (SSLSocket) ssf.createSocket(host, 443);
				socket.addHandshakeCompletedListener(new HandshakeCompletedListener() {
					@Override
					public void handshakeCompleted(HandshakeCompletedEvent event) {
						//TODO
					}
				});
				socket.startHandshake();
				bContinueRun = false;
			}catch(java.net.ConnectException e){
				logger.error("Failed to sendRequest - retry count:"+retryCount,e);
				if(++retryCount > 5) {
					throw new DexipherModelException(Reason.CONNECTION_ERROR,e.getMessage());
				}
			}
		}
		return socket;
	}
	private static void writeRequest(PrintWriter out ,Session session,String method,String url,Map<String,String> params,String json) 
			throws Exception {

		StringBuffer sb = new StringBuffer();
		String fullUrl = null;
		String httpUrl = null;
		
		if(params!=null) {			
			for(String key:params.keySet()) {
				if(params.get(key) != null)
					sb.append("&"+key+"="+URLEncoder.encode(params.get(key), "UTF-8"));
				else
					sb.append("&"+key+"=null");
			}
		} 
		if(session == null)
			fullUrl = url.trim()+"?session=null"+sb.toString();
		else
			fullUrl = url.trim()+"?session="+session.getId()+sb.toString();

		if(method == "POST" || (method == "PUT" || method == "PATCH") ){
			httpUrl = method + " /dexipher-server/" + fullUrl + " HTTP/1.0";
			//log send request
			logger.debug(httpUrl);
			if (null!=json) {
				int size = json.length();
				if (size>128) size = 128; 
				logger.debug("REQUEST BODY: {}", json.substring(0,size));
			}
			
			out.println(httpUrl);
			out.println("Content-Type: application/json;charset=utf-8");
			if(json != null)
				out.println("Content-Length: " + json.getBytes().length); //fix #361: fix utf-8 string length issue
			out.println("");
			if(json != null)
				out.println(json);
			out.println("\r\n");
			out.flush();
		}else{
			httpUrl = method +" /dexipher-server/" + fullUrl + " HTTP/1.0";
			//log send request
			logger.debug(httpUrl);
			
			out.println(httpUrl);
			out.println("");
			out.flush();
		}
		/*
		 * Make sure there were no surprises
		 */
		if (out.checkError())
			logger.error("SSLSocketClient:  java.io.PrintWriter error");
	}
	private static String readResponse(BufferedReader in) throws Exception {
		
		StringBuffer response = new StringBuffer();
		String inputLine;
		boolean bCapture = false;
		while ((inputLine = in.readLine()) != null){
			if(bCapture && !inputLine.equals(""))
				response.append(inputLine);
			
			if(inputLine.startsWith("HTTP/1.")) {
				httpReturnStatusCode = Integer.valueOf(inputLine.substring(9, 12));
			}
			if(inputLine.endsWith("Connection: close"))
				bCapture = true;
		}
		return response.toString();
	}
	private static byte[] readByteArray(InputStream is) throws Exception{
		byte[] bytes = IOUtils.toByteArray(is);
		//header
		byte[] headerBytes = new byte[400];
		if(bytes.length <= headerBytes.length)
			headerBytes = new byte[bytes.length];

		for(int i=0;i<headerBytes.length;i++) {
			headerBytes[i] = bytes[i];
		}
		String header = new String(headerBytes);
		if(header.contains("image/jpeg") || header.contains("application/zip") || header.contains("application/octet-stream")){
			int beginIdx = header.indexOf("Content-Length");
			String number = header.substring(beginIdx+16, header.indexOf("Date")-2);
			int newBytesLength = Integer.parseInt(number);
			byte[] newBytes = new byte[newBytesLength];
			for(int i=0;i<newBytes.length;i++) {
				newBytes[i] = bytes[i+(bytes.length-newBytesLength)];
			}
			return newBytes;
		}
		return null;
	}
	private static String processResponse(String response,Session session,String method,String url,Map<String,String> params,String json) 
			throws Exception {
		//ANALYSIS RESPONSE
		if(httpReturnStatusCode >= 400 && response.contains("errorCode") && response.contains("errorMsg") ) {
			Map<String, Object> map = new Gson().fromJson(response, new TypeToken<Map<String, Object>>(){}.getType());		
			
			//Session not found caused by session expired, try creating new session to replace old
			if(map.get("errorMsg")!=null && ((String)map.get("errorMsg")).equals("session not found")) {
				logger.debug("Session not found");
				//create new session
				
				Map<String, Object> sessionMap = new HashMap<String, Object>();
				sessionMap.put("userID", session.getAccount());
				sessionMap.put("password", new User().decodePassword(session.getPassword()));
				sessionMap.put("licenseType", session.getLicense());
				sessionMap.put("sn", session.getSn());
				
				logger.debug("Create new session");
				String sessionResponse = sendRequest(null,"POST","common/session",null,new Gson().toJson(sessionMap));
				
				if( sessionResponse != null) {
					logger.debug("Create new session success, replace old session to new session");
					Session newSession = new Gson().fromJson(sessionResponse, Session.class);
					session.setId(newSession.getId());
					logger.debug("Resend request");
					return sendRequest(session,method,url,params,json);
				}else {
					logger.debug("Create new session fail");
					throw new DexipherModelException(Reason.SESSION_ERROR,"Create new session fail");
				}
			}
			//HANDLE EXCEPTION
			else if(map.get("errorCode") != null){
				logger.error("errorCode:"+map.get("errorCode")+", "+map.get("errorMsg"));
				handleException(map);
			}
			else if(map.get("errorMsg") != null) {
				logger.debug("errorMsg:"+map.get("errorMsg"));
			}
			
			return null;
		}
		else if(httpReturnStatusCode >= 400 && response.contains("status") && response.contains("error") && response.contains("message")) {
			Map<String, Object> map = new Gson().fromJson(response, new TypeToken<Map<String, Object>>(){}.getType());	
			throw new DexipherModelException(Reason.SERVER_ERROR,
					String.valueOf((Double)map.get("status")),
					(String)map.get("error"),
					(String)map.get("message"));
		}
		else if(httpReturnStatusCode >= 300 || httpReturnStatusCode == 0) {
			throw new DexipherModelException(Reason.SERVER_ERROR,"-","-","statusCode="+httpReturnStatusCode);
		}
		else
			return response ;
			
	}
	private static void handleException(Map<String, Object> map) throws Exception{	
		
		Exception exception = null;
		try {
			String errorCode = (String)map.get("errorCode");
			
			if(errorCode.contains("DexipherModelException")) {
				Reason reason = Reason.valueOf((String)map.get("reason"));
				String[] str =  new Gson().fromJson((String)map.get("params"), new TypeToken<String[]>(){}.getType());
				exception = new DexipherModelException(reason,str);
			}
			else if(errorCode.contains("DuplicateKeyException") || errorCode.contains("DuplicateException")) {
				exception = new DexipherModelException(Reason.DUPLICATE_ERROR);
			}
			else if(errorCode.contains("org.springframework.dao") || errorCode.contains("org.springframework.jdbc")) {
				exception = new DexipherModelException(Reason.DATABASE_ERROR,(String)map.get("errorCode"),(String)map.get("errorMsg"));
			}
			else {
				String msg = (String)map.get("errorMsg");
				Class<?> clazz = Class.forName((String)map.get("errorCode"));
				Constructor<?> ctor = clazz.getConstructor(String.class);
				exception = (Exception)ctor.newInstance(msg==null?"":msg);
			}
		} catch (Exception e) {
			logger.debug("Convert server exception object to client exception failed.");
			e.printStackTrace();			
		}
		if(exception != null) {
			if(exception instanceof DexipherModelException) {
				logger.debug("[DexipherModelException] reason:{},params:{}",((DexipherModelException)exception).getReason(),
						new Gson().toJson(((DexipherModelException)exception).getParams()));
			}
			throw exception;
		}
	}
	
	//#391: 不合法的檔案字元，導致檔案路徑錯誤
	public static String normalizeFilename(String filename) {
		return filename.replaceAll("[\\\\/:*?\"<>|]", "_");
	}
}
