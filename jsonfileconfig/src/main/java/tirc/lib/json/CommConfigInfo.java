package tirc.lib.json;

public class CommConfigInfo {
	
	public String file_path;
	public String file_name;
	public String file_name_with_path;
	public Config config;

	public String getFile_path() {
		return file_path;
	}

	public void setFile_path(String file_path) {
		this.file_path = file_path;
	}

	public String getFile_name() {
		return file_name;
	}

	public void setFile_name(String file_name) {
		this.file_name = file_name;
	}

	public String getFile_name_with_path() {
		return file_name_with_path;
	}

	public void setFile_name_with_path(String file_name_with_path) {
		this.file_name_with_path = file_name_with_path;
	}

	public Config getConfig() {
		return config;
	}

	public void setConfig(Config config) {
		this.config = config;
	}
}
