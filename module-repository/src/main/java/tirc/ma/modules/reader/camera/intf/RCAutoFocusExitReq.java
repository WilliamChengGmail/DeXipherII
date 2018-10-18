package tirc.ma.modules.reader.camera.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.camera.ReaderCameraRequest;

/**
 * 
 * The <code>RCAutoFocusExitReq</code> class presents a <B>request</B> command to finish the autofocus procedure.<br><br>
 * 
 * After action is completed, the <code>RCAutoFocusExitDone</code> response object will return.<br>
 *
 * @see RCAutoFocusExitDone
 * 
 */
public class RCAutoFocusExitReq extends ReaderCameraRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	public RCAutoFocusExitReq() {
	}

	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}

}
