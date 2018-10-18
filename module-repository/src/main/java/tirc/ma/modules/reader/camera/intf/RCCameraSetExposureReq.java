package tirc.ma.modules.reader.camera.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.camera.ReaderCameraRequest;

/**
 * 
 * The <code>RCCameraSetExposureReq</code> class presents a <B>request</B> command to set the exposure time.
 * <p>
 * After action is completed, the <code>RCCameraSetExposureDone</code> response object will return.
 * <br>
 *
 * @see RCCameraSetExposureDone
 * 
 */
public class RCCameraSetExposureReq extends ReaderCameraRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	private int time = 0;
	
	/**
	 * Constructor with parameter
	 * @param time the exposure time (unit: µs)
	 */
	public RCCameraSetExposureReq(int time) {
		this.time = time;
	}

	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}

	public int getTime() {
		return time;
	}
	
	/**
	 * Set the exposure time
	 * @param time the exposure time (unit: µs)
	 */
	public void setTime(int time) {
		this.time = time;
	}

}
