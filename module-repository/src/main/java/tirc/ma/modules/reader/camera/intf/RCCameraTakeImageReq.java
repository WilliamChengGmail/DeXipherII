package tirc.ma.modules.reader.camera.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.camera.ReaderCameraRequest;

/**
 * 
 * The <code>RCCameraTakeImageReq</code> class presents a <B>request</B> command to take a image.
 * <br>
 * The image path can be changed by <code>RCCameraSetImagePathReq</code>.
 * <p>
 * After action is completed, the <code>RCCameraTakeImageDone</code> response object will return.
 * <br>
 *
 * @see RCCameraSetImagePathReq
 * @see RCCameraTakeImageDone
 * 
 */
public class RCCameraTakeImageReq extends ReaderCameraRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	public RCCameraTakeImageReq() {
	}

	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}

}
