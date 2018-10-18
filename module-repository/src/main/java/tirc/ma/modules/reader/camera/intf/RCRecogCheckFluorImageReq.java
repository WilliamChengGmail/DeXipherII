package tirc.ma.modules.reader.camera.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.camera.ReaderCameraRequest;

/**
 * 
 * The <code>RCRecogCheckFluorImageReq</code> class presents a <B>request</B> command to get the flourescent value per bead in a flourescent image.
 * <br>
 * This request needs to execute after the <code>RCRecogCheckStdImageReq</code>.
 * <p>
 * After action is completed, the <code>RCRecogCheckFluorImageDone</code> response object will return.
 * <br>
 *
 * @see RCRecogCheckStdImageReq
 * @see RCRecogCheckFluorImageDone
 * 
 */
public class RCRecogCheckFluorImageReq extends ReaderCameraRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	private int index = 0;
	private int imageBits = 12;
	private String path = "";
	
	public RCRecogCheckFluorImageReq() {
	}
	
	/**
	 * Constructor with the index parameter
	 * 
	 * @param index the storage index
	 */
	public RCRecogCheckFluorImageReq(int index) {
		this.index = index;
	}
	
	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}

	public int getIndex() {
		return index;
	}
	
	/**
	 * Set the storage index
	 * 
	 * @param index the storage index
	 */
	public void setIndex(int index) {
		this.index = index;
	}

	public int getImageBits() {
		return imageBits;
	}
	
	/**
	 * Set the image bit depth.
	 * 
	 * @param imageBits the bit depth is 8 or 12. (default value is 12)  
	 */
	public void setImageBits(int imageBits) {
		this.imageBits = imageBits;
	}

	public String getPath() {
		return path;
	}
	
	/**
	 * Set the image path
	 * 
	 * @param path the image path
	 */
	public void setPath(String path) {
		this.path = path;
	}

}
