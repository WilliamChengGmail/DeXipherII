package tirc.ma.modules.reader.bmb.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.ReaderBMBRequest;

/**
 * 
 * This class provide a <B>request</B> command that command the platform to execute the <B>Homing Action</B>.<br><br>
 * 
 * After the action is complete, the <B>RBMotorHomingDoneResp</B> response object will be trigger to<br>
 * access user. 
 *
 * @return No return value
 *
 */
public class RBMotorHomingReq extends ReaderBMBRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	private boolean Switch = false;
	
	/**
	 *  The constructor function of RBMotorHomingReq object.
	 */
	public RBMotorHomingReq() {
	}
	
	
	/**
	 * The constructor function of RBMotorHomingReq object.
	 * 
	 * @param Sw The option that decide whether or not to execute homing action.
	 */
	public RBMotorHomingReq(boolean Sw) {
		this.Switch = Sw;
	}

	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}
	
	/**
	 * The function to read the status of option.
	 * 
	 * @return The option value of setting
	 */
	public boolean isStartHoming() {
		return Switch;
	}
	
	
	/**
	 * Set the option that decide whether or not to execute homing action.
	 * 
	 * @param Sw The option that decide whether or not to execute homing action.
	 */
	public void setStartHoming(boolean Sw) {
		this.Switch = Sw;
	}
}
