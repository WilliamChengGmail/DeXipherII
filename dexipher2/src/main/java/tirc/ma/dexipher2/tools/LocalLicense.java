package tirc.ma.dexipher2.tools;

public class LocalLicense {

	String SoftwareName;
	String Version;
	String Type;
	int Number;
	String MAC_Address;
	
	public LocalLicense() {
	}
	
	public void setSwName(String Sw_Name) {
		SoftwareName = Sw_Name;
	}
	public String getSwName() {
		return SoftwareName;
	}
	
	public void setVersion(String version) {
		Version = version;
	}
	public String getVersion() {
		return Version;
	}
	
	public void setType(String type) {
		Type = type;
	}
	public String getType() {
		return Type;
	}
	
	public void setNumber(int value) {
		Number = value;
	}
	public int getNumber() {
		return Number;
	}
	
	public void setMACaddress(String mac_addr) {
		MAC_Address = mac_addr;
	}
	public String getMACaddress() {
		return MAC_Address;
	}
}
