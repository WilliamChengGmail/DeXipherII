package tirc.ma.modules.reader.camera.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.intf.RBSetServiceDone;
import tirc.ma.modules.reader.camera.ReaderCameraRequest;

/**
 * 
 * The <code>RCAutoFocusEnterReq</code> class presents a <B>request</B> command to initialize the autofocus procedure.<br><br>
 * 
 * After action is completed, the <code>RCAutoFocusEnterDone</code> response object will return.<br>
 *
 * @see RCAutoFocusEnterDone
 * 
 */
public class RCAutoFocusEnterReq extends ReaderCameraRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	private int imgBits = 8;
	private int basePos;
	private int relativeStartPos;
	private int relativeEndPos;
	private int minMoveStep = 10;
	
	public RCAutoFocusEnterReq() {
	}

	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}

	public int getImgBits() {
		return imgBits;
	}
	
	/**
	 * Set the image bit depth.
	 * 
	 * @param imgBits the bit depth is 8 or 12. (default value is 8)  
	 */
	public void setImgBits(int imgBits) {
		this.imgBits = imgBits;
	}
	
	public int getBasePos() {
		return basePos;
	}
	
	/**
	 * Set the base position.
	 * 
	 * @param basePos the base position
	 */
	public void setBasePos(int basePos) {
		this.basePos = basePos;
	}

	public int getRelativeStartPos() {
		return relativeStartPos;
	}

	/**
	 * Set the searching range for starting
	 * 
	 * @param relativeStartPos the searching range for starting
	 */
	public void setRelativeStartPos(int relativeStartPos) {
		this.relativeStartPos = relativeStartPos;
	}

	public int getRelativeEndPos() {
		return relativeEndPos;
	}

	/**
	 * Set the searching range for ending
	 * 
	 * @param relativeEndPos the searching range for ending
	 */
	public void setRelativeEndPos(int relativeEndPos) {
		this.relativeEndPos = relativeEndPos;
	}

	public int getMinMoveStep() {
		return minMoveStep;
	}
	
	/**
	 * Set the minimal step for searching
	 * 
	 * @param minMoveStep the minimal step for searching  (default value is 10)
	 */
	public void setMinMoveStep(int minMoveStep) {
		this.minMoveStep = minMoveStep;
	}

}
