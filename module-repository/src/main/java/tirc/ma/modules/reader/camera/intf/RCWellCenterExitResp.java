package tirc.ma.modules.reader.camera.intf;

import tirc.ma.modules.reader.camera.ReaderCameraResponse;

/**
 * 
 * The <code>RCWellCenterExitResp</code> class represents the response of <code>RCWellCenterExitReq</code>.
 *
 * @see RCWellCenterExitReq
 * 
 */
public class RCWellCenterExitResp extends ReaderCameraResponse {

	private float realMotorCenterOffsetX;
	private float realMotorCenterOffsetY;
	
	public RCWellCenterExitResp() {
	}
	
	/**
	 * Set the difference between new well center and origin well center. 
	 * 
	 * @param offsetX the x-axi step of difference
	 * @param offsetY the y-axi step of difference
	 */
	public RCWellCenterExitResp(float offsetX, float offsetY) {
		realMotorCenterOffsetX = offsetX;
		realMotorCenterOffsetY = offsetY;
	}
	
	/**
	 * Set the x-axi step of difference
	 * 
	 * @param value the x-axi step of difference
	 */
	public void setMotorCenterOffsetX(float value) {
		realMotorCenterOffsetX = value;
	}
	
	/**
	 * Get the x-axi step of difference
	 * 
	 * @return the x-axi step of difference
	 */
	public float getMotorCenterOffsetX() {
		return realMotorCenterOffsetX;
	}

	/**
	 * Set the y-axi step of difference
	 * 
	 * @param value the y-axi step of difference
	 */
	public void setMotorCenterOffsetY(float value) {
		realMotorCenterOffsetY = value;
	}
	
	/**
	 * Get the y-axi step of difference
	 * 
	 * @return the y-axi step of difference
	 */
	public float getMotorCenterOffsetY() {
		return realMotorCenterOffsetY;
	}
}
