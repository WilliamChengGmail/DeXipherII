package tirc.ma.dexipher2;

import java.text.MessageFormat;

@SuppressWarnings("serial")
public class DeXipherException extends RuntimeException {
	public enum Reason{
		CALIB_KIT_NOT_FOUND ("calibration kit not found(model:{0}, lot1:{1}, lot2:{2})"),
		CALIB_KIT_EXPIRED   ("calibration kit is expired(kit id:{0}, lot num:{1})"),
		READER_MISMATCH   ("assay should not be executed on two different readers"),
		CALIB_PARAM_MISMATCH ("calibration parameter could be changed since the last experiment"),
		READER_HARDWARE_ERROR ("reader hardware error({0})"), 
		KITENC_NOT_FOUND ("kit enc not found.(id:{0})"), 
		KITAPP_NOT_FOUND ("kit app not found.(name:{0}, version:{1})"),
		WELL_CALIB_OFFSET_OUT_OF_RANGE ("calibration offset out of range"),
		USER_CANCEL ("user cancel the operation"),
		CALIB_CV_INCORRECT ("CV of all targets should be <= 5%"), 
		PCNC_NOT_MATCH ("PC/NC not matched"),
		BLANK_COUNT_ERROR("blank count error");
		
		
		private String messageFormat;
		
		Reason(String fmt) {
			this.messageFormat = fmt;
		}
		public String getMessageFormat() {
			return messageFormat;
		}
	}
	
	private Reason reason = null;
	private String[] params = new String[0];
	
	public DeXipherException(Reason reason, String ...params) {
		this.setReason(reason);
		this.params = params;
	}
	
	public String[] getParams() {
		return params;
	}
	
	public void setParams(String ...params) {
		this.params = params;
	}

	public Reason getReason() {
		return reason;
	}

	public void setReason(Reason reason) {
		this.reason = reason;
	}
	
	@Override
	public String getMessage() {
		if (null==reason||null==params||0==params.length) return "";
		return MessageFormat.format(reason.getMessageFormat(), (Object[])params);
	}
	
}
