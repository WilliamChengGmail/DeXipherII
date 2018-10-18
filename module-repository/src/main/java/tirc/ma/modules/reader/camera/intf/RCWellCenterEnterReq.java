package tirc.ma.modules.reader.camera.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.camera.ReaderCameraRequest;

/**
 * 
 * The <code>RCWellCenterEnterReq</code> class presents a <B>request</B> command to initial the Well Center Detection algorithm. 
 * <p>
 * After action is completed, the <code>RCWellCenterEnterResp</code> response object will return.
 * <br>
 *
 * @see RCWellCenterEnterResp
 * 
 */
public class RCWellCenterEnterReq extends ReaderCameraRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	private int imgWidth;
	private int imgHeight;
	private int imgBit = 8;
	private int wellDiameter;
	private float img_umperPixel;
	private float motor_umperStep;
	
	private int centerMotorPosX;
	private int centerMotorPosY;
	
	
	public RCWellCenterEnterReq() {
	}
	
	/**
	 * The constructor for this class need some parameters to initial information.
	 * 
	 * @param img_width The width of image
	 * @param img_height The height of image
	 * @param img_bit The bit depth of image
	 * @param well_diameter the diameter of well (unit : um)
	 * @param img_umperpixel the ratio of micrometer per pixel
	 * @param motor_umperstep the ratio of micrometer per step
	 * @param centerposx the x-axi coordinate of origin well center
	 * @param centerposy the y-axi coordinate of origin well center
	 */
	public RCWellCenterEnterReq(int img_width, int img_height, int img_bit,
								int well_diameter, float img_umperpixel, float motor_umperstep,
								int centerposx, int centerposy) {
		
		imgWidth 		= img_width;
		imgHeight 		= img_height;
		imgBit 			= img_bit;
		wellDiameter 	= well_diameter;
		img_umperPixel 	= img_umperpixel;
		motor_umperStep = motor_umperstep;
		centerMotorPosX = centerposx;
		centerMotorPosY = centerposy;
	}

	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}

	/**
	 * Set the width of image
	 * 
	 * @param value The width of image
	 */
	public void setimgWidth(int value) {
		imgWidth = value;
	}
	public int getimgWidth() {
		return imgWidth;
	}
	
	/**
	 * Set the height of image
	 * 
	 * @param value The height of image
	 */
	public void setimgHeight(int value) {
		imgHeight = value;
	}
	public int getimgHeight() {
		return imgHeight;
	}
	 
	/**
	 * Set the bit depth of image
	 * 
	 * @param value The bit depth of image
	 */
	public void setimgBit(int value) {
		imgBit = value;
	}
	public int getimgBit() {
		return imgBit;
	}
	
	/**
	 * Set the diameter of well (unit : um)
	 * 
	 * @param value the diameter of well (unit : um)
	 */
	public void setwellDiameter(int value) {
		wellDiameter = value;
	}
	public int getwellDiameter() {
		return wellDiameter;
	}
	
	/**
	 * Set the ratio of micrometer per pixel
	 * 
	 * @param value the ratio of micrometer per pixel
	 */
	public void setimgumperPixel(float value) {
		img_umperPixel = value;
	}
	public float getimgumperPixel() {
		return img_umperPixel;
	}
	
	/**
	 * Set the ratio of micrometer per step
	 * 
	 * @param value the ratio of micrometer per step
	 */
	public void setmotorumperStep(float value) {
		motor_umperStep = value;
	}
	public float getmotorumperStep() {
		return motor_umperStep;
	}
	
	/**
	 * Set the x-axi coordinate of origin well center
	 * 
	 * @param value the x-axi coordinate of origin well center
	 */
	public void setcenterMotorPosX(int value) {
		centerMotorPosX = value;
	}
	public int getcenterMotorPosX() {
		return centerMotorPosX;
	}
	
	/**
	 * Set the y-axi coordinate of origin well center
	 * 
	 * @param value the y-axi coordinate of origin well center
	 */
	public void setcenterMotorPosY(int value) {
		centerMotorPosY = value;
	}
	public int getcenterMotorPosY() {
		return centerMotorPosY;
	}
}
