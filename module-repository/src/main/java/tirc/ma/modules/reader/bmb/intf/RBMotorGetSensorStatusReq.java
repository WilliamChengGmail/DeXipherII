package tirc.ma.modules.reader.bmb.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.ReaderBMBRequest;

/**
 * 
 * This class provide a <B>request</B> command to read the <B>Motor Sensor Status</B> from platform.<br><br>
 * 
 * After receive the platform response, the <B>RBMotorSensorStatusResp</B> response object will be trigger <br>
 * and carry the information of Motor Sensor Status.
 *
 * @return No return value
 *
 */
public class RBMotorGetSensorStatusReq extends ReaderBMBRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	public RBMotorGetSensorStatusReq() {
		
	}
	
	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append(this.getClass().getSimpleName());
		return sb.toString();
	}
}
