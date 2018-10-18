package tirc.ma.modules.reader.camera.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.camera.ReaderCameraRequest;

/**
 * 
 * The <code>RCCameraGetStatusReq</code> class presents a <B>request</B> command to get the camera status.<br><br>
 * 
 * After action is completed, the <code>RCCameraGetStatusDone</code> response object will return.<br>
 *
 * @see RCCameraGetStatusDone
 * 
 */
public class RCCameraGetStatusReq extends ReaderCameraRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	public RCCameraGetStatusReq() {
	}

	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}

}
