package tirc.ma.modules.reader.camera.intf;

import tirc.ma.modules.reader.camera.ReaderCameraResponse;

/**
 * 
 * The <code>RCAutoFocusCheckNext</code> class presents that the autofocus procedure is not completed 
 * and needs to check the next position again.
 *
 * @see RBAutoFocusCheckReq
 * 
 */
public class RCAutoFocusCheckNext extends ReaderCameraResponse {

	private int pos; 
	
	public RCAutoFocusCheckNext() {
	}
	
	/**
	 * Get the next position for checking
	 * 
	 * @return the next position for checking
	 */
	public int getPos() {
		return pos;
	}

	public void setPos(int pos) {
		this.pos = pos;
	}

}
