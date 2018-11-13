package tirc.ma.dexipher2.tools;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "locallicense")
public class LocalLicenseWrapper {

	private LocalLicense license;
	
	@XmlElement(name = "license")
	public LocalLicense getLicense() {
		return license;
	}
	
	public void setLicense(LocalLicense license) {
		this.license = license;
	}
}
