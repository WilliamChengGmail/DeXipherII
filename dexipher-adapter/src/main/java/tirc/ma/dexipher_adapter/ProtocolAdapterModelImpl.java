package tirc.ma.dexipher_adapter;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import net.lingala.zip4j.exception.ZipException;
import tirc.authority.Session;
import tirc.ma.dexipher_model.EProtocolType;
import tirc.ma.dexipher_model.Panel;
import tirc.ma.dexipher_model.Protocol;
import tirc.ma.dexipher_model.ProtocolAbstract;
import tirc.ma.dexipher_model.ProtocolModel;
import tirc.ma.dexipher_model.RawAssayWell;
import tirc.ma.dexipher_model.ZipModel;
import tirc.tool.rdbasst.ObjectConverter;
//@Component
public class ProtocolAdapterModelImpl implements ProtocolModel{
	private static Logger logger = LoggerFactory.getLogger( ProtocolAdapterModelImpl.class ) ;
	private Gson gson = new Gson(); 
	
	@Override
	public void create(Session session, Protocol protocol) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"POST","api/protocol",null,gson.toJson(protocol));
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
	public Protocol findByID(Session session, String protocolID) {
		//OBJECT RETURNED
		Protocol protocol = null;
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET","api/protocol/"+protocolID.trim(),null,null);
			
			if(response != null) {
				protocol = gson.fromJson(response, Protocol.class);
			}			
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return protocol;
	}

	@Override
	public void update(Session session, Protocol protocol) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"PUT",
					"api/protocol/"+protocol.getId(),null,gson.toJson(protocol));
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
	public ProtocolAbstract findAbstractByID(Session session, String id) {
		//OBJECT RETURNED
		ProtocolAbstract pa = null;
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET","api/protocol/" + id.trim() + "/abstract" ,null,null);
			
			if(response != null) {
				pa = gson.fromJson(response, ProtocolAbstract.class);
			}			
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return pa;
	}

	@Override
	public void delete(Session session, String id) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"DELETE","api/protocol/"+id.trim(),null,null);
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
	public List<String> find(Session session, EProtocolType type, String protocolName, String ownerID,
			String dataGroupName, LocalDate begin, LocalDate end) {
		//OBJECT RETURNED
		List<String> ids = new ArrayList<String>();
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>(); 
			params.put("type", type==null?null:type.toString());
			params.put("protocolName", protocolName);
			params.put("ownerID", ownerID);
			params.put("dataGroupName", dataGroupName);
			params.put("begin", begin==null?null:ObjectConverter.convert(begin, String.class));
			params.put("end", end==null?null:ObjectConverter.convert(end, String.class));
			
			String response = Util.sendRequest(session,"GET","api/protocol/id",params,null);
			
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
	public void exportProtocol(Session session, String folderName, String id) throws Exception {
		String exportPath = folderName + File.separator + UUID.randomUUID().toString();
		File exportFolder = new File(exportPath);
		try {
			//create export folder
			exportFolder.mkdirs();
			//Get data 
			InputStream is = exportProtocolData(session, id);
			File file = new File(exportFolder.getCanonicalPath()+File.separator+"data.zip");
			
			//write file
		    OutputStream outStream = new FileOutputStream(file);
			byte[] buffer = new byte[is.available()];
		    is.read(buffer);
		    outStream.write(buffer);	
		    outStream.close();
			is.close();
			//compression file 
		
			LocalDateTime now = LocalDateTime.now();
	        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
	        String formatDateTime = now.format(formatter);
	        String protocolName = findByID(session, id).getProtocolName();
	        protocolName = Util.normalizeFilename(protocolName); //#391: 濾除不合法的檔案字元
			String zipName = folderName+File.separator+protocolName+"_"+formatDateTime+".zip";
			ZipModel.zip(exportPath,zipName,ZipModel.PASSWORD);

			//delete export folder
			deleteFolder(exportPath);
		}catch(Exception e) {
			//delete export folder when exception happen
			deleteFolder(exportPath);
			throw e;
		}
	}
	@Override
	public InputStream exportProtocolData(Session session, String id) {
		//OBJECT RETURNED
		InputStream is = null;
		try {	
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>();
			params.put("export", null);
			String response = Util.sendRequest(session,"GET","api/protocol/"+id,params,null);
			
			if(response != null) {
	    		is = new ByteArrayInputStream(Base64.decodeBase64(response));
			}			
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return is;
	}

	@Override
	public void importProtocol(Session session, String fileName) throws Exception {
		File file = new File(fileName);
		String importPath = file.getParent() + File.separator +  UUID.randomUUID().toString();
		File importFolder = new File(importPath);
		
		try {
			//check exist
			if(!file.exists())
				throw new RuntimeException("File doesn't exist.");
			
			//create export folder
			importFolder.mkdirs();
			
			//unzip file
			ZipModel.unZip(fileName, importPath, ZipModel.PASSWORD);
			
			//import assay data
			File importFile = new File(importPath+File.separator+"data.zip");
			if(!importFile.exists())
				throw new RuntimeException("Import data doesn't exist");
			importProtocolData(session,new FileInputStream(importFile));
			//delete import folder
			deleteFolder(importPath);
		}catch (Exception e) {
			//delete import folder when exception happen
			deleteFolder(importPath);
			throw e;
		}	
	}
	private void deleteFolder(String path) {
		if(new File(path).exists()) {
			try {
				FileUtils.deleteDirectory(new File(path));
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
	@Override
	public void importProtocolData(Session session, InputStream inputStream) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>();
			params.put("import", null);
			byte[] bytes = IOUtils.toByteArray(inputStream);
			inputStream.close();
			String response = Util.sendRequest(session,"POST","api/protocol",params,Base64.encodeBase64String(bytes));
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
	public boolean existsByName(Session session, String protocolName) {
		//OBJECT RETURNED
		boolean bExist = false;
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>(); 
			params.put("name", protocolName.trim());

			String response = Util.sendRequest(session,"GET","api/protocol/existence",params,null);
			
			if(response != null) {
				bExist = gson.fromJson(response, Boolean.class);
			}			
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		return bExist;
	}
	/*
	 Not Support 
	 */
	@Override
	public void refreshStatus() {
		// TODO Auto-generated method stub
		
	}
}
