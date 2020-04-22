package tirc.ma.dexipher_model;

import java.text.MessageFormat;

@SuppressWarnings("serial")
public class DexipherModelException extends RuntimeException{
	public enum Reason{
		USER_EXISTED ("User already existed. (account:{0})"),
		EXCEED_ENABLE_LIMIT ("Exceed enable account upper limit. (enableUserNumber:{0})"),
		SELF_DELETE_ERROR ("User can't delete his user account by himself. (account:{0})"),
		ROOT_DELETE_ERROR ("Root account can't be deleted"),
		PATH_NOT_FOUND("Path not found.(path:{0})"),
		IMAGE_PATH_ERROR("RawAssayID, format, type can't be null"),
		FILE_NOT_FOUND("File not found.(file:{0})"),
		CREATE_ASSAY_ERROR("Create assay error. {0}"),
		EXPORT_ASSAY_ERROR("Export assay error. {0}"),
		SUBMIT_KIT_ERROR("Submit kit error. {0}"),
		CREATE_KIT_ERROR("Create kit error. {0}"),
		SESSION_ERROR("Session error. {0}"),
		PERMISSION_ERROR("This operation does not have permission. (type:{0},id:{1})"),
		KITENC_NOT_FOUND("KitEnc not found.(id:{0})"),
		PROTOCOL_NOT_FOUND("Protocol not found.(id:{0})"),
		PROTOCOL_FORMAT_ERROR("Protocol format error. {0}"),
		PROTOCOL_APPLIED_ERROR("Protocol is applied."),
		PANEL_NOT_FOUND("Panel not found.(id:{0})"),
		PANEL_FORMAT_ERROR("Panel format error. {0}"),
		PANEL_APPLIED_ERROR("Panel is applied."),
		UPDATE_SAMPLE_ERROR("Update assay sample error. {0}"),
		UPDATE_WELL_ERROR("Update well error. {0}"),
		WELL_NOT_FOUND("Well not found.(rawAssayId:{0},wellIdx:{1})"),
		DUPLICATE_ERROR("The object already existed."),
		DATABASE_ERROR("Database error. {0}, {1}"),
		CONNECTION_ERROR("Connection error. {0}"),
		ASSAY_NOT_FOUND("Assay not found.(id:{0})"),
		RAW_ASSAY_NOT_FOUND("RawAssay not found.(id:{0})"),
		SERVER_ERROR("Server error. (status:{0},error:{1},message:{2})"),
		SPECIMEN_ID_EMPTY("Specimen id is empty."),
		DELETE_ASSAY_ERROR("Delete assay error. {0}"),
		CHANGE_PERMISSION_ERROR("User can't change assay permission before confirm."),
		LOCK_ERROR("Action can't be executed, because the object with id {0} is locked");
		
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
	private int MAX_PARAM_NUMBER = 5;
	
	public DexipherModelException(Reason reason, String ...params) {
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
		if (null==reason) 
			return "";
		else {
			if(null==params||0==params.length) {
				String str = reason.getMessageFormat();
				for(int i=0;i<MAX_PARAM_NUMBER;i++) {
					if(str.contains("{"+i+"}"))
						str.replace("{"+i+"}", "");
				}
				return str;
			}
			else
				return MessageFormat.format(reason.getMessageFormat(), (Object[])params);
		}
		
	}
	
}
