package tirc.ma.modules.reader.camera.intf;

import java.util.HashMap;
import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.camera.ReaderCameraRequest;

/**
 * 
 * The <code>RCCameraSetFeatureReq</code> class presents a <B>request</B> command to set the camera features.
 * <p>
 * After action is completed, the <code>RCCameraSetFeatureDone</code> response object will return.
 * <br>
 *
 * @see RCCameraSetFeatureDone
 * 
 */
public class RCCameraSetFeatureReq extends ReaderCameraRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	/**
	 * Image format definition
	 */
	public enum PixelFormat {
		Mono8,
		Mono12,
		Mono14
	}
	
	/**
	 * Camera feature definition
	 *
	 */
	public enum Feature {
		/**
		 * Image format
		 * @see PixelFormat
		 */
		PixelFormat,
		/**
		 * Exposure time
		 */
		ExposureTimeAbs,
		/**
		 * Gain
		 */
		Gain
	}
	
	private HashMap<Feature, String> features = new HashMap<Feature, String>(); 
	
	public RCCameraSetFeatureReq() {
	}

	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}

	/**
	 * Set the camera feature
	 * @param f the specified feature
	 * @param v the value of the specified feature
	 */
	public void setFeature(Feature f, String v) {
		features.put(f, v);
	}
	
	/**
	 * Set the image format feature
	 * @param format the image format
	 */
	public void setPixelFormat(PixelFormat format) {
		features.put(Feature.PixelFormat, format.name());
	}
	
	public HashMap<Feature, String> getFeatures() {
		return features;
	}

}
