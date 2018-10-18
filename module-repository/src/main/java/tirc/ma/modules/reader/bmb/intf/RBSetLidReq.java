package tirc.ma.modules.reader.bmb.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.ReaderBMBRequest;

/**
 * 
 * The <code>RBSetLidReq</code> class presents a <B>request</B> command to control the lid.<br><br>
 * 
 * After action is completed, the <code>RBSetLidDone</code> response object will return.<br>
 *
 * @see RBSetLidDone
 * 
 */
public class RBSetLidReq extends ReaderBMBRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	private int state = 0;
	private int power = 50;
	
	public RBSetLidReq() {
	}

	/**
	 * Constructor with parameters
	 * 
	 * @param state 1 to open the lid; 0 to close the lid
	 * @param power the output of the lid motor (0~100)
	 */
	public RBSetLidReq(int state, int power) {
		this.state = state;
		this.power = power;
	}
	
	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}

	public int getState() {
		return state;
	}

	/**
	 * Open or close the lid
	 * 
	 * @param state 1 to open the lid; 0 to close the lid
	 */
	public void setState(int state) {
		this.state = state;
	}
	
	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append(this.getClass().getSimpleName());
		sb.append(" (");
		sb.append("state:"+ state);
		sb.append(", power:"+ power);		
		sb.append(")");
		return sb.toString();
	}

	public int getPower() {
		return power;
	}

	/**
	 * Set the output of the lid motor
	 * 
	 * @param power the output of the lid motor (0~100)
	 */
	public void setPower(int power) {
		this.power = power;
	}
}
