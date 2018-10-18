package tirc.ma.modules.reader.bmb.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.ReaderBMBRequest;

/**
 * 
 * This class provide a <B>request</B> command to command the platform to execute the <B>Motor Max Step Search Action</B>.<br><br>
 * 
 * After the action is complete, the <B>RBMotorSearchMaxStepResp</B> response object will be trigger <br>
 * to access user the max step search action is complete.
 *
 * @return No return value
 *
 */
public class RBMotorSearchMaxStepReq extends ReaderBMBRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	private boolean Switch;
	
	/**
	 * The constructor for class
	 */
	public RBMotorSearchMaxStepReq() {
	}
	
	/**
	 * The constructor for class need a parameter to decide whether or not to execute the action.
	 * 
	 * @param Sw The option to decide whether or not to execute the action
	 */
	public RBMotorSearchMaxStepReq(boolean Sw) {
		this.Switch = Sw;
	}
	
	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}
	
	/**
	 * The function provide to set the option to enable or disable the Max Step Search Action.
	 * 
	 * @param Sw The option to decide whether or not to execute the action
	 */
	public void setMaxStepSearch(boolean Sw) {
		this.Switch = Sw;
	}
	
	/**
	 * The function provide to get the setting for option.
	 * 
	 * @return The setting for option
	 */
	public boolean getMaxStepSearch() {
		return Switch;
	}

}
