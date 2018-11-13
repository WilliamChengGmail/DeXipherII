package tirc.ma.dexipher_config;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonIgnore;

import tirc.lib.err.ret.Result;
import tirc.lib.json.BasicJsonConfig;
import tirc.lib.json.JsonFileManager;
import tirc.ma.dexipher_crypto.CryptoEnabled;
import tirc.ma.dexipher_crypto.CryptoUtil;

/**
 * 所有專案設定類別皆繼承至此抽象類別 
 * <BR>
 * 主要提供設定檔基本操作、資料儲存空間、基本版本控制
 */
//@CryptoEnabled(false) 
public abstract class AbstractSettings extends BasicJsonConfig {
	private static final Logger logger = LoggerFactory.getLogger(AbstractSettings.class);

	private static boolean ENCRYPT_ENABLE = false;
		
	private Map<String, Object> data = new LinkedHashMap<String, Object>();
	
    static {
    	CryptoEnabled cryptoEnabled = AbstractSettings.class.getAnnotation(CryptoEnabled.class);
    	if (null!=cryptoEnabled) {
    		ENCRYPT_ENABLE = cryptoEnabled.value();
    	} else {
    		ENCRYPT_ENABLE = false;
    	}
    }
    
    /**
     * 建立設定物件實例
     * <BR>
     * 若找不到相關的設定檔，將產生一份預設的設定檔文件
     * 
     * @param cls 目標物件類別
     * @param filepath 設定檔路徑
     * @return 設定物件實例
     */
	protected static <T> AbstractSettings createInstance(Class<T> cls, String filepath) {
		
		AbstractSettings setting = null;
		try {				
			File f = new File(filepath);
			Result<T> ret = null;
			if (f.exists()) {
				try {
					byte[] encoded = Files.readAllBytes(Paths.get(filepath));
					String content = new String(encoded, StandardCharsets.UTF_8);
					
					if (ENCRYPT_ENABLE) {					
						content = CryptoUtil.decrypt(content);
					}
									
					ret = (Result<T>) JsonFileManager.readFromString(content, cls);
				} catch (Exception ex) {
					logger.error("failed to init setting", ex);
				}
			} 
			
			if (null==ret || !ret.isSuccess()) {
				logger.debug("setting not found, create a new: {}", cls.getName());
				setting = (AbstractSettings) Class.forName(cls.getName()).newInstance();
				setting.loadDefault();
				setting.save();				
			} else {
				logger.debug("setting found: {}", cls.getName());
				boolean bsave = false;
				setting = (AbstractSettings)ret.getData();

				if (setting.loadDefault()) {
					bsave = true;
				}

				if (setting.revise()) {  // check the existed item whether need to revise
					bsave = true;
				}
				if (bsave) setting.save();
			}
			logger.debug("setting:{} data:{}", cls.getSimpleName(), setting);
			
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		
		return setting;
	}
	
	@JsonIgnore
	public abstract String getSettingFilePath();
		
	public void save(){
		save(getSettingFilePath());
	}
	
	public void save(String path){
		try {
			if (ENCRYPT_ENABLE) {
				ByteArrayOutputStream os = new ByteArrayOutputStream();
				JsonFileManager.save(this, os);
				String msg = new String(os.toByteArray(),  StandardCharsets.UTF_8);
				CryptoUtil.encrypt(msg, path);
			} else {
				JsonFileManager.save(path, this);
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		
	}	
	
	public Map<String, Object> getData() {
		return data;
	}

	public void setData(Map<String, Object> data) {
		this.data = data;
	}
	
	@JsonIgnore
	public <T> T get(String key) {
		Object o = data.get(key);
		if(o != null) {
				return (T) o;
		}else
			return null;
	}
		
	@JsonIgnore
	public <T> void set(String key, T data) {
		this.data.put(key, data);
	}
	
	/**
	 * 如果讀入的設定檔內容需要變更可覆寫此函式，並傳回true, 否則false 
	 * 
	 * @return
	 */
	public boolean revise() {
		return false;
	}
	
	public abstract boolean loadDefault() ;
	
	public <T>boolean loadDefault(String key, T defaultValue) {
		if (null == get(key)) {
			set(key, defaultValue);
			return true;
		}
		return false;
	}
}
