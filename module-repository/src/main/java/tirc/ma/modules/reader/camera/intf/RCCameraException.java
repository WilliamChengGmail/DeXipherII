package tirc.ma.modules.reader.camera.intf;

import tirc.ma.modules.ModuleException;

public class RCCameraException extends ModuleException {
	
	private static final long serialVersionUID = 5364911915513886L;

	public enum Reason {
		CAMERA_ERROR 				,
		CAMERA_TIMEOUT_EXCEPTION	,
		CAMERA_INIT_FAIL			,
		CAMERA_CAPTURE_FAIL			,
		CAMERA_BAD_PARAMETER		,
		CAMERA_OFF_LINE				,
		CAMERA_COMM_INIT_FAIL		,
		CAMERA_COMM_FAIL			, 
		WELL_CENTER_DET_ERROR		,
		BEAD_DET_RECOG_ERROR		,
		AUTOFOCUS_ERROR					

	}
	
	private Reason reason = Reason.CAMERA_ERROR;
	private int code = 0;
	
	public RCCameraException(String message) {
		super(message);
	}
	/*
	public RCCameraException(Reason reason, String message) {
		super(message);
		this.reason = reason;
	}
	*/
	public RCCameraException(Reason reason, int code) {
		super("");
		this.reason = reason;
		this.code = code;
	}
	
	public Reason getReason() {
		return reason;
	}

	public void setReason(Reason reason) {
		this.reason = reason;
	}
	
	public int getCode() {
		return code;
	}

	public void setCode(int code) {
		this.code = code;
	}
	
	@Override
	public String getMessage() {
		String msg = super.getMessage();
		if (null!=msg && !msg.isEmpty()) {
			return reason.name()+","+code+","+super.getMessage();
		} else {
			return reason.name()+","+code;
		}
	}
}
