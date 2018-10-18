package tirc.ma.modules.reader.camera.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.camera.ReaderCameraRequest;

/**
 * 
 * The <code>RCWellCenterCheckReq</code> class presents a <B>request</B> command to capture a image and used to decide the well center.
 * <p>
 * After action is completed, the <code>RCWellCenterDoneResp</code> response object will return.
 * <br>
 *
 * @see RCWellCenterDoneResp
 * 
 */
public class RCWellCenterCheckReq extends ReaderCameraRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	private int seqNum;
	private int curMotorPosX;
	private int curMotorPosY;
	private boolean ImgSaveFlag = false;
	
	public RCWellCenterCheckReq() {
	}
	
	/**
	 * The constructor for this class need four parameters to initial information.
	 * 
	 * @param seq_Num The serial ID for the image that will capture.
	 * @param curmotorposX The X-axi coordinate of location
	 * @param curmotorposY The Y-axi coordinate of location
	 * @param value The flag to decide whether save image file or not.
	 */
	public RCWellCenterCheckReq(int seq_Num, int curmotorposX, int curmotorposY, boolean value) {
		seqNum = seq_Num;
		curMotorPosX = curmotorposX;
		curMotorPosY = curmotorposY;
		ImgSaveFlag = value;
	}

	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}

	/**
	 * Set the serial ID of image
	 * 
	 * @param value The serial ID for the image that will capture.
	 */
	public void setseqNum(int value) {
		seqNum = value;
	}
	public int getseqNum() {
		return seqNum;
	}
	
	/**
	 * Set the x-axi coordinate of location
	 * 
	 * @param value The X-axi coordinate of location
	 */
	public void setcurMotorPosX(int value) {
		curMotorPosX = value;
	}
	public int getcurMotorPosX() {
		return curMotorPosX;
	}
	
	/**
	 * Set the y-axi coordinate of location
	 * 
	 * @param value The Y-axi coordinate of location
	 */
	public void setcurMotorPosY(int value) {
		curMotorPosY = value;
	}
	public int getcurMotorPosY() {
		return curMotorPosY;
	}
	
	/**
	 * Set to whether store the image that capture or not 
	 * 
	 * @param flag The flag to decide whether save image file or not.
	 */
	public void setImgSaveFlag(boolean flag) {
		ImgSaveFlag = flag;
	}
	public boolean getImgSaveFlag() {
		return ImgSaveFlag;
	}
}
