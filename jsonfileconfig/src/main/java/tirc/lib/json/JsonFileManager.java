package tirc.lib.json;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.NoSuchAlgorithmException;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.CipherOutputStream;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.SecretKeySpec;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import tirc.lib.err.BaseErr;
import tirc.lib.err.BufferWriterCloseFailError;
import tirc.lib.err.FileNotExistError;
import tirc.lib.err.JsonFileReadFailError;
import tirc.lib.err.JsonFileWriteFailError;
import tirc.lib.err.JsonMappingExceptionError;
import tirc.lib.err.JsonNoContentError;
import tirc.lib.err.OutputStreamWriterCloseFailError;
import tirc.lib.err.PrepareCipherFailError;
import tirc.lib.err.ret.Result;

public class JsonFileManager {
	
	private static ObjectMapper objectMapper = new ObjectMapper();
	
	/** 儲存檔案
	 * @param fileName 檔案名稱
	 * @param object Json物件
	 * @return 若有錯誤則回傳
	 */
	public static BaseErr save(String fileName, Object object){
		
		BufferedWriter writer = null;
        try {
        	File settingFile = new File(fileName);

            System.out.println("Save file: " + settingFile.getCanonicalPath());
            writer = new BufferedWriter(new FileWriter(settingFile));
            objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
            objectMapper.writeValue(writer, object);
            
        } catch (Exception e) {
            e.printStackTrace();
            return new JsonFileWriteFailError(e.getClass().getSimpleName());
        } finally {
            try {
                writer.close();
            } catch (Exception e) {
            	return new BufferWriterCloseFailError(e.getClass().getSimpleName());
            }
        }
        
        return null;
		
	}
	
	/** 儲存檔案，自動產生資料夾
	 * @param path 檔案路徑，若不存在則自動產生
	 * @param fileName 檔案名稱
	 * @param object Json物件
	 * @return 若有錯誤則回傳
	 */
	public static BaseErr save(String path, String fileName, Object object){
		File dir = new File(path);
		if(!dir.exists())
			dir.mkdirs();
		return save(path + File.separator + fileName, object);
	}
	
	/** 儲存檔案
	 * @param object Json物件
	 * @param outputStream outputStream
	 * @return 若有錯誤則回傳
	 */
	public static BaseErr save(Object object, OutputStream outputStream){
		
		OutputStreamWriter writer = null;
        try {        	
            writer = new OutputStreamWriter(outputStream);
            objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
            objectMapper.writeValue(writer, object);
            
        } catch (Exception e) {
            e.printStackTrace();
            return new JsonFileWriteFailError(e.getClass().getSimpleName());
        } finally {
            try {
                writer.close();
                outputStream.close();
            } catch (Exception e) {
            	return new OutputStreamWriterCloseFailError(e.getClass().getSimpleName());
            }
        }
        
        return null;
	}
	
	/** 使用加密key儲存檔案
	 * @param fileName 檔案名稱
	 * @param cipherKey 加密key
	 * @param object Json物件
	 * @return 若有錯誤則回傳
	 */
	public static BaseErr saveWithCipherKey(String fileName, String cipherKey, Object object){
		try {
			Key secretKey = new SecretKeySpec(cipherKey.getBytes(), "AES");
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            
			File settingFile = new File(fileName);
            System.out.println("Save file: " + settingFile.getCanonicalPath());            
            
            return save(object,  new CipherOutputStream(new FileOutputStream(settingFile), cipher));
        } catch (InvalidKeyException | NoSuchAlgorithmException | NoSuchPaddingException e) {
            e.printStackTrace();
            return new PrepareCipherFailError(e.getClass().getSimpleName());
        } catch (IOException e) {
			e.printStackTrace();
			return new JsonFileWriteFailError(e.getClass().getSimpleName());
		} 
	}
	
	/** 使用加密key讀取檔案
	 * @param fileName 檔案名稱
	 * @param cipherKey 加密key
	 * @param valueType Json物件類別
	 * @return 回傳Json物件，或者是讀取錯誤
	 */
	public static <T> Result<T> readWithCipherKey(String fileName, String cipherKey, Class<T> valueType){
		T t = null;
		try {
			Key secretKey = new SecretKeySpec(cipherKey.getBytes(), "AES");
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            
			File f = new File(fileName);
			if(f.exists()){
				byte[] encoded = Files.readAllBytes(Paths.get(fileName));
				String content = new String(cipher.doFinal(encoded), StandardCharsets.UTF_8);
			
				t = objectMapper.readValue(content, valueType);
			}else{
				return new Result<T>(new FileNotExistError(fileName));
			}
		} catch (InvalidKeyException | NoSuchAlgorithmException | NoSuchPaddingException | 
				 IllegalBlockSizeException | BadPaddingException e) {
			e.printStackTrace();
			return new Result<T>(new PrepareCipherFailError(e.getClass().getSimpleName()));
		} catch (IOException e) {
			e.printStackTrace();
			return new Result<T>(new JsonFileReadFailError(e.getClass().getSimpleName()));
		} 
		return new Result<T>(t);
	}
	
	/** 讀取檔案
	 * @param fileName 檔案名稱
	 * @param valueType Json物件類別
	 * @return 回傳Json物件，或者是讀取錯誤
	 */
	public static <T> Result<T> read(String fileName, Class<T> valueType){
		T t = null;
		try {
			File f = new File(fileName);
			if(f.exists()){
				byte[] encoded = Files.readAllBytes(Paths.get(fileName));
				String content = new String(encoded, StandardCharsets.UTF_8);
			
				t = objectMapper.readValue(content, valueType);
			}else{
				return new Result<T>(new FileNotExistError(fileName));
			}
		} catch( JsonMappingException e ) {
			if(e.getMessage().startsWith("No content to map")) {
				System.err.println("Read file fail! Probably no content to map!");
				return new Result<T>(new JsonNoContentError(e.getMessage()));
			}else {
				e.printStackTrace();
				return new Result<T>(new JsonMappingExceptionError(e.getMessage()));
			}
		} catch (IOException e) {
			e.printStackTrace();
			return new Result<T>(new JsonFileReadFailError(e.getClass().getSimpleName()));
		}
		return new Result<T>(t);
	}
	
	/** 讀取檔案，若發現不存在則讀取default檔案
	 * @param fileName 目標讀取檔案
	 * @param defaultName default檔案
	 * @param valueType Json物件類別
	 * @return 回傳Json物件，或者是讀取錯誤
	 */
	public static <T> Result<T> readORCopyDefault(String fileName, String defaultName, Class<T> valueType){
		Result<T> o = read(fileName, valueType);
		if(o.getData() == null){
			o = read(defaultName, valueType);
			if(o.getData() == null)
				return o;
			save(fileName, o);
		}
		return o;
	}
	
	/** 讀取resource中的檔案，目前使用來讀取jar檔中的內容
	 * @param fileName 目標讀取檔案
	 * @param valueType Json物件類別
	 * @return 回傳Json物件，或者是讀取錯誤
	 */
	public static <T> Result<T> readFromResource(String fileName, Class<T> valueType){
		T t = null;
		try {
			URL url = JsonFileManager.class.getResource("/" + fileName);
			if(url == null){
				System.err.println("Cannot find the resource file!");
				return new Result<T>(new FileNotExistError(fileName));
			}else{
				System.out.println("Resource url is found: " + url);
			}
			InputStream is = JsonFileManager.class.getResourceAsStream("/" + fileName);
			byte[] encoded = new byte[1024];
			is.read(encoded);
			String content = new String(encoded, StandardCharsets.UTF_8);
		
			t = objectMapper.readValue(content, valueType);
		} catch (Exception e) {
			e.printStackTrace();
			return new Result<T>(new JsonFileReadFailError(e.getClass().getSimpleName()));
		}
		return new Result<T>(t);
	}
	
	/** 從String生成物件
	 * @param content 字串內容
	 * @param valueType Json物件類別
	 * @return 回傳Json物件，或者是讀取錯誤
	 */
	public static <T> Result<T> readFromString(String content, Class<T> valueType){
		T t = null;
		try {
				t = objectMapper.readValue(content, valueType);
		} catch (IOException e) {
			e.printStackTrace();
			return new Result<T>(new JsonFileReadFailError(e.getClass().getSimpleName()));
		}
		return new Result<T>(t);
	}
	
}
