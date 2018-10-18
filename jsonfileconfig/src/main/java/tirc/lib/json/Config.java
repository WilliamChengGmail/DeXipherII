package tirc.lib.json;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnore;

import tirc.lib.err.ret.Result;
import tirc.lib.json.BasicJsonConfig;
import tirc.lib.json.JsonFileManager;

public class Config extends BasicJsonConfig{
	
//	public static String file_path = System.getProperty("user.home") + File.separator + "Documents";
//	public static String file_name = "config.json";
//	public static String file_name_with_path = file_path + File.separator + file_name;
//	
//	public static void config(String fpath, String fname) {
//		if(instance != null) {
//			System.err.println("[CommConfig] Please config before get instance!");
//			return;
//		}
//		file_name = fname;
//		file_path = fpath;
//		file_name_with_path = file_path + File.separator + file_name;
//	}
	
	
	
//	protected CommConfig(){}	
//	private static CommConfig instance = null;
//	public static CommConfig getInstance(){
//		if(instance == null){
//			Result<CommConfig> ret = JsonFileManager.read(file_name_with_path, CommConfig.class);
//			if(!ret.isSuccess()) {
//				System.out.println("[CommConfig] Read file fail! reason:" + ret.getErrToString());
//				createInstanceAndSave();
//			} else {
//				instance = ret.getData();
//			}
//		}
//		return instance;
//	}
//	
//	private static void createInstanceAndSave() {
//		instance = new CommConfig();
//		JsonFileManager.save(file_path, file_name, instance);
//	}
	
	public void load(CommConfigInfo info) {
		Result<Config> ret = JsonFileManager.read(info.getFile_name_with_path(), Config.class);
		if(!ret.isSuccess()) {
			System.out.println("[CommConfig] Read file fail! reason:" + ret.getErrToString());
			save(info);
		} else {
			this.copy(ret.getData());
		}
	}
	
	public void save(CommConfigInfo info) {
		JsonFileManager.save(info.getFile_path(), info.getFile_name(), this);
	}
	
	private Map<String, Object> data = new HashMap<String, Object>();

	public Map<String, Object> getData() {
		return data;
	}

	public void setData(Map<String, Object> data) {
		this.data = data;
	}
	
	private float[] convertListToFloatArr(List<?> list) {
		if(list.isEmpty()) return new float[0];
		float[] arr = new float[list.size()];
		if(list.get(0) instanceof Float) {
			for(int i = 0;i<list.size();i++) {
				arr[i] = ((Float)list.get(i)).floatValue();
			}
		}if(list.get(0) instanceof Double) {
			for(int i = 0;i<list.size();i++) {
				arr[i] = ((Double)list.get(i)).floatValue();
			}
		}
		return arr;
	}
	
	private int[] convertListToIntArr(List<?> list) {
		if(list.isEmpty()) return new int[0];
		int[] arr = new int[list.size()];
		for(int i = 0;i<list.size();i++) {
			arr[i] = ((Integer)list.get(i)).intValue();
		}
		return arr;
	}
	
	@JsonIgnore
	public <T> T get(String key, Class<?> type) {
		Object o = data.get(key);
		if(o != null) {
			if(type.equals(float[].class)) {
				if(o instanceof List<?>) {
					return (T) convertListToFloatArr((List<?>)o);
				}
			}else if(type.equals(int[].class)) {
				if(o instanceof List<?>) {
					return (T) convertListToIntArr((List<?>)o);
				}
			}
			return (T) o;
		} else
			return null;
	}
	
	@JsonIgnore
	public <T> void set(String key, T data) {
		this.data.put(key, data);
	}
}
