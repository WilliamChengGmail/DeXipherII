package tirc.ma.modules.reader.camera.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.camera.ReaderCameraRequest;

/**
 * 
 * The <code>RCRecogCheckStdImageReq</code> class presents a <B>request</B> command to recognize the beads in an image.
 * <p>
 * After action is completed, the <code>RCRecogCheckStdImageDone</code> response object will return.
 * <br>
 *
 * @see RCRecogCheckStdImageDone
 * 
 */
public class RCRecogCheckStdImageReq extends ReaderCameraRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	/**
	 * 官方建議參數似乎為：0, 1, 1, 27, 0.95f
	 * @param isCountMode			: [0]-> 檢測模式, [1]-> 計數模式
	 * @param isCheckFloArea		: [0]-> 忽略中間螢光區域瑕疵. [1]->檢測中間螢光區域瑕疵
	 * @param isFineDet				: [0]-> 不使用二次定位. [1]->使用二次定位
	 * @param detRadius				: [BMB1]->27, 可調整此參數因應
	 * @param detRadiusRatio		: [BMB1]-> 建議值為 0.9 - 0.95
	 * @return
	 */
	private int countMode = 0;
	private int checkFloArea = 1;
	private int fineDet = 1;
	private int detRadius = 27;
	private float detRadiusRatio = 0.95f;
	private int imageBits = 12; //8; //TODO
	private String path = "";
	
	public RCRecogCheckStdImageReq() {
	}

	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}

	public int getCountMode() {
		return countMode;
	}

	/**
	 * Set the count mode
	 * 
	 * @param countMode 0 to 檢測模式; 1 to 計數模式  (default value is 0)
	 */
	public void setCountMode(int countMode) {
		this.countMode = countMode;
	}

	public int getCheckFloArea() {
		return checkFloArea;
	}
	
	/**
	 * Check the fluorescence area  
	 * 
	 * @param checkFloArea 0 to 忽略中間螢光區域瑕疵; 1 to 檢測中間螢光區域瑕疵 (default value is 1)
	 */
	public void setCheckFloArea(int checkFloArea) {
		this.checkFloArea = checkFloArea;
	}

	public int getFineDet() {
		return fineDet;
	}
	
	/**
	 * Use the fine determination
	 * 
	 * @param fineDet 0 to 不使用二次定位; 1 to 使用二次定位  (default value is 1)
	 */
	public void setFineDet(int fineDet) {
		this.fineDet = fineDet;
	}

	public int getDetRadius() {
		return detRadius;
	}

	/**
	 * Set the radius parameter
	 * 
	 * @param detRadius the radius parameter (default value is 27)
	 */	
	public void setDetRadius(int detRadius) {
		this.detRadius = detRadius;
	}

	public float getDetRadiusRatio() {
		return detRadiusRatio;
	}
	
	/**
	 * Set the raius ratio parameter
	 * <p>
	 * The recommended range is 0.9 - 0.95
	 * 
	 * @param detRadiusRatio the radius ratio parameter (default value is 0.95f)
	 */
	public void setDetRadiusRatio(float detRadiusRatio) {
		this.detRadiusRatio = detRadiusRatio;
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
