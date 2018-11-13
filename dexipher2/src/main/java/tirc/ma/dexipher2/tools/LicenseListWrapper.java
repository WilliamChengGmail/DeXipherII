package tirc.ma.dexipher2.tools;

import java.util.List;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "licenses")
public class LicenseListWrapper {

	private List<LicenseInfo> licenses;
	
	@XmlElement(name = "license")
	public List<LicenseInfo> getLicenses() {
		return licenses;
	}
	
	public void setLicenses(List<LicenseInfo> licenses) {
		this.licenses = licenses;
	}
}
