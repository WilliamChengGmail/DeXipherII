package tirc.ma.modules.reader.bmb.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.ReaderBMBRequest;

/**
 * 
 * The <code>RBSetFluorLedReq</code> class presents a <B>request</B> command to control the flourscence led.<br><br>
 * 
 * After action is completed, the <code>RBSetFluorLedDone</code> response object will return.<br>
 *
 * @see RBSetFluorLedDone
 * 
 */
public class RBSetFluorLedReq extends ReaderBMBRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	private int state = 0;
	private int brightness = 0;
	
	public RBSetFluorLedReq() {
	}

	/**
	 * Constructor with parameters
	 * 
	 * @param state 1 to enable; 0 to disable
	 * @param brightness set the brightness (0~100)
	 */
	public RBSetFluorLedReq(int state, int brightness) {
		this.state = state;
		this.brightness = brightness;
	}

	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}

	public int getState() {
		return state;
	}
	
	/**
	 * Set the power state
	 * @param state 1 to enable; 0 to disable
	 */
	public void setState(int state) {
		this.state = state;
	}

	public int getBrightness() {
		return brightness;
	}

	/**
	 * Set the brightness 
	 * @param brightness the brightness value (0~100)
	 */
	public void setBrightness(int brightness) {
		this.brightness = brightness;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append(this.getClass().getSimpleName());
		sb.append(" (");
		sb.append("state:"+ state);
		sb.append(", brightness:"+ brightness);		
		sb.append(")");
		return sb.toString();
	}
}
