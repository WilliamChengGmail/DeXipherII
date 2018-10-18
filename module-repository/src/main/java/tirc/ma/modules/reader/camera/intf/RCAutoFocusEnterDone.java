package tirc.ma.modules.reader.camera.intf;

import tirc.ma.modules.reader.camera.ReaderCameraResponse;

/**
 * 
 * The <code>RCAutoFocusEnterDone</code> class represents the response of <code>RCAutoFocusEnterReq</code>.
 * 
 * @see RCAutoFocusEnterReq
 *
 */
public class RCAutoFocusEnterDone extends ReaderCameraResponse {
	
	private int pos;
	
	public RCAutoFocusEnterDone() {
	}

	/**
	 * Get the initial position for the autofocus procedure.
	 * 
	 * @return the initial position
	 */
	public int getPos() {
		return pos;
	}

	public void setPos(int pos) {
		this.pos = pos;
	}

}
