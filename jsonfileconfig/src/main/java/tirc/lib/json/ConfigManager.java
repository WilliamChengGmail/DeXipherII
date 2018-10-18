package tirc.lib.json;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class ConfigManager {

	private static Map<String, CommConfigInfo> configs = new HashMap<String, CommConfigInfo>();
	
	public static void init(String configName, String fpath, String fname) {
		if(configs.get(configName) == null) {
			CommConfigInfo commConfigInfo = new CommConfigInfo();
			commConfigInfo.setFile_path(fpath);
			commConfigInfo.setFile_name(fname);
			commConfigInfo.setFile_name_with_path(fpath + File.separator + fname);
			Config config = new Config();
			config.load(commConfigInfo);
			commConfigInfo.setConfig(config);
			configs.put(configName, commConfigInfo);
		}
	}
	
	public static Config getConfig(String configName) {
		if(configs.get(configName) == null) {
			System.err.println("Please set config file path first!");
			return null;
		}
		return configs.get(configName).getConfig();
	}
	
	public static CommConfigInfo getInfo(String configName) {
		if(configs.get(configName) == null) {
			System.err.println("Please set config file path first!");
			return null;
		}
		return configs.get(configName);
	}
	
	public static void save(String configName) {
		if(configs.get(configName) == null) {
			System.err.println("Please set config file path first!");
			return;
		}
		configs.get(configName).getConfig().save(configs.get(configName));
	}
}
