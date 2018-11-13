package tirc.ma.dexipher2.tools;

import java.time.LocalDateTime;

import tirc.ma.service.model.PreLicense;

public class LocalLicense{
	
	private PreLicense preLicense;
	private String bindingInfo;
	private LocalDateTime date;
	
	public LocalLicense() {
	}

	public PreLicense getPreLicense() {
		return preLicense;
	}

	public void setPreLicense(PreLicense preLicense) {
		this.preLicense = preLicense;
	}

	public String getBindingInfo() {
		return bindingInfo;
	}

	public void setBindingInfo(String bindingInfo) {
		this.bindingInfo = bindingInfo;
	}

	public LocalDateTime getDate() {
		return date;
	}
	public void setDate(LocalDateTime date) {
		this.date = date;
	}

}
