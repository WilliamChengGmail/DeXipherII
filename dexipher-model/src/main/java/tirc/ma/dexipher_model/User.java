package tirc.ma.dexipher_model;

import java.time.LocalDateTime;

import tirc.authority.EncrypAES;
import tirc.tool.rdbasst.ObjectConverter;

public class User extends tirc.authority.User {
	private String createTS ;
	private String language ;	
	
	private int minBeadCount = 0;
	private int maxRepMfiCv  = 0;
	private EViewType viewType = EViewType.TWENTY_ONE_FRAME;
	private int radius = 2400; 
	private ReportDataField reportDataField = new ReportDataField();
	
	public User() {
		createTS = ObjectConverter.convert( LocalDateTime.now(), String.class) ;
	}
	public String getCreateTS() {
		return createTS;
	}
	public void setCreateTS(String createTS) {
		this.createTS = createTS;
	}
	public String getLanguage() {
		return language;
	}
	public void setLanguage(String language) {
		this.language = language;
	}
	public EViewType getViewType() {
		return viewType;
	}
	public void setViewType(EViewType viewType) {
		this.viewType = viewType;
	}
	public int getRadius() {
		return radius;
	}
	public void setRadius(int radius) {
		this.radius = radius;
	}
	public int getMinBeadCount() {
		return minBeadCount;
	}
	public void setMinBeadCount(int minBeadCount) {
		this.minBeadCount = minBeadCount;
	}
	public int getMaxRepMfiCv() {
		return maxRepMfiCv;
	}
	public void setMaxRepMfiCv(int maxRepMfiCv) {
		this.maxRepMfiCv = maxRepMfiCv;
	}
	public ReportDataField getReportDataField() {
		return reportDataField;
	}
	public void setReportDataField(ReportDataField reportDataField) {
		this.reportDataField = reportDataField;
	}
	public String decodePassword(String password) {
		return EncrypAES.AESBase64Decryptor( password, AESKey() );
	}
}
