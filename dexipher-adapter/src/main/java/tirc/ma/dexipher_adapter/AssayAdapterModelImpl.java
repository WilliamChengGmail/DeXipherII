package tirc.ma.dexipher_adapter;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import javax.annotation.Resource;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import tirc.authority.Session;
import tirc.ma.dexipher_model.Assay;
import tirc.ma.dexipher_model.AssayAbstract;
import tirc.ma.dexipher_model.AssayModel;
import tirc.ma.dexipher_model.AssaySample;
import tirc.ma.dexipher_model.Bead;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.EAssayStatus;
import tirc.ma.dexipher_model.EAssayWellStatus;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.KitEncAnalysis;
import tirc.ma.dexipher_model.KitEncCandidate;
import tirc.ma.dexipher_model.KitEncMappingSummary;
import tirc.ma.dexipher_model.RawAssay;
import tirc.ma.dexipher_model.RawAssayModel;
import tirc.ma.dexipher_model.RawAssayWell;
import tirc.ma.dexipher_model.TransferProcess;
import tirc.ma.dexipher_model.TransferProcess.EProcessStatus;
import tirc.ma.dexipher_model.ZipModel;
import tirc.tool.rdbasst.ObjectConverter;
//@Component
public class AssayAdapterModelImpl implements AssayModel{
	private static Logger logger = LoggerFactory.getLogger( AssayAdapterModelImpl.class ) ;
	private Gson gson = new Gson(); 
	private TransferProcess process;
	private boolean bAbort = false;
	@Resource RawAssayModel rawAssayModel;
	
	@Override
	public void createAssay(Session session, Assay assay) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"POST","api/assay",null,gson.toJson(assay));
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
	public Assay findAssayByID(Session session, String assayID) {
		//OBJECT RETURNED
		Assay assay = null;
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"GET","api/assay/"+assayID.trim(),null,null);
			
			if(response != null) {
				assay = gson.fromJson(response, Assay.class);
			}			
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return assay;
	}

	@Override
	public List<AssayAbstract> findAssayAbstract(Session session, String assayName, LocalDate begin, LocalDate end,
			EAnalyzerType type, String owner, String dataGroup, String keyword, String assayId) {
		//OBJECT RETURNED
		List<AssayAbstract> list = null;
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>(); 
			params.put("assayName", assayName);
			params.put("begin", ObjectConverter.convert(begin, String.class));
			params.put("end", ObjectConverter.convert(end, String.class));
			params.put("type", type==null?null:type.toString());
			params.put("owner", owner);
			params.put("dataGroup", dataGroup);
			params.put("keyword", keyword);
			params.put("assayId", assayId);
			
			String response = Util.sendRequest(session,"GET","api/assay/assayAbstract",params,null);
			
			if(response != null) {
				list =  gson.fromJson(response, new TypeToken<List<AssayAbstract>>(){}.getType());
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
	public Assay findAssayResult(Session session, String assayId, int radius, int validBeadCount) {
		//OBJECT RETURNED
		Assay assay = null;
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>(); 
			params.put("radius", String.valueOf(radius));
			params.put("validBeadCount", String.valueOf(validBeadCount));
			
			String response = Util.sendRequest(session,"GET","api/assay/"+assayId.trim()+"/assayResult"
					,params,null);
			
			if(response != null) {
				assay =  gson.fromJson(response,Assay.class);
			}			
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return assay;
	}

	@Override
	public void deleteAssayById(Session session, String assayId) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"DELETE","api/assay/"+assayId.trim(),null,null);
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
	public void deleteAssayByRawAssayId(Session session, String rawAssayId) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>(); 
			params.put("rawAssayId", rawAssayId.trim());
			String response = Util.sendRequest(session,"DELETE","api/assay",params,null);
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
	public void updateAssayWell(Session session, String assayID, int wellIdx, String desc, Collection<Bead> beads,
			EAssayWellStatus status, ERecognitionVersion version) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>(); 
			params.put("wellStatus", status.toString());
			params.put("version", version.toString());
			
			Map<String, String> payload = new HashMap<String, String>();
			payload.put("description", desc);
			payload.put("bead", gson.toJson(beads));
			
			String response = Util.sendRequest(session,
					"PUT","api/assay/"+assayID.trim()+"/well/"+wellIdx +"/bead",params,gson.toJson(payload));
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
	public void updateAssayInfo(Session session, RawAssay rawAssay) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"PUT","api/rawAssay/"+rawAssay.getId(),null,gson.toJson(rawAssay));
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
	public Collection<String> findExistingCategories(Session session) {
		//OBJECT RETURNED
		Collection<String> collection = null;
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			
			String response = Util.sendRequest(session,"GET","api/assay/existingCategory",null,null);
			
			if(response != null) {
				collection =  gson.fromJson(response, new TypeToken<Collection<String>>(){}.getType());
			}			
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return collection;
	}

	@Override
	public void updateAssayStatus(Session session, String assayId, EAssayStatus status) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"PUT","api/assay/"+assayId +"/status",null,gson.toJson(status));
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
	public void updateAssaySample(Session session,String assayId, AssaySample assaySample) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			String response = Util.sendRequest(session,"PUT","api/assay/"+assaySample.getAssayId()+"/assaySample/"+assaySample.getId(),
					null,gson.toJson(assaySample));
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
	}
	private void writeFile(InputStream is, File file) throws IOException {
	    OutputStream outStream = new FileOutputStream(file);
		byte[] buffer = new byte[is.available()];
	    is.read(buffer);
	    outStream.write(buffer);	
	    outStream.close();
	}
	@Override
	public void exportAssay(Session session, boolean bExportImage, String folderName, String... assayIds) throws Exception {
		String exportPath = folderName + File.separator + UUID.randomUUID().toString();
		File exportFolder = new File(exportPath);
		process = new TransferProcess();
		
		try {
			process.setStatus(EProcessStatus.TRANSFER);
			
			//create export folder
			exportFolder.mkdirs();
			
			//Get data
			InputStream is = exportAssayData(session, assayIds);
			File file = new File(exportFolder.getCanonicalPath()+File.separator+"data.zip");
			
			writeFile(is,file);
			is.close();
			
			//Get image
			if(bExportImage) {
				Assay assay = findAssayByID(session, assayIds[0]);
				List<RawAssayWell> list = rawAssayModel.findAllRawAssayWells(session, assay.getRawAssayId());
				process.setTotalWell(list.size());
				int count = 0;
				bAbort = false;
				for(RawAssayWell well:list) {	
					if(bAbort)
						throw new RuntimeException("Abort process !");
					String wellStr = null;
					int idx = well.getWellIdx();
					if(idx < 10) wellStr = "00"+idx;
					else if(idx < 100) wellStr = "0"+idx;
					
				    file = new File(exportFolder.getCanonicalPath()+File.separator+wellStr+".zip");
				    is = exportAssayImage(session,assay.getRawAssayId(),well.getWellIdx());
				    if(is != null) {    	
				    	writeFile(is,file);
				    	is.close();
				    }
				    process.setFinishWell(++count);
				}
			}
			//compression file
			process.setStatus(EProcessStatus.READY_FINISH);
			LocalDateTime now = LocalDateTime.now();
		    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
		    String formatDateTime = now.format(formatter);
		    String assayName = findAssayByID(session, assayIds[0]).getRawAssay().getAssayName();
		    assayName = Util.normalizeFilename(assayName); //#391: 濾除不合法的檔案字元
			String zipName = folderName+File.separator+assayName+"_"+formatDateTime+".zip";
			ZipModel.zip(exportPath,zipName,ZipModel.PASSWORD);
			//delete export folder
			deleteFolder(exportPath);
			process.setStatus(EProcessStatus.FINISH);
		}catch (Exception e) {
			//delete import folder when exception happen
			deleteFolder(exportPath);
			process.setStatus(EProcessStatus.ABORT);
			throw e;
		}
	}

	@Override
	public InputStream exportAssayData(Session session, String... assayIds) {
		//OBJECT RETURNED
		InputStream is = null;
		try {	
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>();
			params.put("export", null);
			String response = Util.sendRequest(session,"POST","api/assay",params,gson.toJson(assayIds));
			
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
	public InputStream exportAssayImage(Session session, String rawAssayId, int wellIdx) {
		//OBJECT RETURNED
		InputStream is = null;
		try {	
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>();
			params.put("export", null);
			Object response = Util.sendRequestForByteReturn(session,"GET",
					"api/rawAssay/"+rawAssayId.trim()+"/well/"+wellIdx+"/image",
					params,null);
			
			if(response != null) {
				if(!(response instanceof String)) {
					byte[] imageByte = (byte[])response;
					is = new ByteArrayInputStream(imageByte);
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
		
		return is;
	}
	@Override
	public void importAssay(Session session, String fileName) throws Exception {
		File file = new File(fileName);
		String importPath = file.getParent() + File.separator +  UUID.randomUUID().toString();
		File importFolder = new File(importPath);
		process = new TransferProcess();
		
		try {
			process.setStatus(EProcessStatus.TRANSFER);
			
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
			String rawAssayId = importAssayData(session,new FileInputStream(importFile));
			System.out.println("rawAssayId:"+rawAssayId);
			//import assay image
			if(rawAssayId == null)
				throw new RuntimeException("Import assay data fail.");
			
			List<RawAssayWell> list = rawAssayModel.findAllRawAssayWells(session, rawAssayId);
			process.setTotalWell(list.size());
			int count = 0;
			bAbort = false;
			for(RawAssayWell well : list) {
				if(bAbort)
					throw new RuntimeException("Abort process !");
				
				int wellIdx = well.getWellIdx();
				String wellStr = null;
				if(wellIdx < 10) wellStr = "00"+wellIdx;
				else if(wellIdx < 100) wellStr = "0"+wellIdx;
				File importImage = new File(importPath+File.separator+wellStr+".zip");
				
				if(importImage.exists()) { //No exist maybe the well scan fail or error happen when scan.
					InputStream imageInputStream = new FileInputStream(importImage);
					importAssayImage(session,imageInputStream,rawAssayId,wellIdx);
					imageInputStream.close();
				}
				process.setFinishWell(++count);
			}
			//delete import folder
			process.setStatus(EProcessStatus.READY_FINISH);
			deleteFolder(importPath);
			process.setStatus(EProcessStatus.FINISH);
		}catch (Exception e) {
			//delete import folder when exception happen
			deleteFolder(importPath);
			process.setStatus(EProcessStatus.ABORT);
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
	public String importAssayData(Session session, InputStream inputStream) {
		//OBJECT RETURNED
		String rawAssayId = null;
		try {
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>();
			params.put("import", null);
			byte[] bytes = IOUtils.toByteArray(inputStream);
			inputStream.close();
			String response = Util.sendRequest(session,"POST","api/assay",params,Base64.encodeBase64String(bytes));
			
			if(response != null) {
				rawAssayId = response;
			}
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		return rawAssayId;
	}

	@Override
	public void importAssayImage(Session session, InputStream inputStream, String rawAssayId, int wellIdx) {
		//OBJECT RETURNED

		try {
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>();
			params.put("import", null);
			byte[] bytes = IOUtils.toByteArray(inputStream);
			String response = Util.sendRequest(session,"POST","api/rawAssay/"+rawAssayId.trim()+"/well/"+wellIdx+"/image",
					params,Base64.encodeBase64String(bytes));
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
	public TransferProcess getTransferProcess() {
		return process;
	}
	@Override
	public void abortProcess() {
		bAbort = true;
	}

	@Override
	public void createKitAssay(Session session, String assayId, EAnalyzerType type,
			Map<Integer, KitEncCandidate> kitEncCandidateMap) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>();
			params.put("assayId", assayId);
			params.put("type", type.toString());
			String response = Util.sendRequest(session,"POST","api/assay",params,gson.toJson(kitEncCandidateMap));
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
	public Set<String> findAllCancerTypes(Session session) {
		//OBJECT RETURNED
		Set<String> set = null;
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			
			String response = Util.sendRequest(session,"GET","api/assay/cancerType",null,null);
			
			if(response != null) {
				set =  gson.fromJson(response, new TypeToken<Set<String>>(){}.getType());
			}			
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return set;
	}

	@Override
	public void deleteTempAssay(Session session, String rawAssayId) {
		//OBJECT RETURNED
		
		try {
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>(); 
			params.put("rawAssayId", rawAssayId.trim());
			params.put("temp", null);
			String response = Util.sendRequest(session,"DELETE","api/assay",params,null);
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
	public KitEncMappingSummary submitKitAssay(Session session, String assayId, EAnalyzerType type) {
		//OBJECT RETURNED
		KitEncMappingSummary summary = null;
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>();
			params.put("type", type.toString());
			String response = Util.sendRequest(session,"GET","api/assay/"+assayId.trim()+"/kitEncMappingSummary",params,null);
			
			if(response != null) {
				summary =  gson.fromJson(response, KitEncMappingSummary.class);
			}			
		} 
		catch(RuntimeException e) {
			throw e;
		} 
		catch (Exception e1) {
			e1.printStackTrace();
			logger.error(e1.getMessage(),e1);
		}
		
		return summary;
	}
	@Override
	public List<KitEncAnalysis> analyzeKitAssay(Session session, Map<Integer, KitEncCandidate> candidateMap, EAnalyzerType type,
			boolean bAutoMapping) {	

		//OBJECT RETURNED
		List<KitEncAnalysis> list = null;
		
		try {		
			//SEND POST REQUEST AND GET RESPONSE
			Map<String,String> params = new HashMap<String,String>();
			params.put("type", type.toString());
			params.put("autoMapping", String.valueOf(bAutoMapping));
			String response = Util.sendRequest(session, "POST","api/assay/kitEncAnalysis",params,gson.toJson(candidateMap));
			
			if(response != null) {
				list =  gson.fromJson(response, new TypeToken<List<KitEncAnalysis>>(){}.getType());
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
}
