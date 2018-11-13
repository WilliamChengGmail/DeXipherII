package tirc.ma.service.model;

import java.util.List;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "licenses")
public class LicenseListWrapper {

	private List<License> licenses;
	
	@XmlElement(name = "license")
	public List<License> getLicenses() {
		return licenses;
	}
	
	public void setLicenses(List<License> licenses) {
		this.licenses = licenses;
	}
}
