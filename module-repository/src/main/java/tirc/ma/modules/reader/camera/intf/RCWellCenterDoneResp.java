package tirc.ma.modules.reader.camera.intf;

import tirc.ma.modules.reader.camera.ReaderCameraResponse;

/**
 * 
 * The <code>RCWellCenterDoneResp</code> class represents the response of <code>RCWellCenterCheckReq</code>.
 *
 * @see RCWellCenterCheckReq
 * 
 */
public class RCWellCenterDoneResp extends ReaderCameraResponse {

	private String PhotoPath;
	private boolean PhotoSaveFlag;
	
	public RCWellCenterDoneResp() {
	}

	/**
	 * Set the File Path of image
	 * 
	 * @param Path the file path of image
	 */
	public void setPhotoPath(String Path) {
		PhotoPath = Path;
	}

	/**
	 * Get the File Path of image
	 * 
	 * @param Path the file path of image
	 */
	public String getPhotoPath() {
		return PhotoPath;
	}
	
	/**
	 * Set the flag of image save
	 * 
	 * @param flag flag of image save
	 */
	public void setPhotoSave(boolean flag) {
		PhotoSaveFlag = flag;
	}
	
	/**
	 * Get the flag of image save
	 * 
	 * @param flag flag of image save
	 */
	public boolean getPhotoSave() {
		return PhotoSaveFlag;
	}
}
