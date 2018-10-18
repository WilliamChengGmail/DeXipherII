package tirc.ma.modules.reader.camera.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.camera.ReaderCameraRequest;

/**
 * 
 * The <code>RCRecogSetBeadVersionReq</code> class presents a <B>request</B> command to set the bead vserion.
 * <p>
 * After action is completed, the <code>RCRecogSetBeadVersionDone</code> response object will return.
 * <br>
 *
 * @see RCRecogSetBeadVersionDone
 * 
 */
public class RCRecogSetBeadVersionReq extends ReaderCameraRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	private BeadVersionEnum beadVersion = BeadVersionEnum.UNKNOWN;
	
	public RCRecogSetBeadVersionReq() {
	}

	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}
	
	public BeadVersionEnum getBeadVersion() {
		return beadVersion;
	}
	
	public void setBeadVersion(BeadVersionEnum beadVersion) {
		this.beadVersion = beadVersion;
	}
}
