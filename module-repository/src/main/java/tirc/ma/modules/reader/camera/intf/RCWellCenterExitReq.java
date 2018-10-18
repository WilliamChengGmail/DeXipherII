package tirc.ma.modules.reader.camera.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.camera.ReaderCameraRequest;

/**
 * 
 * The <code>RCWellCenterExitReq</code> class presents a <B>request</B> command to access the Well Center Detection algorithm that <br>
 * the image input is over and start to detect the correct center of well. 
 * <p>
 * After action is completed, the <code>RCWellCenterExitResp</code> response object will return.
 * <br>
 *
 * @see RCWellCenterExitResp
 * 
 */
public class RCWellCenterExitReq extends ReaderCameraRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	public RCWellCenterExitReq() {
	}

	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}

}
