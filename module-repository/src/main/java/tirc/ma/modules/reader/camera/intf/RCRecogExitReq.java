package tirc.ma.modules.reader.camera.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.camera.ReaderCameraRequest;

/**
 * 
 * The <code>RCRecogExitReq</code> class presents a <B>request</B> command to exit the recognize procedure.
 * <p>
 * After action is completed, the <code>RCRecogEnterDone</code> response object will return.
 * <br>
 *
 * @see RCRecogEnterDone
 * 
 */
public class RCRecogExitReq extends ReaderCameraRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	public RCRecogExitReq() {
	}

	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}

}
