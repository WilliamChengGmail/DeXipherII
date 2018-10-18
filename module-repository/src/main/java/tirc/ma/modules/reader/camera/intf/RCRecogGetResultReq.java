package tirc.ma.modules.reader.camera.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.camera.ReaderCameraRequest;

/**
 * 
 * The <code>RCRecogGetResultReq</code> class presents a <B>request</B> command to get the recognization result.
 * <p>
 * After action is completed, the <code>RCRecogGetResultDone</code> response object will return.
 * <br>
 *
 * @see RCRecogGetResultDone
 * 
 */
public class RCRecogGetResultReq extends ReaderCameraRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	public RCRecogGetResultReq() {
	}

	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}

}
