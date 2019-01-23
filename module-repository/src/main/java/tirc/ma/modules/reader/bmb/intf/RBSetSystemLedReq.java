//#387: [CR20190104-8#3] DeXipher機台在讀取掃盤時，機台應顯示橘色燈號
package tirc.ma.modules.reader.bmb.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.ReaderBMBRequest;

/**
 * 
 * This class provide a <B>request</B> command to turn on/off the system led.<br><br>
 * 
 * After action is completed, the <B>RBSetSystemLedDone</B> response object will be triggered.<br>
 *
 * @see RBSetSystemLedDone
 */
public class RBSetSystemLedReq extends ReaderBMBRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	private int state = 0;
	
	public RBSetSystemLedReq() {
	}

	/**
	 * Constructor with state parameter
	 * 
	 * @param state 1 to enable; 0 to disable 
	 */
	public RBSetSystemLedReq(int state) {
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
