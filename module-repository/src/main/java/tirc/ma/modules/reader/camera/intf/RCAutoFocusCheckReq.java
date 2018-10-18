package tirc.ma.modules.reader.camera.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.intf.RBSetServiceDone;
import tirc.ma.modules.reader.camera.ReaderCameraRequest;

/**
 * 
 * The <code>RCAutoFocusCheckReq</code> class presents a <B>request</B> command to check whether the autofocus procedure is completed or not.<br><br>
 * 
 * If the autofocus procedure is not completed, the <code>RBAutoFocusCheckNext</code> will return. <br>
 * If the autofocus procedure is completed the <code>RCautoFocusCheckDone</code> will return. <br>
 *
 * @see RBAutoFocusCheckNext
 * @see RCautoFocusCheckDone
 * 
 */
public class RCAutoFocusCheckReq extends ReaderCameraRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
		
	private int pos = 0;
	
	public RCAutoFocusCheckReq() {
	}

	/**
	 * Constructor with the position parameter
	 * @param pos the position for checking
	 */
	public RCAutoFocusCheckReq(int pos) {
		this.pos = pos;
	}

	
	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}

	public int getPos() {
		return pos;
	}
	/**
	 * Set the position for checking
	 * @param pos the position for checking
	 */
	public void setPos(int pos) {
		this.pos = pos;
	}



}
