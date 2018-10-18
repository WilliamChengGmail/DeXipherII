package tirc.ma.modules.reader.camera.intf;

import java.util.HashMap;

import tirc.ma.modules.reader.camera.ReaderCameraResponse;

/**
 * 
 * The <code>RCRecogCheckStdImageDone</code> class represents the response of <code>RCRecogCheckStdImageReq</code>.
 * 
 * @see RCRecogCheckStdImageReq
 *
 */
public class RCRecogCheckStdImageDone extends ReaderCameraResponse {
 	
	private HashMap<BeadVersionEnum, Long> numOfBead = new HashMap<>(); 
	
	public RCRecogCheckStdImageDone() {
	}
	
	/**
	 * Get the number of the found beads
	 * 
	 * @return the number of the beads 
	 */
	public HashMap<BeadVersionEnum, Long> getNumOfBead() {
		return numOfBead;
	}
	
	public long getNumOfBead(BeadVersionEnum type) {
		Long num = numOfBead.get(type);
		if (null==num) num = (long)0;
		return num;
	}
	
	public void setNumOfBead(BeadVersionEnum type, long numOfBead) {
		this.numOfBead.put(type, numOfBead);
	}

}
