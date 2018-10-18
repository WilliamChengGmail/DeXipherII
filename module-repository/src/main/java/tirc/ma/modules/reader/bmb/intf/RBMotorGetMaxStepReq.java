package tirc.ma.modules.reader.bmb.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.ReaderBMBRequest;

/**
 * 
 * This class provide a <B>request</B> command to read the <B>Maximum Step information of XYZ Motor</B> from platform.<br>
 * After receive the platform response, the <B>RBMotorStepInfoResp</B> response object will be trigger <br>
 * and carry the information of A1 Home.
 *
 * @return No return value
 *
 */
public class RBMotorGetMaxStepReq extends ReaderBMBRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	public RBMotorGetMaxStepReq() {
		
	}
	
	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}

}
