package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.ValueObject;

public class ServerInfo extends ValueObject{
	private String versionInfo;
	private long freeSpace;
	
	public void setVersionInfo(String versionInfo) {
		this.versionInfo = versionInfo;
	}
	public void setFreeSpace(long freeSpace) {
		this.freeSpace = freeSpace;
	}
	public String getVersionInfo() {
		return versionInfo;
	}
	public long getFreeSpace() {
		return freeSpace;
	}

}
