package tirc.ma.modules.reader.bmb.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.ReaderBMBRequest;

/**
 * 
 * The <code>RBSetServiceReq</code> class presents a <B>request</B> command to enable/disable the service mode.<br><br>
 * 
 * After action is completed, the <code>RBSetServiceDone</code> response object will return.<br>
 *
 * @see RBSetServiceDone
 * 
 */
public class RBSetServiceReq extends ReaderBMBRequest {
	
	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	private int state = 0;
	
	public RBSetServiceReq() {
	}

	/**
	 * Constructor with parameter
	 * 
	 * @param state 1 to enter the service mode; 0 to exit the service mode
	 */
	public RBSetServiceReq(int state) {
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
	 * Enable or disable the service mode
	 * 
	 * @param state 1 to enter the service mode; 0 to exit the service mode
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
