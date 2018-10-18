package tirc.ma.modules.reader.camera.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.camera.ReaderCameraRequest;

/**
 * 
 * The <code>RCCameraSetPreviewReq</code> class presents a <B>request</B> command to open/close the preview window.
 * <p>
 * After action is completed, the <code>RCCameraSetPreviewDone</code> response object will return.
 * <br>
 *
 * @see RCCameraSetPreviewDone
 * 
 */
public class RCCameraSetPreviewReq extends ReaderCameraRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	private boolean enable;
	
	public RCCameraSetPreviewReq() {
	}

	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}

	public boolean isEnable() {
		return enable;
	}
	
	/**
	 * Open or close the preview window
	 * @param enable true to open the preview window; false to close the preview window
	 */
	public void setEnable(boolean enable) {
		this.enable = enable;
	}

}
