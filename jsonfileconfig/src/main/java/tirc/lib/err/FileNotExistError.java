package tirc.lib.err;

import tirc.lib.err.BaseErr;

public class FileNotExistError extends BaseErr{
	
	public FileNotExistError(String fileName) {
		super("File not exist error! FileName: %s");
		this.addParams(fileName);
	}
	
	

}
