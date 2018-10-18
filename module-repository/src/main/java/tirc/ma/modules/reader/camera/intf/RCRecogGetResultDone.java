package tirc.ma.modules.reader.camera.intf;

import java.util.List;

import tirc.ma.modules.reader.camera.ReaderCameraResponse;

/**
 * 
 * The <code>RCRecogGetResultDone</code> class represents the response of <code>RCRecogGetResultReq</code>.
 * 
 * @see BeadInfo
 * @see RCRecogGetResultReq
 *
 */
public class RCRecogGetResultDone extends ReaderCameraResponse {

	private List<BeadInfo> infoList; 
	
	public RCRecogGetResultDone() {
	}
	
	/**
	 * Get the recognization result
	 * 
	 * @return a bead list
	 */
	public List<BeadInfo> getInfoList() {
		return infoList;
	}

	public void setInfoList(List<BeadInfo> infoList) {
		this.infoList = infoList;
	}

}
