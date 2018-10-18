package tirc.ma.modules.reader.bmb.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.ReaderBMBRequest;

/**
 * 
 * This class provide a <B>request</B> command to turn on/off the bright(white) led.<br><br>
 * 
 * After action is completed, the <B>RBSetBrightLedDone</B> response object will be triggered.<br>
 *
 * @see RBSetBrightLedDone
 */
public class RBSetBrightLedReq extends ReaderBMBRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	private int state = 0;
	
	public RBSetBrightLedReq() {
	}

	/**
	 * Constructor with state parameter
	 * 
	 * @param state 1 to enable; 0 to disable 
	 */
	public RBSetBrightLedReq(int state) {
		this.state = state;
	}

	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}

	public int getState() {
		return state;
	}
	
	/**
	 * Set led state
	 * @param state 1 to enable; 0 to disable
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
		sb.append(")");
		return sb.toString();
	}	
}
