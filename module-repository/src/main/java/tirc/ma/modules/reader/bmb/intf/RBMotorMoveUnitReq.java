package tirc.ma.modules.reader.bmb.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.ReaderBMBRequest;

/**
 * 
 * This class provide a <B>request</B> command to move <B>the Specified Distance</B> for the motor of platform.<br>
 * The unit of distance is Mircometer.<br><br>
 * 
 * After the motor is stop, the <B>RBMotorMoveDoneResp</B> response object will be trigger to<br>
 * access user that the motor action is complete. 
 *
 * @return No return value
 *
 */
public class RBMotorMoveUnitReq extends ReaderBMBRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	private float MotorMoveLocation_X;
	private float MotorMoveLocation_Y;
	private float MotorMoveLocation_Z;
	
	/**
	 * The constructor need three parameters to set the move distance for each motors.
	 * 
	 * @param MoveStep_X The move distance for X-axi motor
	 * @param MoveStep_Y The move distance for Y-axi motor
	 * @param MoveStep_Z The move distance for Z-axi motor
	 */
	public RBMotorMoveUnitReq(float MoveStep_X, float MoveStep_Y, float MoveStep_Z) {
		this.MotorMoveLocation_X = MoveStep_X;
		this.MotorMoveLocation_Y = MoveStep_Y;
		this.MotorMoveLocation_Z = MoveStep_Z;
	}
	
	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}

	/**
	 * The function provide to get the move distance for X-axi motor
	 * 
	 * @return the move distance for X-axi motor
	 */
	public float getMoveLocationX() {
		return MotorMoveLocation_X;
	}
	
	/**
	 * The function provide to get the move distance for Y-axi motor
	 * 
	 * @return the move distance for Y-axi motor
	 */
	public float getMoveLocationY() {
		return MotorMoveLocation_Y;
	}
	
	/**
	 * The function provide to get the move distance for Z-axi motor
	 * 
	 * @return the move distance for Z-axi motor
	 */
	public float getMoveLocationZ() {
		return MotorMoveLocation_Z;
	}
}
