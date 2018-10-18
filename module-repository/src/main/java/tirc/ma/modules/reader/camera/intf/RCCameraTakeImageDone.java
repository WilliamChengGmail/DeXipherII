package tirc.ma.modules.reader.camera.intf;

import tirc.ma.modules.reader.camera.ReaderCameraResponse;

/**
 * 
 * The <code>RCCameraTakeImageDone</code> class represents the response of <code>RCCameraTakeImageReq</code>.
 * 
 * @see RCCameraTakeImageReq
 *
 */
public class RCCameraTakeImageDone extends ReaderCameraResponse {
	
	private String imagePath;
	
	public RCCameraTakeImageDone() {
	}
	
	/**
	 * Get the image path
	 * @return the image path
	 */
	public String getImagePath() {
		return imagePath;
	}

	public void setImagePath(String imagePath) {
		this.imagePath = imagePath;
	}

}
