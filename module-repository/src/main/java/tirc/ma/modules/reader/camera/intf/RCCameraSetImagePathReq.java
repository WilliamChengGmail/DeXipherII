package tirc.ma.modules.reader.camera.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.camera.ReaderCameraRequest;

/**
 * 
 * The <code>RCCameraSetImagePathReq</code> class presents a <B>request</B> command to set the image output folder.
 * <p>
 * After action is completed, the <code>RCCameraSetImagePathDone</code> response object will return.
 * <br>
 *
 * @see RCCameraSetImagePathDone
 * 
 */
public class RCCameraSetImagePathReq extends ReaderCameraRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	private String imagePath = "";
	
	public RCCameraSetImagePathReq() {
	}
	
	/**
	 * Constructor with the path parameter
	 * @param path the path of the image output folder
	 */
	public RCCameraSetImagePathReq(String path) {
		this.imagePath = path;
	}

	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}

	public String getImagePath() {
		return imagePath;
	}
	
	/**
	 * Set the image output folder
	 * @param path the path of the image output folder
	 */
	public void setImagePath(String imagePath) {
		this.imagePath = imagePath;
	}

}
