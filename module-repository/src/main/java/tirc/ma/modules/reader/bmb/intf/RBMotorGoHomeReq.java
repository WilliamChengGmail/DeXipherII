package tirc.ma.modules.reader.bmb.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.ReaderBMBRequest;

/**
 * 
 * This class provide a <B>request</B> command to move the motor of platform to the <B>Home Location</B>.<br><br>
 * After the motor reach Home Location, the <B>RBMotorMoveDoneResp</B> response object will be trigger to<br>
 * access user that the motor action is complete. 
 *
 * @return No return value
 *
 */
public class RBMotorGoHomeReq extends ReaderBMBRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	public RBMotorGoHomeReq() {
	}
	
	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}
}
