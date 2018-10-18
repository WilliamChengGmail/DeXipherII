package tirc.ma.modules.reader.camera.intf;

import tirc.ma.modules.reader.camera.ReaderCameraResponse;

/**
 * 
 * The <code>RCAutoFocusCheckDone</code> class presents the autofocus procedure is completed. <br>
 * 
 * @see RBAutoFocusCheckReq
 * 
 */
public class RCAutoFocusCheckDone extends ReaderCameraResponse {
	
	private int status;
	private int Pos = 0;
	
	public RCAutoFocusCheckDone() {
	}
	
	/**
	 * Get the result
	 * @return  >0 is success, else failure
	 */
	public int getStatus() {
		return status;
	}

	public void setStatus(int status) {
		this.status = status;
	}

	public int getPos() {
		return Pos;
	}
	/**
	 * Get the focus position
	 * @param pos the focus position
	 */
	public void setPos(int pos) {
		Pos = pos;
	}


}
